package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodel.ChatbotViewModel;

import java.util.List;

public class ChatbotActivity extends AppCompatActivity {

    private LinearLayout chatContainer;
    private EditText inputMessage;
    private ScrollView chatScrollView;
    private ChatbotViewModel chatbotViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // Link UI elements from XML
        chatContainer = findViewById(R.id.chatContainer);
        inputMessage = findViewById(R.id.inputMessage);
        chatScrollView = findViewById(R.id.chatScrollView);
        Button sendButton = findViewById(R.id.sendButton);

        // Connect to ViewModel
        chatbotViewModel = new ViewModelProvider(this).get(ChatbotViewModel.class);

        // Observe LiveData updates (new messages)
        chatbotViewModel.getMessages().observe(this, this::updateChat);

        // Send button listener
        sendButton.setOnClickListener(v -> {
            String message = inputMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                chatbotViewModel.processMessage(message);
                inputMessage.setText("");
            }
        });
    }

    private void updateChat(List<String> messages) {
        chatContainer.removeAllViews();
        for (String msg : messages) {
            TextView messageView = new TextView(this);
            messageView.setText(msg);
            messageView.setTextSize(16);
            messageView.setPadding(8, 8, 8, 8);
            chatContainer.addView(messageView);
        }
        chatScrollView.post(() -> chatScrollView.fullScroll(View.FOCUS_DOWN));
    }
}
