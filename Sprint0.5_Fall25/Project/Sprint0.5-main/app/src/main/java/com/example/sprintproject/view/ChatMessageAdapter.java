package com.example.sprintproject.view;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying chat messages in a RecyclerView
 * Handles both user and assistant messages with different styling
 */
public class ChatMessageAdapter extends RecyclerView.Adapter<ChatMessageAdapter.MessageViewHolder> {
    
    private final List<ChatMessage> messages = new ArrayList<>();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new MessageViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.bind(message);
    }
    
    @Override
    public int getItemCount() {
        return messages.size();
    }
    
    /**
     * Updates the message list and notifies adapter
     * @param newMessages The new list of messages to display
     */
    public void setMessages(List<ChatMessage> newMessages) {
        messages.clear();
        if (newMessages != null) {
            messages.addAll(newMessages);
        }
        notifyDataSetChanged();
    }
    
    /**
     * Adds a single message to the list
     * @param message The message to add
     */
    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }
    
    class MessageViewHolder extends RecyclerView.ViewHolder {
        private final LinearLayout messageContainer;
        private final TextView messageContent;
        private final TextView messageTime;
        
        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageContainer = itemView.findViewById(R.id.messageContainer);
            messageContent = itemView.findViewById(R.id.messageContent);
            messageTime = itemView.findViewById(R.id.messageTime);
        }
        
        void bind(ChatMessage message) {
            messageContent.setText(message.getContent());
            messageTime.setText(timeFormat.format(message.getTimestamp()));
            
            // Style based on message role
            boolean isUser = "user".equals(message.getRole());
            
            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) messageContainer.getLayoutParams();
            params.gravity = isUser ? Gravity.END : Gravity.START;
            messageContainer.setLayoutParams(params);
            
            int backgroundColor = isUser
                    ? R.color.user_message_background
                    : R.color.assistant_message_background;
            // Text color: white for user messages (on purple background), 
            // theme-aware for assistant messages
            if (isUser) {
                messageContent.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), android.R.color.white));
            } else {
                messageContent.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.text_primary));
            }
            
            messageContainer.setBackgroundResource(backgroundColor);
            
            // Show error styling if needed
            if (message.isError()) {
                messageContainer.setBackgroundResource(R.color.error_background);
                messageContent.setTextColor(
                        ContextCompat.getColor(itemView.getContext(), R.color.error_text));
            }
        }
    }
}
