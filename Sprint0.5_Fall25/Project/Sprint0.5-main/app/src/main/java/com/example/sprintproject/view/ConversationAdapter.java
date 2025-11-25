package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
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
 * Supports title editing and active conversation highlighting
 */
public class ConversationAdapter
        extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {
    
    private final List<ChatConversation> conversations = new ArrayList<>();
    private OnConversationClickListener listener;
    private OnTitleEditClickListener editListener;
    private String currentConversationId; // For highlighting active conversation
    
    /**
     * Set conversation click listener
     * @param listener The listener
     */
    public void setOnConversationClickListener(OnConversationClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * Set title edit click listener
     * @param listener The listener
     */
    public void setOnTitleEditClickListener(OnTitleEditClickListener listener) {
        this.editListener = listener;
    }
    
    /**
     * Set the current conversation ID to highlight it in the list
     * @param conversationId The conversation ID
     */
    public void setCurrentConversationId(String conversationId) {
        String oldId = this.currentConversationId;
        this.currentConversationId = conversationId;
        // Notify changed for both old and new items
        if (oldId != null) {
            for (int i = 0; i < conversations.size(); i++) {
                if (conversations.get(i).getConversationId().equals(oldId)) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }
        if (conversationId != null) {
            for (int i = 0; i < conversations.size(); i++) {
                if (conversations.get(i).getConversationId().equals(conversationId)) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }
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
        boolean isActive = conversation.getConversationId() != null
                && conversation.getConversationId()
                .equals(currentConversationId);
        holder.bind(conversation, listener, editListener, isActive);
    }
    
    @Override
    public int getItemCount() {
        return conversations.size();
    }
    
    /**
     * Updates the conversation list
     * @param newConversations The new conversations
     */
    public void setConversations(List<ChatConversation> newConversations) {
        conversations.clear();
        if (newConversations != null) {
            conversations.addAll(newConversations);
        }
        notifyDataSetChanged();
    }
    
    public interface OnConversationClickListener {
        void onConversationClick(ChatConversation conversation);
    }
    
    public interface OnTitleEditClickListener {
        void onTitleEditClick(ChatConversation conversation);
    }
    
    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView summaryText;
        private final TextView dateText;
        private final TextView messageCountText;
        private final ImageButton editButton;
        private final View activeIndicator;
        private final View itemContainer;
        
        ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.conversationTitle);
            summaryText = itemView.findViewById(R.id.conversationSummary);
            dateText = itemView.findViewById(R.id.conversationDate);
            messageCountText = itemView.findViewById(R.id.messageCount);
            editButton = itemView.findViewById(R.id.editTitleButton);
            activeIndicator = itemView.findViewById(R.id.activeIndicator);
            // Get the inner container (the LinearLayout with padding
            // at index 1, after activeIndicator)
            ViewGroup root = (ViewGroup) itemView;
            itemContainer = root.getChildAt(1);
        }
        
        void bind(ChatConversation conversation, OnConversationClickListener listener, 
                 OnTitleEditClickListener editListener, boolean isActive) {
            setConversationTitle(conversation);
            applyActiveStyle(isActive);
            setSummaryText(conversation, listener, editListener);
        }
        
        private void setConversationTitle(ChatConversation conversation) {
            String title = conversation.getTitle();
            if (title == null || title.isEmpty()) {
                title = "New Conversation";
            }
            titleText.setText(title);
        }
        
        private void applyActiveStyle(boolean isActive) {
            if (isActive) {
                applyActiveIndicatorStyle();
                applyActiveContainerStyle();
                applyActiveTitleStyle();
            } else {
                applyInactiveStyle();
            }
        }
        
        private void applyActiveIndicatorStyle() {
            activeIndicator.setVisibility(View.VISIBLE);
            activeIndicator.setBackgroundColor(
                    ContextCompat.getColor(itemView.getContext(), R.color.darkPurple));
        }
        
        private void applyActiveContainerStyle() {
            if (itemContainer != null) {
                android.graphics.drawable.ColorDrawable bg =
                        new android.graphics.drawable.ColorDrawable(
                        ContextCompat.getColor(itemView.getContext(), R.color.darkPurple));
                bg.setAlpha(30);
                itemContainer.setBackground(bg);
            }
        }
        
        private void applyActiveTitleStyle() {
            titleText.setTextColor(
                    ContextCompat.getColor(itemView.getContext(), R.color.darkPurple));
            titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        
        private void applyInactiveStyle() {
            activeIndicator.setVisibility(View.GONE);
            if (itemContainer != null) {
                itemContainer.setBackgroundColor(
                        ContextCompat.getColor(itemView.getContext(), 
                        android.R.color.transparent));
            }
            titleText.setTextColor(
                    ContextCompat.getColor(itemView.getContext(), R.color.text_primary));
            titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        
        private void setSummaryText(ChatConversation conversation,
                                   OnConversationClickListener listener,
                                   OnTitleEditClickListener editListener) {
            String summary = conversation.getSummary();
            if (summary != null && !summary.isEmpty()) {
                summaryText.setText(summary);
                summaryText.setVisibility(View.VISIBLE);
            } else {
                summaryText.setVisibility(View.GONE);
            }
            
            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            dateText.setText(dateFormat.format(conversation.getCreatedAt()));
            
            messageCountText.setText(conversation.getMessageCount() + " messages");
            
            // Setup click listener for conversation
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onConversationClick(conversation);
                }
            });
            
            // Setup edit button (if present)
            if (editButton != null) {
                editButton.setVisibility(View.VISIBLE);
                editButton.setOnClickListener(v -> {
                    if (editListener != null) {
                        editListener.onTitleEditClick(conversation);
                    }
                });
                // Also support long-press on title for editing
                titleText.setOnLongClickListener(v -> {
                    if (editListener != null) {
                        editListener.onTitleEditClick(conversation);
                        return true;
                    }
                    return false;
                });
            }
        }
    }
}
