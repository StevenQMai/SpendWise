package com.example.sprintproject.repository;

import android.net.Uri;
import android.util.Log;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

/**
 * Singleton repository for Firebase Storage operations
 * Handles profile picture upload/download/delete operations
 */
public class StorageRepository {
    private static final String TAG = "StorageRepository";
    private static final String PROFILE_PICTURES_PATH = "profile_pictures";
    
    private static StorageRepository instance;
    private final FirebaseStorage storage;
    private final StorageReference storageRef;

    private StorageRepository() {
        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();
    }

    /**
     * Get singleton instance of StorageRepository
     * @return the singleton instance
     */
    public static synchronized StorageRepository getInstance() {
        if (instance == null) {
            instance = new StorageRepository();
        }
        return instance;
    }

    /**
     * Upload a profile picture to Firebase Storage
     * @param imageUri the URI of the image to upload
     * @param userId the user ID (used as filename)
     * @param callback callback for upload result
     */
    public void uploadProfilePicture(Uri imageUri, String userId, UploadCallback callback) {
        if (imageUri == null || userId == null) {
            callback.onError("Image URI or User ID is null");
            return;
        }

        StorageReference profilePicRef = storageRef
                .child(PROFILE_PICTURES_PATH)
                .child(userId + ".jpg");

        UploadTask uploadTask = profilePicRef.putFile(imageUri);

        uploadTask.addOnProgressListener(taskSnapshot -> {
            double progress = (100.0 * taskSnapshot.getBytesTransferred()) 
                / taskSnapshot.getTotalByteCount();
            callback.onProgress((int) progress);
        }).addOnSuccessListener(taskSnapshot -> {
            // Get download URL
            profilePicRef.getDownloadUrl().addOnSuccessListener(uri -> {
                Log.d(TAG, "Profile picture uploaded successfully: " + uri.toString());
                callback.onSuccess(uri.toString());
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Error getting download URL: " + e.getMessage());
                callback.onError("Error getting download URL: " + e.getMessage());
            });
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error uploading profile picture: " + e.getMessage());
            callback.onError("Error uploading image: " + e.getMessage());
        });
    }

    /**
     * Delete a profile picture from Firebase Storage
     * @param userId the user ID
     * @param callback callback for delete result
     */
    public void deleteProfilePicture(String userId, OperationCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        StorageReference profilePicRef = storageRef
                .child(PROFILE_PICTURES_PATH)
                .child(userId + ".jpg");

        profilePicRef.delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Profile picture deleted successfully");
                    callback.onSuccess("Profile picture deleted");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting profile picture: " + e.getMessage());
                    callback.onError("Error deleting image: " + e.getMessage());
                });
    }

    /**
     * Get the download URL for a profile picture
     * @param userId the user ID
     * @param callback callback with download URL
     */
    public void getProfilePictureUrl(String userId, UrlCallback callback) {
        if (userId == null) {
            callback.onError("User ID is null");
            return;
        }

        StorageReference profilePicRef = storageRef
                .child(PROFILE_PICTURES_PATH)
                .child(userId + ".jpg");

        profilePicRef.getDownloadUrl()
                .addOnSuccessListener(uri -> {
                    Log.d(TAG, "Profile picture URL retrieved: " + uri.toString());
                    callback.onSuccess(uri.toString());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting profile picture URL: " + e.getMessage());
                    callback.onError("Error getting image URL: " + e.getMessage());
                });
    }

    /**
     * Callback interface for upload operations
     */
    public interface UploadCallback {
        void onSuccess(String downloadUrl);
        void onProgress(int progress);
        void onError(String error);
    }

    /**
     * Callback interface for delete operations
     */
    public interface OperationCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    /**
     * Callback interface for getting download URLs
     */
    public interface UrlCallback {
        void onSuccess(String url);
        void onError(String error);
    }
}
