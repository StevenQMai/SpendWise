package com.example.sprintproject.util;

import com.example.sprintproject.model.CircleMember;
import com.example.sprintproject.model.SavingsCircle;

/**
 * Factory for creating CircleMember objects .
 * Implements Factory pattern by centralizing object creation logic  . .
 */
public class CircleMemberFactory {
    
    private CircleMemberFactory() {
        // Private constructor to prevent instantiation .
    }
    
    /**
     * Create a new CircleMember for a user accepting an invitation  . .
     * @param userId User ID
     * @param circleId Circle ID
     * @param userEmail User's email
     * @param frequency Weekly or monthly
     * @param isCreator Whether this is the circle creator
     * @return New CircleMember instance, or null if invalid parameters
     */
    public static CircleMember createMember(String userId, String circleId, 
                                           String userEmail, String frequency, 
                                           boolean isCreator) {
        if (userId == null || circleId == null || userEmail == null || frequency == null) {
            return null;
        }
        return new CircleMember(userId, circleId, userEmail, frequency, isCreator);
    }
    
    /**
     * Create a CircleMember for the circle creator . 
     * @param circle The savings circle . 
     * @return New CircleMember instance for creator . 
     */
    public static CircleMember createCreatorMember(SavingsCircle circle) {
        if (circle == null || circle.getCreatorId() == null) {
            return null;
        }
        
        return new CircleMember(
            circle.getCreatorId(),
            circle.getCircleId(),
            circle.getCreatorEmail(),
            circle.getFrequency(),
            true  // isCreator = true
        );
    }
    
    /**
     * Create a CircleMember from an invitation acceptance . 
     * @param userId User accepting the invitation . 
     * @param userEmail User's email . 
     * @param circle The savings circle being joined . 
     * @return New CircleMember instance, or null if invalid parameters . 
     */
    public static CircleMember createFromInvitationAcceptance(String userId, 
                                                              String userEmail,
                                                              SavingsCircle circle) {
        if (circle == null || userId == null || userEmail == null) {
            return null;
        }
        
        return new CircleMember(
            userId,
            circle.getCircleId(),
            userEmail,
            circle.getFrequency(),
            false  // isCreator = false . 
        );
    }
    
    /**
     * Create a CircleMember from an invitation acceptance with frequency . 
     * Used when we have the invitation data but not full circle access . 
     * @param userId User accepting the invitation . 
     * @param circleId Circle ID from invitation . 
     * @param userEmail User's email . 
     * @param frequency Circle frequency from invitation . 
     * @return New CircleMember instance, or null if invalid parameters . 
     */
    public static CircleMember createFromInvitationAcceptance(String userId,
                                                              String circleId,
                                                              String userEmail,
                                                              String frequency) {
        if (userId == null || circleId == null || userEmail == null || frequency == null) {
            return null;
        }
        
        return new CircleMember(
            userId,
            circleId,
            userEmail,
            frequency,
            false  // isCreator = false
        );
    }
    
    /**
     * Create a CircleMember with custom acceptance time (for testing/migration)
     * @param userId User ID
     * @param circleId Circle ID
     * @param userEmail User's email
     * @param frequency Weekly or monthly
     * @param isCreator Whether this is the circle creator
     * @param acceptedAt Custom acceptance timestamp
     * @return New CircleMember instance
     */
    public static CircleMember createMemberWithCustomTime(String userId, String circleId,
                                                          String userEmail, String frequency,
                                                          boolean isCreator, long acceptedAt) {
        CircleMember member = new CircleMember(userId, circleId, userEmail, frequency, isCreator);
        member.setAcceptedAt(acceptedAt);  // This will recalculate period dates
        return member;
    }
}
