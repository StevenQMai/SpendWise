package com.example.sprintproject.repository;

import android.util.Log;

import com.example.sprintproject.model.Friend;
import com.example.sprintproject.model.User;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton repository for User data access
 * Mediates all Firestore operations related to user documents
 */
public class UserRepository {
    private static final String TAG = "UserRepository";
    private static final String COLLECTION_USERS = "users";
    
    private static UserRepository instance;
    private final FirebaseFirestore db;

    private UserRepository() {
        db = FirebaseFirestore.getInstance();
    }

    /**
     * Get singleton instance of UserRepository
     * @return the singleton instance
     */
    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    /**
     * Check if user document exists in Firestore and create it if not
     * @param userId the user ID from FirebaseAuth
     * @param email the user's email
     * @param callback callback for operation result
     */
    public void checkAndCreateUserDocument(String userId, String email,
                                           OperationCallback callback) {
        if (userId == null || email == null) {
            callback.onError("User ID or email is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        // User document doesn't exist, create it
                        // Extract username from email (part before @)
                        String username = email != null ? email.split("@")[0] : "user";
                        User newUser = new User(userId, email, username);
                        newUser.setUsername(username);
                        createUser(newUser, callback);
                    } else {
                        // User document already exists
                        callback.onSuccess("User document exists");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking user document: " + e.getMessage());
                    callback.onError("Error checking user: " + e.getMessage());
                });
    }

