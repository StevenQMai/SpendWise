package com.example.sprintproject.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused") // Getters/setters needed for Firestore serialization
public class SavingsCircle {
    // Constants for status values (SonarQube: avoid magic strings)
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_CANCELLED = "cancelled";
    
    // Constants for frequency values
    public static final String FREQUENCY_WEEKLY = "weekly";
    public static final String FREQUENCY_MONTHLY = "monthly";
    
    private String circleId;
    private String groupName;
    private String creatorId;
    private String creatorEmail;
    private String challengeTitle;
    private double goalAmount;
    private String frequency;
    private String notes;
    private long createdAt;
    private String status;
    private List<String> memberIds;
    private Map<String, Double> memberContributions;
    
    // Empty constructor required for Firestore
    public SavingsCircle() {
        this.memberIds = new ArrayList<>();
        this.memberContributions = new HashMap<>();
        this.status = STATUS_ACTIVE;
        this.createdAt = System.currentTimeMillis();
    }
    
    // Constructor with validation
    public SavingsCircle(String groupName, String creatorId, String creatorEmail,
                         String challengeTitle, double goalAmount, String frequency,
                         String notes) {
        this();
        this.groupName = groupName;
        this.creatorId = creatorId;
        this.creatorEmail = creatorEmail;
        this.challengeTitle = challengeTitle;
        this.goalAmount = goalAmount;
        this.frequency = frequency;
        this.notes = notes;
        
        // Add creator as first member
        if (creatorId != null) {
            this.memberIds.add(creatorId);
            this.memberContributions.put(creatorId, 0.0);
        }
    }
    
    /**
     * Check if user is the creator of this circle
     * @param userId user ID to check
     * @return true if user is creator
     */
    public boolean isCreator(String userId) {
        return userId != null && userId.equals(this.creatorId);
    }
    
    /**
     * Check if circle is active
     * @return true if status is active
     */
    public boolean isActive() {
        return STATUS_ACTIVE.equals(this.status);
    }
    
    /**
     * Calculate total contributions across all members
     * @return total amount contributed
     */
    public double calculateTotalContributions() {
        double total = 0.0;
        for (Double contribution : memberContributions.values()) {
            if (contribution != null) {
                total += contribution;
            }
        }
        return total;
    }
    
    /**
     * Calculate progress percentage toward goal
     * @return progress percentage (0-100)
     */
    public double calculateProgress() {
        if (goalAmount <= 0) {
            return 0.0;
        }
        double progress = (calculateTotalContributions() / goalAmount) * 100.0;
        return Math.min(100.0, Math.max(0.0, progress));
    }
    
    // Standard getters and setters with defensive copying for collections
    
    public String getCircleId() {
        return circleId;
    }
    
    public void setCircleId(String circleId) {
        this.circleId = circleId;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    public String getCreatorId() {
        return creatorId;
    }
    
    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }
    
    public String getCreatorEmail() {
        return creatorEmail;
    }
    
    public void setCreatorEmail(String creatorEmail) {
        this.creatorEmail = creatorEmail;
    }
    
    public String getChallengeTitle() {
        return challengeTitle;
    }
    
    public void setChallengeTitle(String challengeTitle) {
        this.challengeTitle = challengeTitle;
    }
    
    public double getGoalAmount() {
        return goalAmount;
    }
    
    public void setGoalAmount(double goalAmount) {
        this.goalAmount = goalAmount;
    }
    
    public String getFrequency() {
        return frequency;
    }
    
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<String> getMemberIds() {
        return new ArrayList<>(memberIds); // Defensive copy (SonarQube S2384)
    }
    
    public void setMemberIds(List<String> memberIds) {
        this.memberIds = new ArrayList<>(memberIds); // Defensive copy
    }
    
    public Map<String, Double> getMemberContributions() {
        return new HashMap<>(memberContributions); // Defensive copy
    }
    
    public void setMemberContributions(Map<String, Double> memberContributions) {
        this.memberContributions = new HashMap<>(memberContributions); // Defensive copy
    }
}
