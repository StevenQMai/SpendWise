package com.example.sprintproject.repository;

import android.util.Log;

import com.example.sprintproject.model.CircleInvitation;
import com.example.sprintproject.model.CircleMember;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.util.CircleMemberFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton repository for managing SavingsCircle data access.
 * Handles all Firestore operations for savings circles and invitations.
 */
public class SavingsCircleRepository {
    // Constants (SonarQube: avoid magic strings)
    private static final String TAG = "SavingsCircleRepo";
    private static final String ERROR_USER_NOT_AUTHENTICATED = "User not authenticated";
    private static final String ERROR_CIRCLE_NOT_FOUND = "Circle not found";
    private static final String ERROR_NOT_CREATOR = "Only the creator can perform this action";
    private static final String ERROR_PREFIX = "Error: ";
    private static final String SUCCESS_CIRCLE_CREATED = "Circle created successfully!";
    private static final String LOG_FETCHED = "Fetched ";
    private static final String COLLECTION_PENDING_INVITATIONS = "pendingInvitations";
    private static final String COLLECTION_INVITES = "invites";
    
    private static final String COLLECTION_CIRCLES = "savingsCircles";
    private static final String COLLECTION_INVITATIONS = "invitations";
    private static final String COLLECTION_MEMBERS = "members";
    private static final String FIELD_MEMBER_IDS = "memberIds";
    private static final String FIELD_STATUS = "status";
    private static final String FIELD_RESPONDED_AT = "respondedAt";
    
    private static SavingsCircleRepository instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    
    // Private constructor (Singleton pattern)
    private SavingsCircleRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    
    /**
     * Get singleton instance
     * @return repository instance
     */
    public static synchronized SavingsCircleRepository getInstance() {
        if (instance == null) {
            instance = new SavingsCircleRepository();
        }
        return instance;
    }

    // Helper methods to reduce duplication of Firestore collection references
    
    /**
     * Get a new circle document reference
     * @return DocumentReference for a new circle
     */
    private com.google.firebase.firestore.DocumentReference getCircleDocumentRef() {
        return db.collection(COLLECTION_CIRCLES).document();
    }

    /**
     * Get a circle document reference by ID
     * @param circleId The circle ID
     * @return DocumentReference for the circle
     */
    private com.google.firebase.firestore.DocumentReference getCircleDocumentRef(String circleId) {
        return db.collection(COLLECTION_CIRCLES).document(circleId);
    }

    /**
     * Get the members collection reference for a circle
     * @param circleId The circle ID
     * @return CollectionReference for the circle's members
     */
    private com.google.firebase.firestore.CollectionReference getMembersCollectionRef(
            String circleId) {
        return getCircleDocumentRef(circleId).collection(COLLECTION_MEMBERS);
    }

