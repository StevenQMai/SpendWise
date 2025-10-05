package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class ChatbotViewModel extends ViewModel {

    private final MutableLiveData<List<String>> messages = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<String>> getMessages() {
        return messages;
    }

    public void processMessage(String userInput) {
        List<String> currentMessages = new ArrayList<>(messages.getValue());

        // Add user's message
        currentMessages.add("You: " + userInput);

        // Generate bot response (mocked for Sprint 1)
        String reply = getBotReply(userInput);
        currentMessages.add("Bot: " + reply);

        // Update LiveData so the UI refreshes
        messages.setValue(currentMessages);
    }

    private String getBotReply(String userInput) {
        userInput = userInput.toLowerCase();

        if (userInput.contains("budget")) {
            return "Your remaining budget this month is $340.";
        } else if (userInput.contains("expense")) {
            return "You spent $58 on food last week.";
        } else if (userInput.contains("hello")) {
            return "Hi! I'm your SpendWise assistant. How can I help?";
        } else if (userInput.contains("help")) {
            return "You can ask about your budget, expenses, or spending summary!";
        } else {
            return "Sorry, I didn’t understand that. Try asking about your budget or expenses.";
        }
    }
}
