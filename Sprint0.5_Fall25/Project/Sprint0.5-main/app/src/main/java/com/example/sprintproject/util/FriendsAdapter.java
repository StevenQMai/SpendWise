package com.example.sprintproject.util;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sprintproject.R;
import com.example.sprintproject.model.Friend;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Adapter for displaying friends list
 */
public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    private List<Friend> friends;
    private OnFriendActionListener listener;

    public FriendsAdapter(OnFriendActionListener listener) {
        this.friends = new ArrayList<>();
        this.listener = listener;
    }

    public void setFriends(List<Friend> friends) {
        this.friends = friends != null ? friends : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friends.get(position);
        holder.bind(friend);
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public interface OnFriendActionListener {
        void onRemoveFriend(Friend friend);
    }

    class FriendViewHolder extends RecyclerView.ViewHolder {
        private CircleImageView profilePicture;
        private TextView username;
        private TextView email;
        private ImageButton btnRemove;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            profilePicture = itemView.findViewById(R.id.friendProfilePicture);
            username = itemView.findViewById(R.id.friendUsername);
            email = itemView.findViewById(R.id.friendEmail);
            btnRemove = itemView.findViewById(R.id.btnRemoveFriend);
        }

        public void bind(Friend friend) {
            username.setText(friend.getUsername() != null ? friend.getUsername() : "User");
            email.setText(friend.getEmail());

            // Load profile picture
            String avatarIdOrUrl = friend.getProfilePictureUrl();
            if (avatarIdOrUrl != null && !avatarIdOrUrl.isEmpty()) {
                if (com.example.sprintproject.util.AvatarHelper
                        .isAvatarIdentifier(avatarIdOrUrl)) {
                    // Load avatar drawable
                    int drawableId = com.example.sprintproject.util.AvatarHelper
                            .getAvatarDrawableId(itemView.getContext(), avatarIdOrUrl);
                    profilePicture.setImageResource(drawableId != 0 
                            ? drawableId 
                            : com.example.sprintproject.util.AvatarHelper
                                    .getPlaceholderDrawableId());
                } else {
                    // Backward compatibility: load URL with Glide
                    Glide.with(itemView.getContext())
                            .load(avatarIdOrUrl)
                            .placeholder(R.drawable.ic_avatar_placeholder)
                            .error(R.drawable.ic_avatar_placeholder)
                            .into(profilePicture);
                }
            } else {
                profilePicture.setImageResource(R.drawable.ic_avatar_placeholder);
            }

            btnRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveFriend(friend);
                }
            });
        }
    }
}
