package com.example.sprintproject.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.ChatConversation;
import com.example.sprintproject.model.ChatMessage;
import com.example.sprintproject.repository.ChatRepository;
import com.example.sprintproject.service.CommandParser;
import com.example.sprintproject.service.FinancialInsightsService;
import com.example.sprintproject.service.OllamaApiService;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

/**
 * Enhanced ViewModel for AI-powered Chatbot
 * Handles conversations, AI integration, and custom financial commands
 * Maintains MVVM separation with all business logic in ViewModel
 */
public class ChatbotViewModel extends ViewModel {
    private static final String TAG = "ChatbotViewModel";
    private static final int SUMMARY_THRESHOLD = 10; // Generate summary after 10 messages
    private static final String ROLE_ASSISTANT = "assistant";
    private static final String ROLE_USER = "user";

    // Repositories and Services
    private final ChatRepository chatRepository;
    private final OllamaApiService aiService;
    private final FinancialInsightsService insightsService;
    private final FirebaseAuth auth;

    // LiveData
    private final MutableLiveData<List<ChatMessage>> messages =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<ChatConversation> currentConversation =
            new MutableLiveData<>();
    private final MutableLiveData<List<ChatConversation>> conversationHistory =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading =
            new MutableLiveData<>(false);
    private final MutableLiveData<String> loadingMessage =
            new MutableLiveData<>("Processing...");

    public ChatbotViewModel() {
        chatRepository = ChatRepository.getInstance();
        aiService = OllamaApiService.getInstance();
        insightsService = FinancialInsightsService.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    /**
     * Get messages LiveData
     * @return LiveData of message list
     */
    public LiveData<List<ChatMessage>> getMessages() {
        return messages;
    }

    /**
     * Get current conversation
     * @return LiveData of current conversation
     */
    public LiveData<ChatConversation> getCurrentConversation() {
        return currentConversation;
    }

    /**
     * Get conversation history
     * @return LiveData of conversation history
     */
    public LiveData<List<ChatConversation>> getConversationHistory() {
        return conversationHistory;
    }

    /**
     * Get error state
     * @return LiveData of error messages
     */
    public LiveData<String> getErrorState() {
        return errorState;
    }

    /**
     * Get loading state
     * @return LiveData of loading boolean
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Get loading message
     * @return LiveData of loading message text
     */
    public LiveData<String> getLoadingMessage() {
        return loadingMessage;
    }

    /**
     * Start a new conversation with welcome message
     */
    public void startNewConversation() {
        if (auth.getCurrentUser() == null) {
            errorState.setValue("User not authenticated");
            return;
        }

        ChatConversation newConversation = new ChatConversation(auth.getCurrentUser().getUid());
        
        chatRepository.saveConversation(newConversation, new ChatRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                currentConversation.setValue(newConversation);
                
                // Add welcome message as placeholder
                ChatMessage welcomeMessage = new ChatMessage(
                    newConversation.getConversationId(),
                    ROLE_ASSISTANT,
                    "Hi! I'm SpendWise, your personal finance assistant.\n\n"
                    + "I can help you with:\n"
                    + "- Weekly spending summaries\n"
                    + "- Cost-cutting suggestions\n"
                    + "- Budget status updates\n"
                    + "- Monthly comparisons\n"
                    + "- General budgeting advice\n\n"
                    + "How can I help you today?",
                    false
                );
                
                // Save welcome message to Firestore so it persists across page switches
                chatRepository.saveMessage(welcomeMessage, new ChatRepository.OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        Log.d(TAG, "Welcome message saved to Firestore");
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Failed to save welcome message: " + error);
                        // Still show the message in UI even if save fails
                    }
                });
                
                List<ChatMessage> initialMessages = new ArrayList<>();
                initialMessages.add(welcomeMessage);
                messages.setValue(initialMessages);
                
                Log.d(TAG, "New conversation started: "
                        + newConversation.getConversationId());
            }