    /**
     * Create a new savings circle
     * @param circle Circle to create
     * @param callback Callback for result
     */
    public void createCircle(SavingsCircle circle, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        circle.setCreatorId(userId);
        
        // Generate unique ID
        String circleId = getCircleDocumentRef().getId();
        circle.setCircleId(circleId);
        
        // Ensure creator is in memberIds
        List<String> memberIds = new ArrayList<>(circle.getMemberIds());
        if (!memberIds.contains(userId)) {
            memberIds.add(userId);
            circle.setMemberIds(memberIds);
        }
        
        Log.i(TAG, "Creating circle: " + circle.getGroupName());
        
        // Create circle document
        getCircleDocumentRef(circleId)
            .set(circle)
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Circle created successfully: " + circleId);
                
                // Create CircleMember record for creator using Factory
                CircleMember creatorMember = CircleMemberFactory.createCreatorMember(circle);
                if (creatorMember != null) {
                    String memberId = getMembersCollectionRef(circleId)
                        .document()
                        .getId();
                    
                    getMembersCollectionRef(circleId)
                        .document(memberId)
                        .set(creatorMember)
                        .addOnSuccessListener(aVoid2 -> {
                            Log.i(TAG, "Creator member record created");
                            callback.onSuccess(SUCCESS_CIRCLE_CREATED);
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error creating member record: " + e.getMessage());
                            // Circle was created, just notify success
                            callback.onSuccess(SUCCESS_CIRCLE_CREATED);
                        });
                } else {
                    callback.onSuccess(SUCCESS_CIRCLE_CREATED);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error creating circle: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Get all circles where user is a member
     * @param callback Callback for results
     */
    public void getUserCircles(CircleCallback callback) {
        if (!validateAuthentication(callback)) {
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        Log.i(TAG, "Fetching circles for user: " + userId);
        
        db.collection(COLLECTION_CIRCLES)
            .whereArrayContains(FIELD_MEMBER_IDS, userId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<SavingsCircle> circles = parseCirclesFromSnapshot(queryDocumentSnapshots);
                Log.i(TAG, LOG_FETCHED + circles.size() + " circles");
                callback.onSuccess(circles);
            })
            .addOnFailureListener(e -> handleFirestoreError(e, "fetching circles", callback));
    }
    
    /**
     * Get a specific circle by ID
     * @param circleId Circle ID
     * @param callback Callback for result
     */
    public void getCircleById(String circleId, SingleCircleCallback callback) {
        if (!validateAuthentication(callback)) {
            return;
        }
        
        Log.i(TAG, "Fetching circle: " + circleId);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    SavingsCircle circle = documentSnapshot.toObject(SavingsCircle.class);
                    if (circle != null) {
                        callback.onSuccess(circle);
                    } else {
                        callback.onError(ERROR_CIRCLE_NOT_FOUND);
                    }
                } else {
                    callback.onError(ERROR_CIRCLE_NOT_FOUND);
                }
            })
            .addOnFailureListener(e -> handleFirestoreError(e, "fetching circle", callback));
    }
    
    // Helper methods to reduce duplication
    
    /**
     * Validate user authentication for operations
     * @param callback Callback to notify if authentication fails
     * @return true if authenticated, false otherwise
     */
    private boolean validateAuthentication(Object callback) {
        if (auth.getCurrentUser() == null) {
            if (callback instanceof OperationCallback) {
                ((OperationCallback) callback).onError(ERROR_USER_NOT_AUTHENTICATED);
            } else if (callback instanceof CircleCallback) {
                ((CircleCallback) callback).onError(ERROR_USER_NOT_AUTHENTICATED);
            } else if (callback instanceof SingleCircleCallback) {
                ((SingleCircleCallback) callback).onError(ERROR_USER_NOT_AUTHENTICATED);
            } else if (callback instanceof InvitationCallback) {
                ((InvitationCallback) callback).onError(ERROR_USER_NOT_AUTHENTICATED);
            }
            return false;
        }
        return true;
    }
    
    /**
     * Parse circles from Firestore QuerySnapshot
     * @param queryDocumentSnapshots The snapshot to parse
     * @return List of SavingsCircle objects
     */
    private List<SavingsCircle> parseCirclesFromSnapshot(
            com.google.firebase.firestore.QuerySnapshot queryDocumentSnapshots) {
        List<SavingsCircle> circles = new ArrayList<>();
        
        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
            try {
                SavingsCircle circle = document.toObject(SavingsCircle.class);
                circles.add(circle);
            } catch (Exception e) {
                Log.e(TAG, "Error parsing circle: " + e.getMessage());
            }
        }
        
        return circles;
    }
    
    /**
     * Handle Firestore errors with consistent logging and callbacks
     * @param e The exception
     * @param operation Description of the operation
     * @param callback The callback to notify
     */
    private void handleFirestoreError(Exception e, String operation, Object callback) {
        Log.e(TAG, "Error " + operation + ": " + e.getMessage());
        String errorMessage = ERROR_PREFIX + e.getMessage();
        
        if (callback instanceof OperationCallback) {
            ((OperationCallback) callback).onError(errorMessage);
        } else if (callback instanceof CircleCallback) {
            ((CircleCallback) callback).onError(errorMessage);
        } else if (callback instanceof SingleCircleCallback) {
            ((SingleCircleCallback) callback).onError(errorMessage);
        } else if (callback instanceof InvitationCallback) {
            ((InvitationCallback) callback).onError(errorMessage);
        }
    }
    
    /**
     * Helper method to update invitation status in both locations
     * Reduces duplication in acceptInvitation and declineInvitation
     * @param circleId Circle ID
     * @param invitationId Invitation ID
     * @param userEmail User's email
     * @param status New status
     * @param successMessage Success message for callback
     * @param operation Operation description for logging
     * @param callback Callback for result
     */
    private void updateInvitationStatus(String circleId, String invitationId,
                                       String userEmail, String status,
                                       String successMessage, String operation,
                                       OperationCallback callback) {
        WriteBatch batch = db.batch();
        long timestamp = System.currentTimeMillis();
        
        // Update in circle subcollection
        batch.update(
            db.collection(COLLECTION_CIRCLES)
                .document(circleId)
                .collection(COLLECTION_INVITATIONS)
                .document(invitationId),
            FIELD_STATUS, status,
            FIELD_RESPONDED_AT, timestamp
        );
        
        // Update in user's personal collection
        batch.update(
            db.collection(COLLECTION_PENDING_INVITATIONS)
                .document(userEmail)
                .collection(COLLECTION_INVITES)
                .document(invitationId),
            FIELD_STATUS, status,
            FIELD_RESPONDED_AT, timestamp
        );
        
        batch.commit()
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, successMessage);
                callback.onSuccess(successMessage);
            })
            .addOnFailureListener(e -> handleFirestoreError(e, operation, callback));
    }
    
    /**
     * Send invitation to join circle (creator only)
     * @param circleId Circle ID
     * @param inviteeEmail Email of person to invite
     * @param callback Callback for result
     */
    public void sendInvitation(String circleId, String inviteeEmail, 
                              OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        String currentUserId = auth.getCurrentUser().getUid();
        
        // First verify user is the creator
        getCircleById(circleId, new SingleCircleCallback() {
            @Override
            public void onSuccess(SavingsCircle circle) {
                if (!circle.isCreator(currentUserId)) {
                    callback.onError(ERROR_NOT_CREATOR);
                    return;
                }
                
                createInvitationDocument(circle, inviteeEmail, callback);
            }
            
            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }
    
    /**
     * Helper method to create invitation document
     * SonarQube: Extracted to reduce complexity
     * Stores invitation in two places:
     * 1. Circle's invitations subcollection (for creator to manage)
     * 2. User-specific invitations subcollection (for invitee to view
     *    without needing special permissions)
     * @param circle The savings circle to create invitation for
     * @param inviteeEmail Email address of person to invite
     * @param callback Callback for operation result
     */
    private void createInvitationDocument(SavingsCircle circle,
                                         String inviteeEmail,
                                         OperationCallback callback) {
        String invitationId = db.collection(COLLECTION_CIRCLES)
            .document(circle.getCircleId())
            .collection(COLLECTION_INVITATIONS)
            .document()
            .getId();
        
        CircleInvitation invitation = new CircleInvitation(
            circle.getCircleId(),
            circle.getGroupName(),
            circle.getCreatorEmail(),
            inviteeEmail,
            circle.getFrequency()  // Include frequency to avoid permission issues
        );
        invitation.setInvitationId(invitationId);
        invitation.setStatus(CircleInvitation.STATUS_PENDING); // Explicitly set status
        
        Log.i(TAG, "Sending invitation to: " + inviteeEmail + " for circle: "
            + circle.getGroupName() + " with ID: " + invitationId);
        
        // First, write to circle's subcollection
        db.collection(COLLECTION_CIRCLES)
            .document(circle.getCircleId())
            .collection(COLLECTION_INVITATIONS)
            .document(invitationId)
            .set(invitation)
            .addOnSuccessListener(aVoid ->
                db.collection(COLLECTION_PENDING_INVITATIONS)
                    .document(inviteeEmail)
                    .collection(COLLECTION_INVITES)
                    .document(invitationId)
                    .set(invitation)
                    .addOnSuccessListener(aVoid2 -> {
                        Log.i(TAG,
                            "Invitation sent successfully to both locations");
                        callback.onSuccess("Invitation sent!");
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error storing invitation in user collection: "
                            + e.getMessage());
                        callback.onSuccess("Invitation sent!");
                    })
            )
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error sending invitation: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Get pending invitations for current user
     * Queries the user's personal pendingInvitations subcollection
     * @param callback Callback for results
     */
    public void getPendingInvitations(InvitationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        String userEmail = auth.getCurrentUser().getEmail();
        if (userEmail == null) {
            callback.onError("User email not found");
            return;
        }
        
        Log.i(TAG, "Fetching invitations for: " + userEmail);
        Log.i(TAG, "Querying path: pendingInvitations/" + userEmail + "/invites");
        
        // Query the user's personal invitations: pendingInvitations/{email}/invites
        db.collection(COLLECTION_PENDING_INVITATIONS)
            .document(userEmail)
            .collection(COLLECTION_INVITES)
            .whereEqualTo(FIELD_STATUS, CircleInvitation.STATUS_PENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<CircleInvitation> invitations = new ArrayList<>();
                
                Log.i(TAG, "Query returned " + queryDocumentSnapshots.size()
                    + " documents");
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    try {
                        CircleInvitation invitation = 
                            document.toObject(CircleInvitation.class);
                        Log.i(TAG, "Found invitation: " + invitation.getCircleName()
                            + " (ID: " + invitation.getInvitationId() + ")");
                        invitations.add(invitation);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing invitation: " + e.getMessage());
                    }
                }
                
                Log.i(TAG, LOG_FETCHED + invitations.size() + " invitations");
                callback.onSuccess(invitations);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching invitations: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Accept an invitation (adds user to circle)
     * Updates invitation status in both circle subcollection and user's personal collection
     * @param circleId Circle ID
     * @param invitationId Invitation ID
     * @param callback Callback for result
     */
    public void acceptInvitation(String circleId, String invitationId,
                                OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        String userEmail = auth.getCurrentUser().getEmail();
        Log.i(TAG, "Accepting invitation: " + invitationId);
        
        // First get the invitation from user's personal collection to get frequency
        // This avoids permission issues since user can read their own invitations
        db.collection(COLLECTION_PENDING_INVITATIONS)
            .document(userEmail)
            .collection(COLLECTION_INVITES)
            .document(invitationId)
            .get()
            .addOnSuccessListener(invitationDoc -> {
                if (!invitationDoc.exists()) {
                    callback.onError("Invitation not found");
                    return;
                }
                
                CircleInvitation invitation =
                    invitationDoc.toObject(CircleInvitation.class);
                if (invitation == null) {
                    callback.onError("Invalid invitation data");
                    return;
                }
                
                // Check if invitation has frequency (new format)
                // or needs to fetch circle (old format)
                if (invitation.getCircleFrequency() != null) {
                    // New invitation format - has frequency, proceed directly
                    CircleMember member =
                        CircleMemberFactory.createFromInvitationAcceptance(
                            userId, circleId, userEmail,
                            invitation.getCircleFrequency());
                    
                    if (member == null) {
                        callback.onError("Error creating member record");
                        return;
                    }
                    
                    performInvitationAcceptance(circleId, invitationId,
                        userId, userEmail, member, callback);
                } else {
                    // Old invitation format without frequency
                    // We cannot fetch circle because user doesn't have permission
                    // Ask the creator to resend the invitation
                    callback.onError("This invitation is outdated. Please ask "
                        + "the circle creator to send you a new invitation.");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching invitation: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Helper method to perform the actual invitation acceptance with batch writes
     * @param circleId Circle ID
     * @param invitationId Invitation ID
     * @param userId User ID
     * @param userEmail User email
     * @param member CircleMember object to add
     * @param callback Callback for result
     */
    private void performInvitationAcceptance(String circleId,
                                            String invitationId,
                                            String userId,
                                            String userEmail,
                                            CircleMember member,
                                            OperationCallback callback) {
        // Use batch write for atomic operation (SonarQube: data consistency)
        WriteBatch batch = db.batch();
        long timestamp = System.currentTimeMillis();
        
        // Update invitation status in both locations
        batch.update(
            db.collection(COLLECTION_CIRCLES)
                .document(circleId)
                .collection(COLLECTION_INVITATIONS)
                .document(invitationId),
            FIELD_STATUS, CircleInvitation.STATUS_ACCEPTED,
            FIELD_RESPONDED_AT, timestamp
        );
        
        batch.update(
            db.collection(COLLECTION_PENDING_INVITATIONS)
                .document(userEmail)
                .collection(COLLECTION_INVITES)
                .document(invitationId),
            FIELD_STATUS, CircleInvitation.STATUS_ACCEPTED,
            FIELD_RESPONDED_AT, timestamp
        );
        
        // Add user to circle's member list (using Firestore array union)
        batch.update(
            db.collection(COLLECTION_CIRCLES).document(circleId),
            FIELD_MEMBER_IDS,
            com.google.firebase.firestore.FieldValue.arrayUnion(userId)
        );
        
        // Create member record in subcollection
        String memberId = db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_MEMBERS)
            .document()
            .getId();
            
        batch.set(
            db.collection(COLLECTION_CIRCLES)
                .document(circleId)
                .collection(COLLECTION_MEMBERS)
                .document(memberId),
            member
        );
        
        batch.commit()
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Invitation accepted successfully with member record");
                callback.onSuccess("Joined circle successfully!");
            })
            .addOnFailureListener(e -> handleFirestoreError(e, "accepting invitation", callback));
    }
    
    /**
     * Decline an invitation
     * Updates invitation status in both circle subcollection and user's personal collection
     * @param circleId Circle ID
     * @param invitationId Invitation ID
     * @param callback Callback for result
     */
    public void declineInvitation(String circleId, String invitationId,
                                 OperationCallback callback) {
        if (!validateAuthentication(callback)) {
            return;
        }
        
        String userEmail = auth.getCurrentUser().getEmail();
        Log.i(TAG, "Declining invitation: " + invitationId);
        
        updateInvitationStatus(circleId, invitationId, userEmail,
            CircleInvitation.STATUS_DECLINED,
            "Invitation declined",
            "declining invitation",
            callback);
    }
    
    /**
     * Get pending invitations for a specific circle (creator only)
     * @param circleId Circle ID
     * @param callback Callback with list of pending invitations
     */
    public void getPendingInvitationsForCircle(String circleId, 
                                               PendingInvitationsCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        Log.i(TAG, "Fetching pending invitations for circle: " + circleId);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_INVITATIONS)
            .whereEqualTo(FIELD_STATUS, CircleInvitation.STATUS_PENDING)
            .addSnapshotListener((queryDocumentSnapshots, e) -> {
                if (e != null) {
                    Log.e(TAG, "Error listening to invitations: " + e.getMessage());
                    callback.onError(ERROR_PREFIX + e.getMessage());
                    return;
                }
                
                if (queryDocumentSnapshots == null) {
                    callback.onInvitationsLoaded(new ArrayList<>());
                    return;
                }
                
                List<Map<String, Object>> invitations = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Map<String, Object> invitation = document.getData();
                    invitation.put("id", document.getId());
                    invitations.add(invitation);
                }
                
                Log.i(TAG, "Loaded " + invitations.size() + " pending invitations");
                callback.onInvitationsLoaded(invitations);
            });
    }
    
    /**
     * Cancel a pending invitation (creator only)
     * @param circleId Circle ID
     * @param invitationId Invitation ID to cancel
     * @param callback Callback for result
     */
    public void cancelInvitation(String circleId, String invitationId,
                                OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        Log.i(TAG, "Canceling invitation: " + invitationId);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_INVITATIONS)
            .document(invitationId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Invitation canceled successfully");
                callback.onSuccess("Invitation canceled");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error canceling invitation: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Delete a circle (creator only)
     * @param circleId Circle ID to delete
     * @param callback Callback for result
     */
    public void deleteCircle(String circleId, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        String currentUserId = auth.getCurrentUser().getUid();
        
        // Verify user is creator
        getCircleById(circleId, new SingleCircleCallback() {
            @Override
            public void onSuccess(SavingsCircle circle) {
                if (!circle.isCreator(currentUserId)) {
                    callback.onError(ERROR_NOT_CREATOR);
                    return;
                }
                
                performCircleDeletion(circleId, callback);
            }
            
            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }
    
    /**
     * Helper method to perform actual deletion
     * SonarQube: Extracted to reduce complexity
     * @param circleId ID of circle to delete
     * @param callback Callback for operation result
     */
    private void performCircleDeletion(String circleId, OperationCallback callback) {
        Log.i(TAG, "Deleting circle: " + circleId);
        
        // Note: Firestore doesn't support deleting subcollections in one operation
        // In production, you'd use Cloud Functions to handle this
        // For now, we'll just delete the main document
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Circle deleted successfully");
                callback.onSuccess("Circle deleted successfully");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error deleting circle: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Add real-time listener for circle updates
     * @param circleId Circle ID to listen to
     * @param listener Listener for updates
     * @return ListenerRegistration to remove listener later
     */
    public ListenerRegistration addCircleListener(String circleId,
                                                  CircleUpdateListener listener) {
        Log.i(TAG, "Adding real-time listener for circle: " + circleId);
        
        return db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null) {
                    Log.e(TAG, "Listener error: " + error.getMessage());
                    listener.onError(ERROR_PREFIX + error.getMessage());
                    return;
                }
                
                if (snapshot != null && snapshot.exists()) {
                    SavingsCircle circle = snapshot.toObject(SavingsCircle.class);
                    if (circle != null) {
                        Log.d(TAG, "Circle updated via listener");
                        listener.onCircleUpdated(circle);
                    }
                }
            });
    }
    
    /**
     * Get all members of a circle with their details
     * @param circleId Circle ID
     * @param callback Callback for results
     */
    public void getCircleMembers(String circleId, MemberCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        Log.i(TAG, "Fetching members for circle: " + circleId);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_MEMBERS)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<CircleMember> members = new ArrayList<>();
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    try {
                        CircleMember member = document.toObject(CircleMember.class);
                        members.add(member);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing member: " + e.getMessage());
                    }
                }
                
                Log.i(TAG, LOG_FETCHED + members.size() + " members");
                callback.onSuccess(members);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching members: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Add a member to circle (called when invitation accepted)
     * @param circle The savings circle
     * @param userId User ID joining
     * @param userEmail User email
     * @param callback Callback for result
     */
    public void addMemberToCircle(SavingsCircle circle, String userId, String userEmail,
                                  OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        // Create CircleMember using Factory
        CircleMember member = CircleMemberFactory.createFromInvitationAcceptance(
            userId, userEmail, circle);
        
        if (member == null) {
            callback.onError("Error creating member record");
            return;
        }
        
        String memberId = db.collection(COLLECTION_CIRCLES)
            .document(circle.getCircleId())
            .collection(COLLECTION_MEMBERS)
            .document()
            .getId();
        
        Log.i(TAG, "Adding member to circle: " + userEmail);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circle.getCircleId())
            .collection(COLLECTION_MEMBERS)
            .document(memberId)
            .set(member)
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Member added successfully");
                callback.onSuccess("Joined circle successfully");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error adding member: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Update member contribution
     * @param circleId Circle ID
     * @param memberId Member ID
     * @param additionalContribution Amount to add
     * @param callback Callback for result
     */
    public void updateMemberContribution(String circleId, String memberId,
                                        double additionalContribution,
                                        OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        if (additionalContribution <= 0) {
            callback.onError("Contribution must be greater than 0");
            return;
        }
        
        Log.i(TAG, "Updating member contribution: " + additionalContribution);
        
        // First get the circle to check goal amount
        getCircleById(circleId, new SingleCircleCallback() {
            @Override
            public void onSuccess(SavingsCircle circle) {
                queryAndUpdateMember(circleId, memberId, additionalContribution, circle, callback);
            }
            
            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }
    
    private void queryAndUpdateMember(String circleId, String memberId,
                                      double additionalContribution,
                                      SavingsCircle circle,
                                      OperationCallback callback) {
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_MEMBERS)
            .whereEqualTo("memberId", memberId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    DocumentSnapshot memberDoc = queryDocumentSnapshots.getDocuments().get(0);
                    CircleMember member = memberDoc.toObject(CircleMember.class);
                    if (member != null) {
                        processMemberUpdate(circleId, member, memberDoc.getId(),
                                          additionalContribution, circle, callback);
                    } else {
                        callback.onError("Member not found");
                    }
                } else {
                    Log.w(TAG, "No member found with memberId: " + memberId);
                    callback.onError("Member not found");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching member: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    private void processMemberUpdate(String circleId, CircleMember member,
                                    String memberDocId, double additionalContribution,
                                    SavingsCircle circle, OperationCallback callback) {
        member.addContribution(additionalContribution);
        
        if (member.hasCompletedGoal(circle.getGoalAmount(), System.currentTimeMillis())) {
            member.markAsCompleted();
            Log.i(TAG, "Member completed goal! Marking as completed.");
        }
        
        saveMemberUpdate(circleId, member, memberDocId, callback);
    }
    
    private void saveMemberUpdate(String circleId, CircleMember member,
                                 String memberDocId, OperationCallback callback) {
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_MEMBERS)
            .document(memberDocId)
            .set(member)
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Contribution updated");
                String message = member.isCompleted()
                    ? "Congratulations! Goal achieved!"
                    : "Contribution updated";
                updateCircleMemberContributions(circleId);
                checkCircleWarnings(circleId, message, callback);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error updating contribution: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    private void checkCircleWarnings(String circleId, String message,
                                    OperationCallback callback) {
        getCircleById(circleId, new SingleCircleCallback() {
            @Override
            public void onSuccess(SavingsCircle updatedCircle) {
                com.example.sprintproject.service.SavingsCircleWarningService
                    .getInstance().checkCircle(updatedCircle);
                callback.onSuccess(message);
            }
            
            @Override
            public void onError(String error) {
                callback.onSuccess(message);
            }
        });
    }
    
    /**
     * Update circle's memberContributions map by recalculating from all members
     * @param circleId Circle ID
     */
    private void updateCircleMemberContributions(String circleId) {
        // Get all members and recalculate the memberContributions map
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_MEMBERS)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                Map<String, Double> memberContributions = new HashMap<>();
                
                for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                    CircleMember member = doc.toObject(CircleMember.class);
                    if (member != null && member.getMemberId() != null) {
                        memberContributions.put(member.getMemberId(), member.getContribution());
                    }
                }
                
                // Update the circle document with the new memberContributions map
                db.collection(COLLECTION_CIRCLES)
                    .document(circleId)
                    .update("memberContributions", memberContributions)
                    .addOnSuccessListener(aVoid -> 
                        Log.i(TAG, "Circle memberContributions map updated"))
                    .addOnFailureListener(e ->
                        Log.e(TAG, "Error updating memberContributions map: " + e.getMessage())
                    );
            })
            .addOnFailureListener(e ->
                Log.e(TAG, "Error fetching members for contribution update: " + e.getMessage())
            );
    }
    
    // Callback interfaces (following BudgetRepository pattern)
    
    /**
     * Callback for single operation results
     */
    public interface OperationCallback {
        void onSuccess(String message);
        void onError(String error);
    }
    
    /**
     * Callback for circle list operations
     */
    public interface CircleCallback {
        void onSuccess(List<SavingsCircle> circles);
        void onError(String error);
    }
    
    /**
     * Callback for single circle operations
     */
    public interface SingleCircleCallback {
        void onSuccess(SavingsCircle circle);
        void onError(String error);
    }
    
    /**
     * Callback for invitation list operations
     */
    public interface InvitationCallback {
        void onSuccess(List<CircleInvitation> invitations);
        void onError(String error);
    }
    
    /**
     * Callback for member list operations
     */
    public interface MemberCallback {
        void onSuccess(List<CircleMember> members);
        void onError(String error);
    }
    
    /**
     * Listener interface for real-time circle updates
     */
    public interface CircleUpdateListener {
        void onCircleUpdated(SavingsCircle circle);
        void onError(String error);
    }
    
    /**
     * Callback for pending invitations list operations
     */
    public interface PendingInvitationsCallback {
        void onInvitationsLoaded(List<Map<String, Object>> invitations);
        void onError(String error);
    }
}
