package com.example.sprintproject.constants;

/**
 * Centralized field names for Firestore collections and documents.
 * Prevents string literal duplication and ensures consistency.
 */
public final class FieldNames {
    
    // Prevent instantiation
    private FieldNames() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    // Collection names
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_EXPENSES = "expenses";
    public static final String COLLECTION_BUDGETS = "budgets";
    public static final String COLLECTION_PROFILE_PICTURES = "profile_pictures";
    
    // User document fields
    public static final String FIELD_FRIEND_REQUESTS_SENT = "friendRequestsSent";
    public static final String FIELD_FRIEND_REQUESTS = "friendRequests";
    public static final String FIELD_FRIENDS_LIST = "friendsList";
    public static final String FIELD_THEME_PREFERENCE = "themePreference";
    
    // Placeholder identifiers
    public static final String PLACEHOLDER_DOCUMENT_ID = "_initialization";
    public static final String PLACEHOLDER_NAME = "_initialization_placeholder";
    
    // Resource types
    public static final String RESOURCE_TYPE_DRAWABLE = "drawable";
    public static final String AVATAR_PREFIX = "avatar_";
    
    // Common separators
    public static final String EMAIL_SEPARATOR = "@";
}
