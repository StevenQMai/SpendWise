package com.example.sprintproject.util;

import android.content.Context;
import android.content.res.Resources;

import com.example.sprintproject.R;
import com.example.sprintproject.constants.FieldNames;

import java.util.Arrays;
import java.util.List;

/**
 * Utility class for managing avatar resources
 */
public class AvatarHelper {
    
    // Private constructor to prevent instantiation
    private AvatarHelper() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    private static final List<String> AVAILABLE_AVATARS = Arrays.asList(
            "avatar_1", "avatar_2", "avatar_3", "avatar_4",
            "avatar_5", "avatar_6", "avatar_7", "avatar_8",
            "avatar_9", "avatar_10", "avatar_11", "avatar_12"
    );
    
    /**
     * Get list of available avatar IDs
     * @return List of avatar identifier strings
     */
    public static List<String> getAvailableAvatars() {
        return AVAILABLE_AVATARS;
    }
    
    /**
     * Get drawable resource ID from avatar identifier
     * @param context the context
     * @param avatarId the avatar identifier (e.g., "avatar_1")
     * @return the drawable resource ID, or 0 if not found
     */
    public static int getAvatarDrawableId(Context context, String avatarId) {
        if (avatarId == null || !isAvatarIdentifier(avatarId)) {
            return 0;
        }
        
        Resources resources = context.getResources();
        return resources.getIdentifier(avatarId, FieldNames.RESOURCE_TYPE_DRAWABLE,
                context.getPackageName());
    }
    
    /**
     * Check if a string is an avatar identifier
     * @param str the string to check
     * @return true if the string is an avatar identifier
     */
    public static boolean isAvatarIdentifier(String str) {
        return str != null && str.startsWith(FieldNames.AVATAR_PREFIX)
                && AVAILABLE_AVATARS.contains(str);
    }
    
    /**
     * Get default placeholder drawable ID
     * @return R.drawable.ic_avatar_placeholder
     */
    public static int getPlaceholderDrawableId() {
        return R.drawable.ic_avatar_placeholder;
    }
}

