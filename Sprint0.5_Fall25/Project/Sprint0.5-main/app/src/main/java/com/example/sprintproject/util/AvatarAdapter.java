package com.example.sprintproject.util;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Adapter for displaying avatar options in a grid
 */
public class AvatarAdapter extends RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder> {
    
    private List<String> avatarIds;
    private OnAvatarClickListener listener;
    
    public interface OnAvatarClickListener {
        void onAvatarClick(String avatarId);
    }
    
    public AvatarAdapter(List<String> avatarIds, OnAvatarClickListener listener) {
        this.avatarIds = avatarIds;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public AvatarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_avatar, parent, false);
        return new AvatarViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AvatarViewHolder holder, int position) {
        String avatarId = avatarIds.get(position);
        holder.bind(avatarId, listener);
    }
    
    @Override
    public int getItemCount() {
        return avatarIds != null ? avatarIds.size() : 0;
    }
    
    static class AvatarViewHolder extends RecyclerView.ViewHolder {
        private CircleImageView avatarImage;
        
        AvatarViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarImage = itemView.findViewById(R.id.avatarImage);
        }
        
        void bind(String avatarId, OnAvatarClickListener listener) {
            // Get drawable resource ID from avatar identifier
            int drawableId = itemView.getContext().getResources()
                    .getIdentifier(avatarId, "drawable", itemView.getContext().getPackageName());
            
            if (drawableId != 0) {
                avatarImage.setImageResource(drawableId);
            } else {
                // Fallback to placeholder if drawable not found
                avatarImage.setImageResource(R.drawable.ic_avatar_placeholder);
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAvatarClick(avatarId);
                }
            });
        }
    }
}

