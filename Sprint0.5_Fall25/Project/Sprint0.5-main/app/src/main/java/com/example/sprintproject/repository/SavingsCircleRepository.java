package com.example.sprintproject.repository;

import android.util.Log;

import com.example.sprintproject.model.CircleInvitation;
import com.example.sprintproject.model.SavingsCircle;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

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
    
    private static final String COLLECTION_CIRCLES = "savingsCircles";
    private static final String COLLECTION_INVITATIONS = "invitations";
    private static final String FIELD_MEMBER_IDS = "memberIds";
    private static final String FIELD_STATUS = "status";
    private static final String FIELD_RESPONDED_AT = "respondedAt";
    private static final String FIELD_INVITEE_EMAIL = "inviteeEmail";
    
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
        String circleId = db.collection(COLLECTION_CIRCLES).document().getId();
        circle.setCircleId(circleId);
        
        // Ensure creator is in memberIds
        List<String> memberIds = new ArrayList<>(circle.getMemberIds());
        if (!memberIds.contains(userId)) {
            memberIds.add(userId);
            circle.setMemberIds(memberIds);
        }
        
        Log.i(TAG, "Creating circle: " + circle.getGroupName());
        
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .set(circle)
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Circle created successfully: " + circleId);
                callback.onSuccess("Circle created successfully!");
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
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        Log.i(TAG, "Fetching circles for user: " + userId);
        
        db.collection(COLLECTION_CIRCLES)
            .whereArrayContains(FIELD_MEMBER_IDS, userId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<SavingsCircle> circles = new ArrayList<>();
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    try {
                        SavingsCircle circle = document.toObject(SavingsCircle.class);
                        circles.add(circle);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing circle: " + e.getMessage());
                    }
                }
                
                Log.i(TAG, "Fetched " + circles.size() + " circles");
                callback.onSuccess(circles);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching circles: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Get a specific circle by ID
     * @param circleId Circle ID
     * @param callback Callback for result
     */
    public void getCircleById(String circleId, SingleCircleCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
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
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching circle: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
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
     * @param circle The savings circle to create invitation for
     * @param inviteeEmail Email address of person to invite
     * @param callback Callback for operation result
     */
    private void createInvitationDocument(SavingsCircle circle, String inviteeEmail,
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
            inviteeEmail
        );
        invitation.setInvitationId(invitationId);
        
        Log.i(TAG, "Sending invitation to: " + inviteeEmail);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circle.getCircleId())
            .collection(COLLECTION_INVITATIONS)
            .document(invitationId)
            .set(invitation)
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Invitation sent successfully");
                callback.onSuccess("Invitation sent!");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error sending invitation: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Get pending invitations for current user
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
        
        // Query across all circles for invitations to this email
        db.collectionGroup(COLLECTION_INVITATIONS)
            .whereEqualTo(FIELD_INVITEE_EMAIL, userEmail)
            .whereEqualTo(FIELD_STATUS, CircleInvitation.STATUS_PENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<CircleInvitation> invitations = new ArrayList<>();
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    try {
                        CircleInvitation invitation = 
                            document.toObject(CircleInvitation.class);
                        invitations.add(invitation);
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing invitation: " + e.getMessage());
                    }
                }
                
                Log.i(TAG, "Fetched " + invitations.size() + " invitations");
                callback.onSuccess(invitations);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching invitations: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Accept an invitation (adds user to circle)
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
        Log.i(TAG, "Accepting invitation: " + invitationId);
        
        // Use batch write for atomic operation (SonarQube: data consistency)
        WriteBatch batch = db.batch();
        
        // Update invitation status
        batch.update(
            db.collection(COLLECTION_CIRCLES)
                .document(circleId)
                .collection(COLLECTION_INVITATIONS)
                .document(invitationId),
            FIELD_STATUS, CircleInvitation.STATUS_ACCEPTED,
            FIELD_RESPONDED_AT, System.currentTimeMillis()
        );
        
        // Add user to circle's member list (using Firestore array union)
        batch.update(
            db.collection(COLLECTION_CIRCLES).document(circleId),
            FIELD_MEMBER_IDS, com.google.firebase.firestore.FieldValue.arrayUnion(userId)
        );
        
        batch.commit()
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Invitation accepted successfully");
                callback.onSuccess("Joined circle successfully!");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error accepting invitation: " + e.getMessage());
                callback.onError(ERROR_PREFIX + e.getMessage());
            });
    }
    
    /**
     * Decline an invitation
     * @param circleId Circle ID
     * @param invitationId Invitation ID
     * @param callback Callback for result
     */
    public void declineInvitation(String circleId, String invitationId,
                                 OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }
        
        Log.i(TAG, "Declining invitation: " + invitationId);
        
        db.collection(COLLECTION_CIRCLES)
            .document(circleId)
            .collection(COLLECTION_INVITATIONS)
            .document(invitationId)
            .update(
                FIELD_STATUS, CircleInvitation.STATUS_DECLINED,
                FIELD_RESPONDED_AT, System.currentTimeMillis()
            )
            .addOnSuccessListener(aVoid -> {
                Log.i(TAG, "Invitation declined");
                callback.onSuccess("Invitation declined");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error declining invitation: " + e.getMessage());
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
     * Listener interface for real-time circle updates
     */
    public interface CircleUpdateListener {
        void onCircleUpdated(SavingsCircle circle);
        void onError(String error);
    }
}
