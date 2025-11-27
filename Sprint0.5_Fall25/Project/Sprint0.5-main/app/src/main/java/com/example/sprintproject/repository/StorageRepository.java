package com.example.sprintproject.repository;

import android.util.Log;

import com.example.sprintproject.constants.ErrorMessages;
import com.example.sprintproject.constants.SuccessMessages;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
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
        // Log storage bucket for debugging
        Log.d(TAG, "Firebase Storage initialized. Bucket: " + storageRef.getBucket());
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
     * @param imageBytes the byte array of the image to upload
     * @param userId the user ID (used as filename)
     * @param callback callback for upload result
     */
    public void uploadProfilePicture(byte[] imageBytes, String userId, UploadCallback callback) {
        if (imageBytes == null || userId == null) {
            callback.onError(ErrorMessages.ERROR_NULL_IMAGE_OR_USER);
            return;
        }

        StorageReference profilePicRef = storageRef
                .child(PROFILE_PICTURES_PATH)
                .child(userId + ".jpg");

        // Create metadata with content type
        StorageMetadata metadata = new StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build();

        // Log upload path for debugging
        Log.d(TAG, "Uploading profile picture to path: " + profilePicRef.getPath());
        Log.d(TAG, "Storage bucket: " + storageRef.getBucket());

        UploadTask uploadTask = profilePicRef.putBytes(imageBytes, metadata);

        uploadTask.addOnProgressListener(taskSnapshot -> {
            double progress = (100.0 * taskSnapshot.getBytesTransferred()) 
                / taskSnapshot.getTotalByteCount();
            callback.onProgress((int) progress);
        }).addOnSuccessListener(taskSnapshot ->
            // Get download URL
            profilePicRef.getDownloadUrl().addOnSuccessListener(uri -> {
                Log.d(TAG, "Profile picture uploaded successfully: " + uri.toString());
                callback.onSuccess(uri.toString());
            }).addOnFailureListener(e -> {
                Log.e(TAG, ErrorMessages.ERROR_GETTING_DOWNLOAD_URL + e.getMessage());
                callback.onError(ErrorMessages.ERROR_GETTING_DOWNLOAD_URL + e.getMessage());
            })
        ).addOnFailureListener(e -> {
            String errorMsg = ErrorMessages.ERROR_UPLOADING_IMAGE;
            String errorMessage = e.getMessage();
            
            // Provide user-friendly error messages based on error type
            if (errorMessage != null) {
                if (errorMessage.contains(ErrorMessages.ERROR_CODE_404)
                        || errorMessage.contains(ErrorMessages.ERROR_OBJECT_NOT_EXIST)) {
                    errorMsg = ErrorMessages.ERROR_STORAGE_NOT_ENABLED;
                } else if (errorMessage.contains(ErrorMessages.ERROR_CODE_403)
                        || errorMessage.contains(ErrorMessages.ERROR_PERMISSION_DENIED)) {
                    errorMsg = ErrorMessages.ERROR_PERMISSION_DENIED_RULES;
                } else {
                    errorMsg = ErrorMessages.ERROR_UPLOADING_IMAGE_PREFIX + errorMessage;
                }
            }
            
            // Log detailed error information for debugging
            Log.e(TAG, "Error uploading profile picture", e);
            Log.e(TAG, "Error message: " + errorMessage);
            Log.e(TAG, "Error code: " + (e instanceof com.google.firebase.storage.StorageException 
                    ? ((com.google.firebase.storage.StorageException) e).getErrorCode()
                    : "Unknown"));
            
            callback.onError(errorMsg);
        });
    }

    /**
     * Delete a profile picture from Firebase Storage
     * @param userId the user ID
     * @param callback callback for delete result
     */
    public void deleteProfilePicture(String userId, OperationCallback callback) {
        if (userId == null) {
            callback.onError(ErrorMessages.ERROR_NULL_USER_ID);
            return;
        }

        StorageReference profilePicRef = storageRef
                .child(PROFILE_PICTURES_PATH)
                .child(userId + ".jpg");

        profilePicRef.delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, SuccessMessages.PROFILE_PICTURE_DELETED);
                    callback.onSuccess(SuccessMessages.PROFILE_PICTURE_DELETED_MSG);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting profile picture: " + e.getMessage());
                    callback.onError(ErrorMessages.ERROR_DELETING_IMAGE + e.getMessage());
                });
    }

    /**
     * Get the download URL for a profile picture
     * @param userId the user ID
     * @param callback callback with download URL
     */
    public void getProfilePictureUrl(String userId, UrlCallback callback) {
        if (userId == null) {
            callback.onError(ErrorMessages.ERROR_NULL_USER_ID);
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
                    callback.onError(ErrorMessages.ERROR_GETTING_IMAGE_URL + e.getMessage());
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
