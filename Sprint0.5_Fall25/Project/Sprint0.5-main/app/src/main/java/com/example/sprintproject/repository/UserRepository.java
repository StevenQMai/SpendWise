package com.example.sprintproject.repository;

import android.util.Log;

import com.example.sprintproject.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Singleton repository for User data access
 * Mediates all Firestore operations related to user documents
 */
public class UserRepository {
    private static final String TAG = "UserRepository";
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

        db.collection("users")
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

        db.collection("users")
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

        db.collection("users")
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
}
