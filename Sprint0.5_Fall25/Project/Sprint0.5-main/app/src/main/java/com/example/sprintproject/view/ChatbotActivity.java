package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;

import com.example.sprintproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ChatbotActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    @SuppressWarnings("squid:S1450") // Required for user input handling
    private EditText inputMessage;
    private Button sendButton;
    private LinearLayout chatMessagesContainer;
    private ScrollView chatScrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // Initializes views
        bottomNavigation = findViewById(R.id.bottomNavigation);
        inputMessage = findViewById(R.id.inputMessage);
        sendButton = findViewById(R.id.sendButton);
        chatMessagesContainer = findViewById(R.id.chatMessagesContainer);
        chatScrollView = findViewById(R.id.chatScrollView);

        // Setups bottom navigation
        setupBottomNavigation();

        // Setups send button
        setupSendButton();
    }
    
    //Creating send button
    private void setupSendButton() {
        sendButton.setOnClickListener(v -> {
            String message = inputMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(message)) {
                // Adds user message to chat
                addUserMessage(message);

                // Clears input field
                inputMessage.setText("");
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //Creates user message
    private void addUserMessage(String message) {
        // Creates user message text view
        TextView messageText = new TextView(this);
        messageText.setText("You: " + message);
        messageText.setTextSize(14);
        messageText.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        messageText.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        messageText.setPadding(12, 8, 12, 8);
        messageText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        messageText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Adds margin to separate messages
        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) messageText.getLayoutParams();
        params.setMargins(0, 0, 0, 8);
        messageText.setLayoutParams(params);

        // Adds to chat container
        chatMessagesContainer.addView(messageText);

        // Scrolling to bottom
        scrollToBottom();
    }
    
    private void scrollToBottom() {
        chatScrollView.post(() -> chatScrollView.fullScroll(View.FOCUS_DOWN));
    }

    //Setting up bottom navigation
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
