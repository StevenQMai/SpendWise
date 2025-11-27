package com.example.sprintproject.constants;

/**
 * Centralized success messages used across the application.
 * Prevents string literal duplication and ensures consistency.
 */
public final class SuccessMessages {
    
    // Prevent instantiation
    private SuccessMessages() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    // Authentication success
    public static final String LOGIN_SUCCESSFUL = "Login Successful";
    public static final String ACCOUNT_CREATED = "Account Creation Successful!";
    
    // Expense success
    public static final String SUCCESS_EXPENSE_CREATED = "Expense created successfully";
    public static final String SUCCESS_EXPENSE_UPDATED = "Expense updated successfully";
    public static final String SUCCESS_EXPENSE_DELETED = "Expense deleted successfully";
    public static final String SUCCESS_SAMPLES_ADDED = "Sample expenses added";
    public static final String SUCCESS_COLLECTION_INITIALIZED =
            "Expenses collection initialized";
    // Keep for backward compatibility
    public static final String EXPENSE_CREATED = "Expense created successfully";
    // Keep for backward compatibility
    public static final String EXPENSE_UPDATED = "Expense updated successfully";
    // Keep for backward compatibility
    public static final String EXPENSE_DELETED = "Expense deleted successfully";
    // Keep for backward compatibility
    public static final String SAMPLES_ADDED = "Sample expenses added";
    // Keep for backward compatibility
    public static final String COLLECTION_INITIALIZED =
            "Expenses collection initialized";
    
    // Storage success
    public static final String PROFILE_PICTURE_DELETED = "Profile picture deleted successfully";
    public static final String PROFILE_PICTURE_DELETED_MSG = "Profile picture deleted";
    
    // User repository success
    public static final String USER_DOCUMENT_EXISTS = "User document exists";
    public static final String USER_DOCUMENT_CREATED = "User document created";
    public static final String THEME_UPDATED = "Theme preference updated";
    public static final String PROFILE_PICTURE_UPDATED = "Profile picture updated";
    public static final String STATS_UPDATED = "Stats updated";
    public static final String EXPENSES_COUNT_UPDATED = "Expenses count updated";
    public static final String BUDGETS_COUNT_UPDATED = "Budgets count updated";
    public static final String FRIEND_REQUEST_SENT = "Friend request sent";
    public static final String FRIEND_REQUEST_ACCEPTED = "Friend request accepted";
    public static final String FRIEND_REQUEST_DECLINED = "Friend request declined";
    public static final String FRIEND_REMOVED = "Friend removed";
    
    // Profile success
    public static final String AVATAR_UPDATED = "Avatar updated";
}
