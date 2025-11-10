package com.example.sprintproject.model;

import java.util.Calendar;

/**
 * Represents a member of a savings circle with their individual timeline and contributions.
 * Each member's challenge period starts when they accept the invitation.
 */
@SuppressWarnings("unused") // Getters/setters needed for Firestore serialization
public class CircleMember {
    
    private String memberId;           // User ID
    private String circleId;           // Reference to parent circle
    private String memberEmail;        // Member's email
    private String memberName;         // Display name
    private long acceptedAt;           // Timestamp when invitation accepted
    private long periodStartDate;      // Challenge period start (Day 1)
    private long periodEndDate;        // Challenge period end
    private double contribution;       // Current contribution amount
    private String frequency;          // weekly or monthly (inherited from circle)
    private boolean isCreator;         // True if this member created the circle
    private String status;             // active, completed, withdrawn
    
    // Constants for status values
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_WITHDRAWN = "withdrawn";
    
    /**
     * Empty constructor required for Firestore
     */
    public CircleMember() {
        this.contribution = 0.0;
        this.status = STATUS_ACTIVE;
    }
    
    /**
     * Constructor for new member accepting invitation
     * @param memberId User ID
     * @param circleId Circle ID
     * @param memberEmail Member's email
     * @param frequency Weekly or monthly
     * @param isCreator Whether this member is the creator
     */
    public CircleMember(String memberId, String circleId, String memberEmail, 
                       String frequency, boolean isCreator) {
        this();
        this.memberId = memberId;
        this.circleId = circleId;
        this.memberEmail = memberEmail;
        this.frequency = frequency;
        this.isCreator = isCreator;
        
        // Set acceptance time to now
        this.acceptedAt = System.currentTimeMillis();
        
        // Calculate period dates based on frequency
        calculatePeriodDates(this.acceptedAt, frequency);
    }
    
    /**
     * Calculate period start and end dates based on acceptance time and frequency
     * @param acceptanceTime Time when member accepted invitation
     * @param freq Frequency (weekly/monthly)
     */
    private void calculatePeriodDates(long acceptanceTime, String freq) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(acceptanceTime);
        
        // Period starts at acceptance (Day 1)
        this.periodStartDate = acceptanceTime;
        
        if (SavingsCircle.FREQUENCY_WEEKLY.equalsIgnoreCase(freq)) {
            // Weekly: 7 days from acceptance
            cal.add(Calendar.DAY_OF_YEAR, 7);
        } else if (SavingsCircle.FREQUENCY_MONTHLY.equalsIgnoreCase(freq)) {
            // Monthly: 1 month from acceptance
            cal.add(Calendar.MONTH, 1);
        }
        
        this.periodEndDate = cal.getTimeInMillis();
    }
    
    /**
     * Recalculate period dates (useful when frequency changes)
     */
    public void recalculatePeriodDates() {
        if (acceptedAt > 0 && frequency != null) {
            calculatePeriodDates(acceptedAt, frequency);
        }
    }
    
    /**
     * Check if member is currently in their active challenge period
     * @param currentTime Current timestamp to check against
     * @return true if within period
     */
    public boolean isInActivePeriod(long currentTime) {
        return currentTime >= periodStartDate && currentTime <= periodEndDate;
    }
    
    /**
     * Check if member's period has ended
     * @param currentTime Current timestamp to check against
     * @return true if period has ended
     */
    public boolean hasPeriodEnded(long currentTime) {
        return currentTime > periodEndDate;
    }
    
    /**
     * Get days remaining in challenge period
     * @param currentTime Current timestamp
     * @return days remaining, 0 if ended
     */
    public int getDaysRemaining(long currentTime) {
        if (hasPeriodEnded(currentTime)) {
            return 0;
        }
        long diffMs = periodEndDate - currentTime;
        return (int) Math.ceil(diffMs / (1000.0 * 60 * 60 * 24));
    }
    
    /**
     * Get days elapsed since period start
     * @param currentTime Current timestamp
     * @return days elapsed
     */
    public int getDaysElapsed(long currentTime) {
        if (currentTime < periodStartDate) {
            return 0;
        }
        long diffMs = currentTime - periodStartDate;
        return (int) (diffMs / (1000 * 60 * 60 * 24));
    }
    
    /**
     * Add contribution to member's total
     * @param amount Amount to add
     */
    public void addContribution(double amount) {
        if (amount > 0) {
            this.contribution += amount;
        }
    }
    
    /**
     * Check if member is active
     * @return true if status is active
     */
    public boolean isActive() {
        return STATUS_ACTIVE.equals(this.status);
    }
    
    /**
     * Check if member has completed their goal within the period
     * @param goalAmount The goal amount to check against
     * @param currentTime Current timestamp
     * @return true if member reached goal while period was active
     */
    public boolean hasCompletedGoal(double goalAmount, long currentTime) {
        return contribution >= goalAmount && 
               !hasPeriodEnded(currentTime) && 
               isActive();
    }
    
    /**
     * Get completion percentage relative to goal
     * @param goalAmount The goal amount
     * @return percentage (0-100)
     */
    public double getCompletionPercentage(double goalAmount) {
        if (goalAmount <= 0) {
            return 0;
        }
        return Math.min(100.0, (contribution / goalAmount) * 100.0);
    }
    
    /**
     * Mark member as completed
     * Updates status to completed
     */
    public void markAsCompleted() {
        this.status = STATUS_COMPLETED;
    }
    
    /**
     * Check if member is completed
     * @return true if status is completed
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(this.status);
    }
    
    // Getters and Setters
    
    public String getMemberId() {
        return memberId;
    }
    
    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }
    
    public String getCircleId() {
        return circleId;
    }
    
    public void setCircleId(String circleId) {
        this.circleId = circleId;
    }
    
    public String getMemberEmail() {
        return memberEmail;
    }
    
    public void setMemberEmail(String memberEmail) {
        this.memberEmail = memberEmail;
    }
    
    public String getMemberName() {
        return memberName;
    }
    
    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
    
    public long getAcceptedAt() {
        return acceptedAt;
    }
    
    public void setAcceptedAt(long acceptedAt) {
        this.acceptedAt = acceptedAt;
        // Recalculate period dates when acceptance time changes
        if (this.frequency != null) {
            calculatePeriodDates(acceptedAt, this.frequency);
        }
    }
    
    public long getPeriodStartDate() {
        return periodStartDate;
    }
    
    public void setPeriodStartDate(long periodStartDate) {
        this.periodStartDate = periodStartDate;
    }
    
    public long getPeriodEndDate() {
        return periodEndDate;
    }
    
    public void setPeriodEndDate(long periodEndDate) {
        this.periodEndDate = periodEndDate;
    }
    
    public double getContribution() {
        return contribution;
    }
    
    public void setContribution(double contribution) {
        this.contribution = contribution;
    }
    
    public String getFrequency() {
        return frequency;
    }
    
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }
    
    public boolean isCreator() {
        return isCreator;
    }
    
    public void setCreator(boolean creator) {
        isCreator = creator;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}
