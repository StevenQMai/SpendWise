package com.example.sprintproject.model;

@SuppressWarnings("unused") // Getters/setters needed for Firestore serialization
public class CircleInvitation {
    // Constants for status values (SonarQube: avoid magic strings)
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_ACCEPTED = "accepted";
    public static final String STATUS_DECLINED = "declined";
    
    private String invitationId;
    private String circleId;
    private String circleName;
    private String inviterEmail;
    private String inviteeEmail;
    private String inviteeId;
    private String status;
    private long createdAt;
    private long respondedAt;
    private String circleFrequency; // Added to avoid permission issues when accepting
    
    // Empty constructor required for Firestore
    public CircleInvitation() {
        this.status = STATUS_PENDING;
        this.createdAt = System.currentTimeMillis();
        this.respondedAt = 0L;
    }
    
    // Full constructor
    public CircleInvitation(String circleId, String circleName, 
                           String inviterEmail, String inviteeEmail) {
        this();
        this.circleId = circleId;
        this.circleName = circleName;
        this.inviterEmail = inviterEmail;
        this.inviteeEmail = inviteeEmail;
    }
    
    // Constructor with frequency
    public CircleInvitation(String circleId, String circleName, 
                           String inviterEmail, String inviteeEmail, String circleFrequency) {
        this(circleId, circleName, inviterEmail, inviteeEmail);
        this.circleFrequency = circleFrequency;
    }
    
    /**
     * Check if invitation is still pending
     * @return true if status is pending
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(this.status);
    }
    
    /**
     * Mark invitation as accepted
     */
    public void accept() {
        this.status = STATUS_ACCEPTED;
        this.respondedAt = System.currentTimeMillis();
    }
    
    /**
     * Mark invitation as declined
     */
    public void decline() {
        this.status = STATUS_DECLINED;
        this.respondedAt = System.currentTimeMillis();
    }
    
    // Standard getters and setters
    
    public String getInvitationId() {
        return invitationId;
    }
    
    public void setInvitationId(String invitationId) {
        this.invitationId = invitationId;
    }
    
    public String getCircleId() {
        return circleId;
    }
    
    public void setCircleId(String circleId) {
        this.circleId = circleId;
    }
    
    public String getCircleName() {
        return circleName;
    }
    
    public void setCircleName(String circleName) {
        this.circleName = circleName;
    }
    
    public String getInviterEmail() {
        return inviterEmail;
    }
    
    public void setInviterEmail(String inviterEmail) {
        this.inviterEmail = inviterEmail;
    }
    
    public String getInviteeEmail() {
        return inviteeEmail;
    }
    
    public void setInviteeEmail(String inviteeEmail) {
        this.inviteeEmail = inviteeEmail;
    }
    
    public String getInviteeId() {
        return inviteeId;
    }
    
    public void setInviteeId(String inviteeId) {
        this.inviteeId = inviteeId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getRespondedAt() {
        return respondedAt;
    }
    
    public void setRespondedAt(long respondedAt) {
        this.respondedAt = respondedAt;
    }
    
    public String getCircleFrequency() {
        return circleFrequency;
    }
    
    public void setCircleFrequency(String circleFrequency) {
        this.circleFrequency = circleFrequency;
    }
}
