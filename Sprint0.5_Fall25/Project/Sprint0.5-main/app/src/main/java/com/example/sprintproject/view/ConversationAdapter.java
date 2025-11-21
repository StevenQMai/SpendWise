package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.ChatConversation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying conversation history in a RecyclerView
 * Shows conversation title, summary, date, and message count
 */
public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {
    
    private final List<ChatConversation> conversations = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private OnConversationClickListener listener;
    
    public interface OnConversationClickListener {
        void onConversationClick(ChatConversation conversation);
    }
    
    public void setOnConversationClickListener(OnConversationClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        ChatConversation conversation = conversations.get(position);
        holder.bind(conversation, listener);
    }
    
    @Override
    public int getItemCount() {
        return conversations.size();
    }
    
    /**
     * Updates the conversation list
     */
    public void setConversations(List<ChatConversation> newConversations) {
        conversations.clear();
        if (newConversations != null) {
            conversations.addAll(newConversations);
        }
        notifyDataSetChanged();
    }
    
    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView summaryText;
        private final TextView dateText;
        private final TextView messageCountText;
        
        ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.conversationTitle);
            summaryText = itemView.findViewById(R.id.conversationSummary);
            dateText = itemView.findViewById(R.id.conversationDate);
            messageCountText = itemView.findViewById(R.id.messageCount);
        }
        
        void bind(ChatConversation conversation, OnConversationClickListener listener) {
            titleText.setText(conversation.getTitle());
            
            String summary = conversation.getSummary();
            if (summary != null && !summary.isEmpty()) {
                summaryText.setText(summary);
                summaryText.setVisibility(View.VISIBLE);
            } else {
                summaryText.setVisibility(View.GONE);
            }
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            dateText.setText(dateFormat.format(conversation.getCreatedAt()));
            
            messageCountText.setText(conversation.getMessageCount() + " messages");
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onConversationClick(conversation);
                }
            });
        }
    }
}
