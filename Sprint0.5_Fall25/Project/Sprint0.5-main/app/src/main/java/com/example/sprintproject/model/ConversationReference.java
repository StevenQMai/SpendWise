package com.example.sprintproject.model;

/**
 * Model class for tracking references between conversations
 * Allows linking previous chat context to new conversations
 */
public class ConversationReference {
    private String referenceId;
    private String sourceConversationId;
    private String targetConversationId;
    private long createdAt;

    // Empty constructor required for Firestore
    public ConversationReference() {
    }

    public ConversationReference(String sourceConversationId, String targetConversationId) {
        this.sourceConversationId = sourceConversationId;
        this.targetConversationId = targetConversationId;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getSourceConversationId() {
        return sourceConversationId;
    }

    public void setSourceConversationId(String sourceConversationId) {
        this.sourceConversationId = sourceConversationId;
    }

    public String getTargetConversationId() {
        return targetConversationId;
    }

    public void setTargetConversationId(String targetConversationId) {
        this.targetConversationId = targetConversationId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
