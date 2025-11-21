package com.example.sprintproject.model;

/**
 * Model class representing a chat conversation session
 * Stores metadata about each chat including title, summary, and timestamps
 */
public class ChatConversation {
    private String conversationId;
    private String userId;
    private String title;
    private long createdAt;
    private long lastUpdatedAt;
    private int messageCount;
    private String summary; // Condensed conversation context for AI reference

    // Empty constructor required for Firestore
    public ChatConversation() {
    }

    public ChatConversation(String userId) {
        this.userId = userId;
        this.createdAt = System.currentTimeMillis();
        this.lastUpdatedAt = this.createdAt;
        this.messageCount = 0;
        this.title = "New Conversation";
        this.summary = "";
    }

    // Getters and Setters
    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(long lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(int messageCount) {
        this.messageCount = messageCount;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void incrementMessageCount() {
        this.messageCount++;
        this.lastUpdatedAt = System.currentTimeMillis();
    }
}
