package com.example.sprintproject.constants;

/**
 * Centralized error messages used across the application.
 * Prevents string literal duplication and ensures consistency.
 */
public final class ErrorMessages {
    
    // Prevent instantiation
    private ErrorMessages() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    // Authentication errors
    public static final String ERROR_USER_NOT_AUTHENTICATED = "User not authenticated";
    // Keep for backward compatibility
    public static final String USER_NOT_AUTHENTICATED = "User not authenticated";
    public static final String USER_ID_NULL = "User ID is null";
    public static final String USER_IDS_NULL = "User IDs are null";
    public static final String USER_OR_EMAIL_NULL = "User ID or email is null";
    public static final String USER_OR_ID_NULL = "User or user ID is null";
    public static final String ERROR_USER_ID_NULL_OR_EMPTY = "User ID is null or empty";
    
    // Expense errors
    public static final String ERROR_FETCHING_EXPENSE = "Error fetching expense: ";
    public static final String ERROR_FETCHING_EXPENSES = "Error fetching expenses: ";
    public static final String ERROR_FETCHING_BUDGET_EXPENSES = "Error fetching budget expenses: ";
    public static final String ERROR_EXPENSE_NOT_FOUND = "Expense not found";
    public static final String ERROR_CREATING_EXPENSE = "Error creating expense: ";
    public static final String ERROR_UPDATING_EXPENSE = "Error updating expense: ";
    public static final String ERROR_DELETING_EXPENSE = "Error deleting expense: ";
    public static final String ERROR_ADDING_SAMPLES = "Error adding samples: ";
    public static final String ERROR_REALTIME_UPDATE = "Real-time update error: ";
    public static final String ERROR_INITIALIZING_COLLECTION =
            "Error initializing expenses collection: ";
    
    // Storage errors
    public static final String ERROR_NULL_IMAGE_OR_USER = "Image bytes or User ID is null";
    public static final String ERROR_NULL_USER_ID = "User ID is null";
    public static final String ERROR_GETTING_DOWNLOAD_URL = "Error getting download URL: ";
    public static final String ERROR_UPLOADING_IMAGE = "Error uploading image";
    public static final String ERROR_UPLOADING_IMAGE_PREFIX = "Error uploading image: ";
    public static final String ERROR_DELETING_IMAGE = "Error deleting image: ";
    public static final String ERROR_GETTING_IMAGE_URL = "Error getting image URL: ";
    public static final String ERROR_CODE_404 = "404";
    public static final String ERROR_OBJECT_NOT_EXIST = "Object does not exist";
    public static final String ERROR_CODE_403 = "403";
    public static final String ERROR_PERMISSION_DENIED = "Permission denied";
    public static final String ERROR_STORAGE_NOT_ENABLED =
            "Firebase Storage is not enabled. Please enable Storage in Firebase Console.";
    public static final String ERROR_PERMISSION_DENIED_RULES =
            "Permission denied. Check Firebase Storage security rules.";
    
    // User repository errors
    public static final String ERROR_QUERY_EMPTY = "Query is empty";
    public static final String ERROR_THEME_PREFERENCE_NULL = "User ID or theme preference is null";
    public static final String ERROR_STATS_NULL = "User ID or stats is null/empty";
    public static final String ERROR_CHECKING_USER = "Error checking user: ";
    public static final String ERROR_CREATING_USER = "Error creating user: ";
    public static final String ERROR_FETCHING_USER = "Error fetching user: ";
    public static final String ERROR_UPDATING_THEME = "Error updating theme preference: ";
    public static final String ERROR_UPDATING_PROFILE_PICTURE = "Error updating profile picture: ";
    public static final String ERROR_UPDATING_STATS = "Error updating stats: ";
    public static final String ERROR_UPDATING_EXPENSES_COUNT = "Error updating expenses count: ";
    public static final String ERROR_UPDATING_BUDGETS_COUNT = "Error updating budgets count: ";
    public static final String ERROR_SEARCHING_USERS = "Error searching users: ";
    public static final String ERROR_SENDING_FRIEND_REQUEST = "Error sending friend request: ";
    public static final String ERROR_ACCEPTING_FRIEND_REQUEST = "Error accepting friend request: ";
    public static final String ERROR_DECLINING_FRIEND_REQUEST = "Error declining friend request: ";
    public static final String ERROR_REMOVING_FRIEND = "Error removing friend: ";
    public static final String ERROR_PARSING_USER_DATA = "Error parsing user data";
    public static final String ERROR_USER_NOT_FOUND = "User not found";
    public static final String ERROR_CANNOT_FRIEND_YOURSELF =
            "Cannot send friend request to yourself";
    
    // Login errors
    public static final String ERROR_INVALID_EMAIL = "Invalid email format.";
    public static final String ERROR_USER_EXISTS = "This user already exists";
    public static final String ERROR_REGISTRATION_FAILED = "Registration Failed: ";
    public static final String ERROR_KEYWORD_ALREADY_IN_USE = "already in use";
    public static final String ERROR_KEYWORD_EXISTS = "exists";
    
    // Profile errors
    public static final String ERROR_INVALID_AVATAR = "Invalid avatar selection";
    
    // Dashboard errors
    public static final String ERROR_LOADING_BUDGETS = "Failed to load budgets: ";
}