            @Override
            public void onError(String error) {
                errorState.setValue("Failed to start conversation: " + error);
            }
        });
    }

    /**
     * Load an existing conversation
     * @param conversationId The conversation ID to load
     */
    public void loadConversation(String conversationId) {
        isLoading.setValue(true);
        loadingMessage.setValue("Loading conversation...");

        chatRepository.getConversationById(conversationId,
                new ChatRepository.SingleConversationCallback() {
                    @Override
                    public void onSuccess(ChatConversation conversation) {
                        currentConversation.setValue(conversation);
                        
                        // Load messages for this conversation
                        chatRepository.getMessagesForConversation(conversationId,
                                new ChatRepository.MessageCallback() {
                                    @Override
                                    public void onSuccess(List<ChatMessage> loadedMessages) {
                                        messages.setValue(loadedMessages);
                                        isLoading.setValue(false);
                                        Log.d(TAG, "Loaded "
                                                + loadedMessages.size() + " messages");
                                    }

                                    @Override
                                    public void onError(String error) {
                                        errorState.setValue("Failed to load messages: "
                                                + error);
                                        isLoading.setValue(false);
                                    }
                                });
                    }

                    @Override
                    public void onError(String error) {
                        errorState.setValue("Failed to load conversation: " + error);
                        isLoading.setValue(false);
                    }
                });
    }

    /**
     * Send a message and get AI response (without reference)
     * @param userInput The user's message
     */
    public void sendMessage(String userInput) {
        sendMessage(userInput, null);
    }
    
    /**
     * Send a message and get AI response
     * Handles custom commands or sends to AI
     * @param userInput The user's message
     * @param referenceConversationId Optional ID of conversation to reference
     */
    public void sendMessage(String userInput, String referenceConversationId) {
        if (currentConversation.getValue() == null) {
            startNewConversation();
            // Schedule message to be sent after conversation is created
            currentConversation.observeForever(new androidx.lifecycle.Observer<ChatConversation>() {
                @Override
                public void onChanged(ChatConversation conversation) {
                    if (conversation != null && conversation.getConversationId() != null) {
                        currentConversation.removeObserver(this);
                        sendMessage(userInput, referenceConversationId);
                    }
                }
            });
            return;
        }

        if (userInput == null || userInput.trim().isEmpty()) {
            errorState.setValue("Message cannot be empty");
            return;
        }

        isLoading.setValue(true);

        // Create user message
        ChatMessage userMessage = new ChatMessage(
                currentConversation.getValue().getConversationId(),
                ROLE_USER,
                userInput.trim()
        );

        // Add to UI immediately (optimistic update)
        List<ChatMessage> currentMessages = new ArrayList<>(messages.getValue());
        currentMessages.add(userMessage);
        messages.setValue(currentMessages);

        // Save user message to Firestore
        chatRepository.saveMessage(userMessage, null);

        // Detect command type
        CommandParser.CommandType commandType = CommandParser.detectCommand(userInput);
        loadingMessage.setValue(CommandParser.getCommandDescription(commandType));

        // Handle custom commands or general query
        if (commandType != CommandParser.CommandType.GENERAL_QUERY) {
            processCustomCommand(commandType, userInput, referenceConversationId);
        } else {
            processGeneralQuery(userInput, referenceConversationId);
        }

        // Update conversation metadata
        updateConversationMetadata();
    }

    /**
     * Process custom financial commands
     * @param commandType The type of command
     * @param userInput The user's input text
     * @param referenceConversationId Optional reference conversation ID
     */
    private void processCustomCommand(CommandParser.CommandType commandType, String userInput, 
                                      String referenceConversationId) {
        switch (commandType) {
        case WEEKLY_SUMMARY:
            insightsService.summarizeWeeklySpending(
                    new FinancialInsightsService.InsightCallback() {
                        @Override
                        public void onSuccess(String insight) {
                            sendToAIWithContext(insight, userInput,
                                    referenceConversationId);
                        }

                        @Override
                        public void onError(String error) {
                            handleError(error);
                        }
                    });
            break;

        case COST_CUTTING:
            insightsService.suggestCostCutting(
                    new FinancialInsightsService.InsightCallback() {
                        @Override
                        public void onSuccess(String insight) {
                            sendToAIWithContext(insight, userInput,
                                    referenceConversationId);
                        }

                        @Override
                        public void onError(String error) {
                            handleError(error);
                        }
                    });
            break;

        case MONTHLY_COMPARISON:
            insightsService.compareToLastMonth(
                    new FinancialInsightsService.InsightCallback() {
                        @Override
                        public void onSuccess(String insight) {
                            sendToAIWithContext(insight, userInput,
                                    referenceConversationId);
                        }

                        @Override
                        public void onError(String error) {
                            handleError(error);
                        }
                    });
            break;

        case BUDGET_STATUS:
            insightsService.getBudgetStatus(
                    new FinancialInsightsService.InsightCallback() {
                        @Override
                        public void onSuccess(String insight) {
                            sendToAIWithContext(insight, userInput,
                                    referenceConversationId);
                        }

                        @Override
                        public void onError(String error) {
                            handleError(error);
                        }
                    });
            break;

        default:
            processGeneralQuery(userInput, referenceConversationId);
            break;
        }
    }

    /**
     * Send query with financial context to AI
     * @param financialData The financial data context
     * @param userQuery The user's query
     * @param referenceConversationId Optional reference conversation ID
     */
    private void sendToAIWithContext(String financialData, String userQuery, 
                                    String referenceConversationId) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a helpful financial advisor. "
                + "Based on the following financial data:\n\n");
        prompt.append(financialData);
        prompt.append("\n\nUser question: ").append(userQuery);
        prompt.append("\n\nProvide clear, actionable advice in a friendly tone. "
                + "Keep it concise.");

        // Add reference conversation context if provided
        if (referenceConversationId != null && !referenceConversationId.isEmpty()) {
            chatRepository.getConversationById(referenceConversationId, 
                    new ChatRepository.SingleConversationCallback() {
                        @Override
                        public void onSuccess(ChatConversation refConversation) {
                            if (refConversation.getSummary() != null
                                    && !refConversation.getSummary().isEmpty()) {
                                prompt.append("\n\nPrevious conversation context: ")
                                      .append(refConversation.getSummary());
                            }
                            sendToAI(prompt.toString());
                        }

                        @Override
                        public void onError(String error) {
                            // Continue without reference context
                            sendToAI(prompt.toString());
                        }
                    });
        } else {
            sendToAI(prompt.toString());
        }
    }

    /**
     * Process general query (no specific financial data needed)
     * @param userInput The user's input
     * @param referenceConversationId Optional reference conversation ID
     */
    private void processGeneralQuery(String userInput, String referenceConversationId) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a helpful financial advisor for a budgeting app "
                + "called SpendWise. ");
        prompt.append("Answer the following question helpfully and concisely:\n\n");
        prompt.append(userInput);

        // Add reference conversation context if provided
        if (referenceConversationId != null && !referenceConversationId.isEmpty()) {
            chatRepository.getConversationById(referenceConversationId, 
                    new ChatRepository.SingleConversationCallback() {
                        @Override
                        public void onSuccess(ChatConversation refConversation) {
                            if (refConversation.getSummary() != null
                                    && !refConversation.getSummary().isEmpty()) {
                                prompt.append("\n\nPrevious conversation context: ")
                                      .append(refConversation.getSummary());
                            }
                            sendToAI(prompt.toString());
                        }

                        @Override
                        public void onError(String error) {
                            // Continue without reference context
                            sendToAI(prompt.toString());
                        }
                    });
        } else {
            sendToAI(prompt.toString());
        }
    }

    /**
     * Send prompt to Ollama AI
     * @param prompt The prompt to send
     */
    private void sendToAI(String prompt) {
        // Store the last user message for title generation
        String lastUserMessage = null;
        List<ChatMessage> currentMessagesList = messages.getValue();
        if (currentMessagesList != null && !currentMessagesList.isEmpty()) {
            // Find the last user message
            for (int i = currentMessagesList.size() - 1; i >= 0; i--) {
                ChatMessage msg = currentMessagesList.get(i);
                if ("user".equals(msg.getRole())) {
                    lastUserMessage = msg.getContent();
                    break;
                }
            }
        }
        final String userMessageForTitle = lastUserMessage;
        
        aiService.sendPrompt(prompt, new OllamaApiService.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                // Create assistant message
                ChatMessage assistantMessage = new ChatMessage(
                        currentConversation.getValue().getConversationId(),
                        ROLE_ASSISTANT,
                        response.trim()
                );

                // Add to UI
                List<ChatMessage> currentMessages = new ArrayList<>(messages.getValue());
                currentMessages.add(assistantMessage);
                messages.setValue(currentMessages);

                // Save to Firestore
                chatRepository.saveMessage(assistantMessage, null);

                isLoading.setValue(false);

                // Generate title after first AI response (when clear intent is established)
                ChatConversation conversation = currentConversation.getValue();
                if (conversation != null 
                    && (conversation.getTitle() == null 
                     || conversation.getTitle().equals("New Conversation")
                     || conversation.getMessageCount() == 1)
                    && userMessageForTitle != null) {
                    generateConversationTitleFromContext(userMessageForTitle, response.trim());
                }

                // Check if we should generate summary
                if (currentMessages.size() >= SUMMARY_THRESHOLD 
                    && currentMessages.size() % SUMMARY_THRESHOLD == 0) {
                    generateSummary();
                }
            }

            @Override
            public void onError(String error) {
                handleError(error);
            }
        });
    }

    /**
     * Handle errors gracefully
     * @param error The error message
     */
    private void handleError(String error) {
        Log.e(TAG, "Error: " + error);
        
        String userMessage = "I'm having trouble processing your request. ";
        if (error.contains("connect") || error.contains("network")) {
            userMessage += "Please check your internet connection and make sure "
                    + "the AI service is running.";
        } else {
            userMessage += "Please try again.";
        }

        ChatMessage errorMessage = new ChatMessage(
                currentConversation.getValue().getConversationId(),
                ROLE_ASSISTANT,
                userMessage,
                true
        );

        List<ChatMessage> currentMessages = new ArrayList<>(messages.getValue());
        currentMessages.add(errorMessage);
        messages.setValue(currentMessages);

        errorState.setValue(error);
        isLoading.setValue(false);
    }

    /**
     * Generate conversation title based on first message
     * @param firstMessage The first user message
     */
    private void generateConversationTitle(String firstMessage) {
        aiService.generateTitle(firstMessage, new OllamaApiService.TitleCallback() {
            @Override
            public void onSuccess(String title) {
                ChatConversation conversation = currentConversation.getValue();
                if (conversation != null) {
                    conversation.setTitle(title);
                    chatRepository.saveConversation(conversation, null);
                    currentConversation.setValue(conversation);
                    Log.d(TAG, "Generated title: " + title);
                }
            }

            @Override
            public void onError(String error) {
                Log.w(TAG, "Failed to generate title: " + error);
                // Not critical, continue with default title
            }
        });
    }
    
    /**
     * Generate conversation title from user message and AI response context
     * Creates more descriptive 3-6 word titles capturing conversation essence
     * @param userMessage The user's message
     * @param aiResponse The AI's response
     */
    private void generateConversationTitleFromContext(String userMessage, String aiResponse) {
        aiService.generateTitleFromContext(userMessage, aiResponse,
                new OllamaApiService.TitleCallback() {
                    @Override
                    public void onSuccess(String title) {
                        ChatConversation conversation = currentConversation.getValue();
                        if (conversation != null) {
                            conversation.setTitle(title);
                            chatRepository.saveConversation(conversation, null);
                            currentConversation.setValue(conversation);
                            Log.d(TAG, "Generated contextual title: " + title);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Log.w(TAG, "Failed to generate contextual title: " + error);
                        // Fallback to simple title generation
                        if (userMessage != null) {
                            generateConversationTitle(userMessage);
                        }
                    }
                });
    }
    
    /**
     * Update conversation title manually
     * @param conversationId The conversation ID
     * @param newTitle The new title
     */
    public void updateConversationTitle(String conversationId, String newTitle) {
        ChatConversation conversation = currentConversation.getValue();
        if (conversation != null
                && conversation.getConversationId().equals(conversationId)) {
            conversation.setTitle(newTitle);
            chatRepository.saveConversation(conversation, null);
            currentConversation.setValue(conversation);
            Log.d(TAG, "Updated title: " + newTitle);
        } else {
            // Load conversation first if not current
            chatRepository.getConversationById(conversationId,
                    new ChatRepository.SingleConversationCallback() {
                        @Override
                        public void onSuccess(ChatConversation conv) {
                            conv.setTitle(newTitle);
                            chatRepository.saveConversation(conv, null);
                            Log.d(TAG, "Updated title for conversation: " + newTitle);
                        }

                        @Override
                        public void onError(String error) {
                            Log.e(TAG, "Failed to update title: " + error);
                        }
                    });
        }
    }

    /**
     * Generate summary of conversation
     */
    private void generateSummary() {
        List<ChatMessage> messageList = messages.getValue();
        if (messageList == null || messageList.isEmpty()) {
            return;
        }

        StringBuilder conversationText = new StringBuilder();
        for (ChatMessage msg : messageList) {
            conversationText.append(msg.getRole()).append(": ")
                    .append(msg.getContent()).append("\n");
        }

        aiService.createSummary(conversationText.toString(),
                new OllamaApiService.SummaryCallback() {
                    @Override
                    public void onSuccess(String summary) {
                        chatRepository.updateConversationSummary(
                                currentConversation.getValue().getConversationId(),
                                summary,
                                null
                        );
                        ChatConversation conversation = currentConversation.getValue();
                        if (conversation != null) {
                            conversation.setSummary(summary);
                            currentConversation.setValue(conversation);
                        }
                        Log.d(TAG, "Generated summary");
                    }

                    @Override
                    public void onError(String error) {
                        Log.w(TAG, "Failed to generate summary: " + error);
                        // Not critical
                    }
                });
    }

    /**
     * Update conversation metadata
     */
    private void updateConversationMetadata() {
        ChatConversation conversation = currentConversation.getValue();
        if (conversation != null) {
            conversation.incrementMessageCount();
            chatRepository.saveConversation(conversation, null);
        }
    }

    /**
     * Load conversation history
     */
    public void loadConversationHistory() {
        chatRepository.getConversationHistory(new ChatRepository.ConversationCallback() {
            @Override
            public void onSuccess(List<ChatConversation> conversations) {
                conversationHistory.setValue(conversations);
                Log.d(TAG, "Loaded " + conversations.size() + " conversations");
            }

            @Override
            public void onError(String error) {
                errorState.setValue("Failed to load history: " + error);
            }
        });
    }

    /**
     * Delete a conversation
     * @param conversationId The conversation ID to delete
     */
    public void deleteConversation(String conversationId) {
        chatRepository.deleteConversation(conversationId,
                new ChatRepository.OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        loadConversationHistory(); // Refresh list
                        Log.d(TAG, "Conversation deleted");
                    }

                    @Override
                    public void onError(String error) {
                        errorState.setValue("Failed to delete conversation: "
                                + error);
                    }
                });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d(TAG, "ViewModel cleared");
    }
}
