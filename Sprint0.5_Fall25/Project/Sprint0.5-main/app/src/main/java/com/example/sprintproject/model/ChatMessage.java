package com.example.sprintproject.model;

/**
 * Model class representing an individual chat message
 * Stores message content, role (user/assistant), and metadata
 */
public class ChatMessage {
    private String messageId;
    private String conversationId;
    private String content;
    private String role; // "user" or "assistant"
    private long timestamp;
    private boolean isError;

    // Empty constructor required for Firestore
    public ChatMessage() {
    }

    public ChatMessage(String conversationId, String role, String content) {
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
        this.isError = false;
    }

    public ChatMessage(String conversationId, String role, String content, boolean isError) {
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
        this.isError = isError;
    }

    // Getters and Setters
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isError() {
        return isError;
    }

    public void setError(boolean error) {
        isError = error;
    }
}