    /**
     * Create a new user document in Firestore
     * @param user the user to create
     * @param callback callback for operation result
     */
    public void createUser(User user, OperationCallback callback) {
        if (user == null || user.getUid() == null) {
            callback.onError("User or user ID is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User document created successfully");
                    callback.onSuccess("User document created");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error creating user document: " + e.getMessage());
                    callback.onError("Error creating user: " + e.getMessage());
                });
    }

    /**
     * Get a user by ID from Firestore
     * @param userId the user ID to fetch
     * @param callback callback for fetching the user
     */
    public void getUserById(String userId, UserCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            callback.onSuccess(user);
                        } else {
                            callback.onError("Error parsing user data");
                        }
                    } else {
                        callback.onError("User not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching user: " + e.getMessage());
                    callback.onError("Error fetching user: " + e.getMessage());
                });
    }

    /**
     * Update user's theme preference in Firestore
     * @param userId the user ID
     * @param themePreference the theme preference ("light" or "dark")
     * @param callback callback for operation result
     */
    public void updateUserThemePreference(String userId, String themePreference,
                                         OperationCallback callback) {
        if (userId == null || themePreference == null) {
            callback.onError("User ID or theme preference is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .update("themePreference", themePreference)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Theme preference updated successfully");
                    callback.onSuccess("Theme preference updated");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating theme preference: " + e.getMessage());
                    callback.onError("Error updating theme preference: " + e.getMessage());
                });
    }

    /**
     * Get user's theme preference from Firestore
     * @param userId the user ID
     * @param callback callback for fetching the theme preference
     */
    public void getUserThemePreference(String userId, ThemeCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String themePreference = documentSnapshot.getString("themePreference");
                        if (themePreference != null) {
                            callback.onSuccess(themePreference);
                        } else {
                            // No theme preference set, return null to use default
                            callback.onSuccess(null);
                        }
                    } else {
                        callback.onError("User not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching theme preference: " + e.getMessage());
                    callback.onError("Error fetching theme preference: " + e.getMessage());
                });
    }

    /**
     * Update user's profile picture URL
     * @param userId the user ID
     * @param profilePictureUrl the URL of the profile picture
     * @param callback callback for operation result
     */
    public void updateProfilePicture(String userId, String profilePictureUrl,
                                    OperationCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .update("profilePictureUrl", profilePictureUrl)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Profile picture updated successfully");
                    callback.onSuccess("Profile picture updated");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating profile picture: " + e.getMessage());
                    callback.onError("Error updating profile picture: " + e.getMessage());
                });
    }

    /**
     * Update user statistics
     * @param userId the user ID
     * @param stats map containing stats to update
     * @param callback callback for operation result
     */
    public void updateUserStats(String userId, Map<String, Object> stats,
                               OperationCallback callback) {
        if (userId == null || stats == null || stats.isEmpty()) {
            callback.onError("User ID or stats is null/empty");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .update(stats)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User stats updated successfully");
                    callback.onSuccess("Stats updated");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating user stats: " + e.getMessage());
                    callback.onError("Error updating stats: " + e.getMessage());
                });
    }

    /**
     * Increment total expenses logged for a user
     * @param userId the user ID
     * @param callback callback for operation result
     */
    public void incrementExpensesLogged(String userId, OperationCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .update("totalExpensesLogged", FieldValue.increment(1))
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Expenses count incremented");
                    callback.onSuccess("Expenses count updated");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error incrementing expenses: " + e.getMessage());
                    callback.onError("Error updating expenses count: " + e.getMessage());
                });
    }

    /**
     * Increment total budgets created for a user
     * @param userId the user ID
     * @param callback callback for operation result
     */
    public void incrementBudgetsCreated(String userId, OperationCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        db.collection(COLLECTION_USERS)
                .document(userId)
                .update("totalBudgetsCreated", FieldValue.increment(1))
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Budgets count incremented");
                    callback.onSuccess("Budgets count updated");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error incrementing budgets: " + e.getMessage());
                    callback.onError("Error updating budgets count: " + e.getMessage());
                });
    }

    /**
     * Search users by email
     * @param query the email query
     * @param callback callback with search results
     */
    public void searchUsersByEmail(String query, UsersCallback callback) {
        if (query == null || query.trim().isEmpty()) {
            callback.onError("Query is empty");
            return;
        }

        db.collection(COLLECTION_USERS)
                .whereGreaterThanOrEqualTo("email", query)
                .whereLessThanOrEqualTo("email", query + "\uf8ff")
                .limit(20)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> users = new ArrayList<>();
                    queryDocumentSnapshots.forEach(doc -> {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            users.add(user);
                        }
                    });
                    callback.onSuccess(users);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error searching users by email: " + e.getMessage());
                    callback.onError("Error searching users: " + e.getMessage());
                });
    }

    /**
     * Search users by username
     * @param query the username query
     * @param callback callback with search results
     */
    public void searchUsersByUsername(String query, UsersCallback callback) {
        if (query == null || query.trim().isEmpty()) {
            callback.onError("Query is empty");
            return;
        }

        db.collection(COLLECTION_USERS)
                .whereGreaterThanOrEqualTo("username", query)
                .whereLessThanOrEqualTo("username", query + "\uf8ff")
                .limit(20)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> users = new ArrayList<>();
                    queryDocumentSnapshots.forEach(doc -> {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            users.add(user);
                        }
                    });
                    callback.onSuccess(users);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error searching users by username: " + e.getMessage());
                    callback.onError("Error searching users: " + e.getMessage());
                });
    }

    /**
     * Send a friend request
     * @param fromUserId the user sending the request
     * @param toUserId the user receiving the request
     * @param callback callback for operation result
     */
    public void sendFriendRequest(String fromUserId, String toUserId,
                                  OperationCallback callback) {
        if (fromUserId == null || toUserId == null) {
            callback.onError("User IDs are null");
            return;
        }

        if (fromUserId.equals(toUserId)) {
            callback.onError("Cannot send friend request to yourself");
            return;
        }

        // Use Firestore batch to update both users atomically
        db.runTransaction(transaction -> {
            // Add to sender's friendRequestsSent
            transaction.update(
                db.collection(COLLECTION_USERS).document(fromUserId),
                "friendRequestsSent", FieldValue.arrayUnion(toUserId)
            );
            
            // Add to receiver's friendRequests
            transaction.update(
                db.collection(COLLECTION_USERS).document(toUserId),
                "friendRequests", FieldValue.arrayUnion(fromUserId)
            );
            
            return null;
        }).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Friend request sent successfully");
            callback.onSuccess("Friend request sent");
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error sending friend request: " + e.getMessage());
            callback.onError("Error sending friend request: " + e.getMessage());
        });
    }

    /**
     * Accept a friend request
     * @param userId the user accepting the request
     * @param friendId the user who sent the request
     * @param callback callback for operation result
     */
    public void acceptFriendRequest(String userId, String friendId,
                                   OperationCallback callback) {
        if (userId == null || friendId == null) {
            callback.onError("User IDs are null");
            return;
        }

        db.runTransaction(transaction -> {
            // Remove from receiver's friendRequests
            transaction.update(
                db.collection(COLLECTION_USERS).document(userId),
                "friendRequests", FieldValue.arrayRemove(friendId)
            );
            
            // Remove from sender's friendRequestsSent
            transaction.update(
                db.collection(COLLECTION_USERS).document(friendId),
                "friendRequestsSent", FieldValue.arrayRemove(userId)
            );
            
            // Add to both users' friendsList
            transaction.update(
                db.collection(COLLECTION_USERS).document(userId),
                "friendsList", FieldValue.arrayUnion(friendId)
            );
            
            transaction.update(
                db.collection(COLLECTION_USERS).document(friendId),
                "friendsList", FieldValue.arrayUnion(userId)
            );
            
            return null;
        }).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Friend request accepted successfully");
            callback.onSuccess("Friend request accepted");
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error accepting friend request: " + e.getMessage());
            callback.onError("Error accepting friend request: " + e.getMessage());
        });
    }

    /**
     * Decline a friend request
     * @param userId the user declining the request
     * @param friendId the user who sent the request
     * @param callback callback for operation result
     */
    public void declineFriendRequest(String userId, String friendId,
                                    OperationCallback callback) {
        if (userId == null || friendId == null) {
            callback.onError("User IDs are null");
            return;
        }

        db.runTransaction(transaction -> {
            // Remove from receiver's friendRequests
            transaction.update(
                db.collection(COLLECTION_USERS).document(userId),
                "friendRequests", FieldValue.arrayRemove(friendId)
            );
            
            // Remove from sender's friendRequestsSent
            transaction.update(
                db.collection(COLLECTION_USERS).document(friendId),
                "friendRequestsSent", FieldValue.arrayRemove(userId)
            );
            
            return null;
        }).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Friend request declined");
            callback.onSuccess("Friend request declined");
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error declining friend request: " + e.getMessage());
            callback.onError("Error declining friend request: " + e.getMessage());
        });
    }

    /**
     * Remove a friend
     * @param userId the user removing the friend
     * @param friendId the friend to remove
     * @param callback callback for operation result
     */
    public void removeFriend(String userId, String friendId, OperationCallback callback) {
        if (userId == null || friendId == null) {
            callback.onError("User IDs are null");
            return;
        }

        db.runTransaction(transaction -> {
            // Remove from both users' friendsList
            transaction.update(
                db.collection(COLLECTION_USERS).document(userId),
                "friendsList", FieldValue.arrayRemove(friendId)
            );
            
            transaction.update(
                db.collection(COLLECTION_USERS).document(friendId),
                "friendsList", FieldValue.arrayRemove(userId)
            );
            
            return null;
        }).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Friend removed successfully");
            callback.onSuccess("Friend removed");
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error removing friend: " + e.getMessage());
            callback.onError("Error removing friend: " + e.getMessage());
        });
    }

    /**
     * Get list of friends for a user
     * @param userId the user ID
     * @param callback callback with friends list
     */
    public void getFriendsList(String userId, FriendsCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        getUserById(userId, new UserCallback() {
            @Override
            public void onSuccess(User user) {
                List<String> friendIds = user.getFriendsList();
                if (friendIds == null || friendIds.isEmpty()) {
                    callback.onSuccess(new ArrayList<>());
                    return;
                }

                // Fetch friend details
                List<Friend> friends = new ArrayList<>();
                int[] counter = {0};
                
                for (String friendId : friendIds) {
                    getUserById(friendId, new UserCallback() {
                        @Override
                        public void onSuccess(User friendUser) {
                            Friend friend = new Friend(
                                friendUser.getUid(),
                                friendUser.getUsername() != null ? friendUser.getUsername() 
                                    : friendUser.getEmail().split("@")[0],
                                friendUser.getEmail(),
                                "accepted"
                            );
                            friend.setProfilePictureUrl(friendUser.getProfilePictureUrl());
                            friends.add(friend);
                            
                            counter[0]++;
                            if (counter[0] == friendIds.size()) {
                                callback.onSuccess(friends);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            counter[0]++;
                            if (counter[0] == friendIds.size()) {
                                callback.onSuccess(friends);
                            }
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    /**
     * Get pending friend requests for a user
     * @param userId the user ID
     * @param callback callback with friend requests list
     */
    public void getPendingFriendRequests(String userId, FriendsCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        getUserById(userId, new UserCallback() {
            @Override
            public void onSuccess(User user) {
                List<String> requestIds = user.getFriendRequests();
                if (requestIds == null || requestIds.isEmpty()) {
                    callback.onSuccess(new ArrayList<>());
                    return;
                }

                // Fetch requester details
                List<Friend> requests = new ArrayList<>();
                int[] counter = {0};
                
                for (String requesterId : requestIds) {
                    getUserById(requesterId, new UserCallback() {
                        @Override
                        public void onSuccess(User requesterUser) {
                            Friend request = new Friend(
                                requesterUser.getUid(),
                                requesterUser.getUsername() != null ? requesterUser.getUsername() 
                                    : requesterUser.getEmail().split("@")[0],
                                requesterUser.getEmail(),
                                "pending"
                            );
                            request.setProfilePictureUrl(requesterUser.getProfilePictureUrl());
                            requests.add(request);
                            
                            counter[0]++;
                            if (counter[0] == requestIds.size()) {
                                callback.onSuccess(requests);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            counter[0]++;
                            if (counter[0] == requestIds.size()) {
                                callback.onSuccess(requests);
                            }
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    /**
     * Callback interface for user operations (create, update, delete)
     */
    public interface OperationCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    /**
     * Callback interface for fetching individual user
     */
    public interface UserCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    /**
     * Callback interface for fetching theme preference
     */
    public interface ThemeCallback {
        void onSuccess(String themePreference); // null if not set
        void onError(String error);
    }

    /**
     * Callback interface for fetching multiple users
     */
    public interface UsersCallback {
        void onSuccess(List<User> users);
        void onError(String error);
    }

    /**
     * Callback interface for fetching friends
     */
    public interface FriendsCallback {
        void onSuccess(List<Friend> friends);
        void onError(String error);
    }
}
