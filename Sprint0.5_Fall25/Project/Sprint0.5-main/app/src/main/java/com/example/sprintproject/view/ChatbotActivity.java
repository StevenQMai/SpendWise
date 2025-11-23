package com.example.sprintproject.view;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.sprintproject.R;
import com.example.sprintproject.model.ChatConversation;
import com.example.sprintproject.viewmodel.ChatbotViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Activity for AI-powered chatbot interface
 * Provides personalized budgeting guidance with financial insights
 */
public class ChatbotActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private Button sendButton;
    private Button historyButton;
    private Button referenceButton;
    private RecyclerView chatRecyclerView;
    private ProgressBar loadingIndicator;
    private SwipeRefreshLayout swipeRefreshLayout;
    
    private ChatbotViewModel viewModel;
    private ChatMessageAdapter messageAdapter;
    private String selectedReferenceConversationId = null;
    private static final String PREFS_NAME = "ChatbotPrefs";
    private static final String KEY_CURRENT_CONVERSATION_ID = "current_conversation_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(ChatbotViewModel.class);

        // Initialize views
        bottomNavigation = findViewById(R.id.bottomNavigation);
        EditText inputMessage = findViewById(R.id.inputMessage);
        sendButton = findViewById(R.id.sendButton);
        historyButton = findViewById(R.id.historyButton);
        referenceButton = findViewById(R.id.referenceButton);
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        loadingIndicator = findViewById(R.id.loadingIndicator);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup observers
        setupObservers();
        
        // Setup button listeners
        setupSendButton();
        setupHistoryButton();
        setupReferenceButton();
        setupSwipeRefresh();
        setupBottomNavigation();
        
        // Restore existing conversation or start new one
        restoreOrStartConversation();
    }
    
    /**
     * Restore existing conversation if available, otherwise start a new one
     */
    private void restoreOrStartConversation() {
        // First check if ViewModel already has a current conversation (survived config change)
        ChatConversation existingConversation = viewModel.getCurrentConversation().getValue();
        if (existingConversation != null && existingConversation.getConversationId() != null) {
            // Conversation already loaded in ViewModel, just observe it
            observeCurrentConversation();
            return;
        }
        
        // Check SharedPreferences for saved conversation ID
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedConversationId = prefs.getString(KEY_CURRENT_CONVERSATION_ID, null);
        
        if (savedConversationId != null && !savedConversationId.isEmpty()) {
            // Try to load the saved conversation
            viewModel.loadConversation(savedConversationId);
            observeCurrentConversation();
        } else {
            // No saved conversation, start a new one
            viewModel.startNewConversation();
            observeCurrentConversation();
        }
    }
    
    /**
     * Observe current conversation to save its ID when it changes
     */
    private void observeCurrentConversation() {
        viewModel.getCurrentConversation().observe(this, conversation -> {
            if (conversation != null && conversation.getConversationId() != null) {
                // Save conversation ID to SharedPreferences
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                prefs.edit()
                    .putString(KEY_CURRENT_CONVERSATION_ID, conversation.getConversationId())
                    .apply();
            }
        });
    }
    
    /**
     * Configures the RecyclerView for chat messages
     */
    private void setupRecyclerView() {
        messageAdapter = new ChatMessageAdapter();
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(messageAdapter);
    }
    
    /**
     * Sets up LiveData observers for ViewModel
     */
    private void setupObservers() {
        // Observe messages
        viewModel.getMessages().observe(this, messages -> {
            if (messages != null) {
                messageAdapter.setMessages(messages);
                if (messages.size() > 0) {
                    chatRecyclerView.scrollToPosition(messages.size() - 1);
                }
                // Stop swipe refresh when messages are loaded
                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setRefreshing(false);
                }
            }
        });
        
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            loadingIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            sendButton.setEnabled(!isLoading);
            // Stop swipe refresh when loading completes
            if (!isLoading && swipeRefreshLayout != null) {
                swipeRefreshLayout.setRefreshing(false);
            }
        });
        
        // Observe errors - if conversation load fails, start a new one
        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                // If error is about loading conversation, try starting a new one
                if (error.contains("Failed to load conversation") || error.contains("not found")) {
                    // Clear the invalid conversation ID
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().remove(KEY_CURRENT_CONVERSATION_ID).apply();
                    // Start a new conversation
                    viewModel.startNewConversation();
                } else {
                    Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
    
    /**
     * Configures the send button to send messages
     */
    private void setupSendButton() {
        EditText inputMessage = findViewById(R.id.inputMessage);
        sendButton.setOnClickListener(v -> {
            String message = inputMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(message)) {
                viewModel.sendMessage(message, selectedReferenceConversationId);
                inputMessage.setText("");
                selectedReferenceConversationId = null; // Clear reference after sending
                referenceButton.setText("@"); // Reset button
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Configures the history button to show conversation history
     */
    private void setupHistoryButton() {
        historyButton.setOnClickListener(v -> showConversationHistory());
    }
    
    /**
     * Configures the reference button to show reference conversation dialog
     */
    private void setupReferenceButton() {
        referenceButton.setOnClickListener(v -> showReferenceDialog());
    }
    
    /**
     * Configures swipe-to-refresh functionality
     */
    private void setupSwipeRefresh() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                Toast.makeText(this, "Refreshing conversation...",
                        Toast.LENGTH_SHORT).show();
                
                // Get current conversation ID
                ChatConversation currentConversation =
                        viewModel.getCurrentConversation().getValue();
                if (currentConversation != null
                        && currentConversation.getConversationId() != null) {
                    // Reload existing conversation
                    viewModel.loadConversation(currentConversation.getConversationId());
                } else {
                    // Start new conversation if none exists
                    viewModel.startNewConversation();
                }
                
                // Stop refreshing when messages are loaded (handled in observer)
            });
        }
    }
    
    /**
     * Shows a dialog to select a conversation to reference
     */
    private void showReferenceDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_reference_conversation, null);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        
        RecyclerView referenceRecyclerView =
                dialogView.findViewById(R.id.referenceConversationRecyclerView);
        Button skipButton = dialogView.findViewById(R.id.skipReferenceButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelReferenceButton);
        
        // Setup conversation adapter
        ConversationAdapter conversationAdapter = new ConversationAdapter();
        referenceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        referenceRecyclerView.setAdapter(conversationAdapter);
        
        conversationAdapter.setOnConversationClickListener(conversation -> {
            selectedReferenceConversationId =
                    conversation.getConversationId();
            referenceButton.setText("@+"); // Show that reference is selected
            Toast.makeText(this, "Reference: " + conversation.getTitle(),
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        
        // Load conversation history (excluding current conversation)
        viewModel.getConversationHistory().observe(this, conversations -> {
            // Filter out current conversation
            ChatConversation current = viewModel.getCurrentConversation().getValue();
            if (current != null && conversations != null) {
                conversations.removeIf(conv ->
                        conv.getConversationId().equals(current.getConversationId()));
            }
            conversationAdapter.setConversations(conversations);
        });
        
        viewModel.loadConversationHistory();
        
        // Setup buttons
        skipButton.setOnClickListener(v -> {
            selectedReferenceConversationId = null;
            referenceButton.setText("@");
            dialog.dismiss();
        });
        
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }
    
    /**
     * Shows a dialog with conversation history
     */
    private void showConversationHistory() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_conversation_history, null);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        
        RecyclerView historyRecyclerView =
                dialogView.findViewById(R.id.conversationHistoryRecyclerView);
        Button newConversationButton = dialogView.findViewById(R.id.newConversationButton);
        Button closeDialogButton = dialogView.findViewById(R.id.closeDialogButton);
        
        // Setup conversation adapter
        ConversationAdapter conversationAdapter = new ConversationAdapter();
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(conversationAdapter);
        
        // Set current conversation ID for highlighting
        ChatConversation current =
                viewModel.getCurrentConversation().getValue();
        if (current != null) {
            conversationAdapter.setCurrentConversationId(current.getConversationId());
        }
        
        conversationAdapter.setOnConversationClickListener(conversation -> {
            viewModel.loadConversation(conversation.getConversationId());
            dialog.dismiss();
        });
        
        conversationAdapter.setOnTitleEditClickListener(conversation -> {
            showEditTitleDialog(conversation, conversationAdapter);
        });
        
        // Observe current conversation to update highlight
        viewModel.getCurrentConversation().observe(this, conversation -> {
            if (conversation != null) {
                conversationAdapter.setCurrentConversationId(conversation.getConversationId());
            }
        });
        
        // Load conversation history
        viewModel.getConversationHistory().observe(this, conversations -> {
            conversationAdapter.setConversations(conversations);
        });
        
        viewModel.loadConversationHistory();
        
        // Setup buttons
        newConversationButton.setOnClickListener(v -> {
            // Clear saved conversation ID when starting a new conversation
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().remove(KEY_CURRENT_CONVERSATION_ID).apply();
            viewModel.startNewConversation();
            dialog.dismiss();
        });
        
        closeDialogButton.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }
    
    /**
     * Shows a dialog to edit conversation title
     * @param conversation The conversation to edit
     * @param adapter The conversation adapter
     */
    private void showEditTitleDialog(ChatConversation conversation,
                                      ConversationAdapter adapter) {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_text, null);
        
        TextInputEditText titleInput = dialogView.findViewById(R.id.editText);
        String currentTitle = conversation.getTitle();
        if (currentTitle != null && !currentTitle.isEmpty()
                && !currentTitle.equals("New Conversation")) {
            titleInput.setText(currentTitle);
            // Select all text for easy editing
            titleInput.post(() -> titleInput.selectAll());
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Edit Title")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newTitle = titleInput.getText() != null 
                        ? titleInput.getText().toString().trim() : "";
                    
                    if (newTitle.isEmpty()) {
                        Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Update title via ViewModel
                    viewModel.updateConversationTitle(conversation.getConversationId(), newTitle);
                    
                    // Refresh conversation history to show updated title
                    viewModel.loadConversationHistory();
                    
                    Toast.makeText(this, "Title updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Configures the bottom navigation bar
     */
    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_chat);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ChatbotActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(ChatbotActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(ChatbotActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                // Already on this screen
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(ChatbotActivity.this, SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Set this activity as current for showing budget warnings
        com.example.sprintproject.service.BudgetWarningService.getInstance()
            .setCurrentActivity(this);
        // Set this activity as current for showing savings circle warnings
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .setCurrentActivity(this);
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Clear activity reference when paused
        com.example.sprintproject.service.BudgetWarningService.getInstance()
            .clearCurrentActivity();
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .clearCurrentActivity();
    }
}
