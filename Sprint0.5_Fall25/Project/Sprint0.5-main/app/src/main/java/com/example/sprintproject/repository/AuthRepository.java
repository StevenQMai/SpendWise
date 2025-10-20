package com.example.sprintproject.repository;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Singleton repository for Authentication operations
 * Mediates all FirebaseAuth operations
 */
public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private static AuthRepository instance;
    private final FirebaseAuth auth;

    private AuthRepository() {
        auth = FirebaseAuth.getInstance();
    }

    /**
     * Get singleton instance of AuthRepository
     * @return the singleton instance
     */
    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    /**
     * Sign in with email and password
     * @param email the user's email
     * @param password the user's password
     * @param callback callback for authentication result
     */
    public void signInWithEmailAndPassword(String email, String password,
                                           AuthCallback callback) {
        if (email == null || password == null) {
            callback.onError("Email or password is null");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        callback.onSuccess(user);
                    } else {
                        String errorMsg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed";
                        Log.e(TAG, "Login error: " + errorMsg);
                        callback.onError(errorMsg);
                    }
                });
    }

    /**
     * Create a new user with email and password
     * @param email the user's email
     * @param password the user's password
     * @param callback callback for authentication result
     */
    public void createUserWithEmailAndPassword(String email, String password,
                                               AuthCallback callback) {
        if (email == null || password == null) {
            callback.onError("Email or password is null");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        callback.onSuccess(user);
                    } else {
                        String errorMsg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Account creation failed";
                        Log.e(TAG, "Account creation error: " + errorMsg);
                        callback.onError(errorMsg);
                    }
                });
    }

    /**
     * Get the currently signed-in user
     * @return the current FirebaseUser or null if not signed in
     */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /**
     * Sign out the current user
     */
    public void signOut() {
        auth.signOut();
    }

    /**
     * Callback interface for authentication operations
     */
    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(String error);
    }
}
