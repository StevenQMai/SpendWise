package com.example.sprintproject.service;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

/**
 * Request model for Groq API (OpenAI-compatible format)
 */
public class OllamaRequest {
    @SerializedName("model")
    private String model;

    @SerializedName("messages")
    private List<Message> messages;

    @SerializedName("temperature")
    private double temperature;

    @SerializedName("max_tokens")
    private int maxTokens;

    /**
     * Constructor
     * @param model The model name
     * @param prompt The prompt text
     */
    public OllamaRequest(String model, String prompt) {
        this.model = model;
        this.messages = new ArrayList<>();
        this.messages.add(new Message("user", prompt));
        this.temperature = 0.7;
        this.maxTokens = 1024;
    }

    /**
     * Constructor
     * @param model The model name
     * @param prompt The prompt text
     * @param temperature The temperature parameter
     */
    public OllamaRequest(String model, String prompt, double temperature) {
        this.model = model;
        this.messages = new ArrayList<>();
        this.messages.add(new Message("user", prompt));
        this.temperature = temperature;
        this.maxTokens = 1024;
    }

    // Getters
    public String getModel() {
        return model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public static class Message {
        @SerializedName("role")
        private String role;

        @SerializedName("content")
        private String content;

        /**
         * Constructor
         * @param role The role
         * @param content The content text
         */
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        /**
         * Get role
         * @return The role
         */
        public String getRole() {
            return role;
        }

        public String getContent() {
            return content;
        }
    }
}
