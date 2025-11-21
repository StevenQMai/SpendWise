package com.example.sprintproject.view;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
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
import com.example.sprintproject.viewmodel.ChatbotViewModelNew;
import com.google.android.material.bottomnavigation.BottomNavigationView;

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
    
    private ChatbotViewModelNew viewModel;
    private String selectedReferenceConversationId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(ChatbotViewModelNew.class);

        // Initialize views
        bottomNavigation = findViewById(R.id.bottomNavigation);
        EditText inputMessage = findViewById(R.id.inputMessage);
        sendButton = findViewById(R.id.sendButton);
        historyButton = findViewById(R.id.historyButton);
        referenceButton = findViewById(R.id.referenceButton);
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        loadingIndicator = findViewById(R.id.loadingIndicator);

        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup observers
        setupObservers();
        
        // Setup button listeners
        setupSendButton();
        setupHistoryButton();
        setupReferenceButton();
        setupBottomNavigation();
        
        // Start new conversation
        viewModel.startNewConversation();
    }
    
    /**
     * Configures the RecyclerView for chat messages
     */
    private void setupRecyclerView() {
        ChatMessageAdapter messageAdapter = new ChatMessageAdapter();
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(messageAdapter);
    }
    
    /**
     * Sets up LiveData observers for ViewModel
     */
    private void setupObservers() {
        // Observe messages
        viewModel.getMessages().observe(this, messages -> {
            RecyclerView.Adapter<?> adapter = chatRecyclerView.getAdapter();
            if (adapter instanceof ChatMessageAdapter) {
                ((ChatMessageAdapter) adapter).setMessages(messages);
                chatRecyclerView.scrollToPosition(messages.size() - 1);
            }
        });
        
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            loadingIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            sendButton.setEnabled(!isLoading);
        });
        
        // Observe errors
        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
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
     * Shows a dialog to select a conversation to reference
     */
    private void showReferenceDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_reference_conversation, null);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        
        RecyclerView referenceRecyclerView = dialogView.findViewById(R.id.referenceConversationRecyclerView);
        Button skipButton = dialogView.findViewById(R.id.skipReferenceButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelReferenceButton);
        
        // Setup conversation adapter
        ConversationAdapter conversationAdapter = new ConversationAdapter();
        referenceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        referenceRecyclerView.setAdapter(conversationAdapter);
        
        conversationAdapter.setOnConversationClickListener(conversation -> {
            selectedReferenceConversationId = conversation.getConversationId();
            referenceButton.setText("@+"); // Show that reference is selected
            Toast.makeText(this, "Reference: " + conversation.getTitle(), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        
        // Load conversation history (excluding current conversation)
        viewModel.getConversationHistory().observe(this, conversations -> {
            // Filter out current conversation
            ChatConversation current = viewModel.getCurrentConversation().getValue();
            if (current != null && conversations != null)
                conversations.removeIf(conv -> 
                    conv.getConversationId().equals(current.getConversationId()));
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
        
        RecyclerView historyRecyclerView = dialogView.findViewById(R.id.conversationHistoryRecyclerView);
        Button newConversationButton = dialogView.findViewById(R.id.newConversationButton);
        Button closeDialogButton = dialogView.findViewById(R.id.closeDialogButton);
        
        // Setup conversation adapter
        ConversationAdapter conversationAdapter = new ConversationAdapter();
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(conversationAdapter);
        
        conversationAdapter.setOnConversationClickListener(conversation -> {
            viewModel.loadConversation(conversation.getConversationId());
            dialog.dismiss();
        });
        
        // Load conversation history
        viewModel.getConversationHistory().observe(this, conversations -> {
            conversationAdapter.setConversations(conversations);
        });
        
        viewModel.loadConversationHistory();
        
        // Setup buttons
        newConversationButton.setOnClickListener(v -> {
            viewModel.startNewConversation();
            dialog.dismiss();
        });
        
        closeDialogButton.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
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
}
