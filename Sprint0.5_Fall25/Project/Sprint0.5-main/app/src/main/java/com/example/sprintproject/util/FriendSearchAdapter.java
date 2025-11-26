package com.example.sprintproject.util;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sprintproject.R;
import com.example.sprintproject.model.User;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Adapter for displaying search results when adding friends
 */
public class FriendSearchAdapter
        extends RecyclerView.Adapter<FriendSearchAdapter.SearchViewHolder> {

    private List<User> searchResults;
    private List<String> friendsList;
    private List<String> pendingRequests;
    private OnSearchActionListener listener;

    public FriendSearchAdapter(OnSearchActionListener listener) {
        this.searchResults = new ArrayList<>();
        this.friendsList = new ArrayList<>();
        this.pendingRequests = new ArrayList<>();
        this.listener = listener;
    }

    public void setSearchResults(List<User> results) {
        this.searchResults = results != null ? results : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setFriendsList(List<String> friendsList) {
        this.friendsList = friendsList != null ? friendsList : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setPendingRequests(List<String> pendingRequests) {
        this.pendingRequests = pendingRequests != null ? pendingRequests : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_search, parent, false);
        return new SearchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        User user = searchResults.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return searchResults.size();
    }

    public interface OnSearchActionListener {
        void onSendRequest(User user);
    }

    class SearchViewHolder extends RecyclerView.ViewHolder {
        private CircleImageView profilePicture;
        private TextView username;
        private TextView email;
        private TextView status;
        private Button btnSendRequest;

        public SearchViewHolder(@NonNull View itemView) {
            super(itemView);
            profilePicture = itemView.findViewById(R.id.searchResultProfilePicture);
            username = itemView.findViewById(R.id.searchResultUsername);
            email = itemView.findViewById(R.id.searchResultEmail);
            status = itemView.findViewById(R.id.searchResultStatus);
            btnSendRequest = itemView.findViewById(R.id.btnSendRequest);
        }

        public void bind(User user) {
            username.setText(user.getUsername() != null ? user.getUsername() 
                : user.getEmail().split("@")[0]);
            email.setText(user.getEmail());

            // Load profile picture with Glide
            // Load profile picture
            String avatarIdOrUrl = user.getProfilePictureUrl();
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

            // Check if already friends or request pending
            boolean isFriend = friendsList.contains(user.getUid());
            boolean isPending = pendingRequests.contains(user.getUid());

            if (isFriend) {
                status.setVisibility(View.VISIBLE);
                status.setText("Already friends");
                btnSendRequest.setEnabled(false);
                btnSendRequest.setText("Friends");
            } else if (isPending) {
                status.setVisibility(View.VISIBLE);
                status.setText("Request pending");
                btnSendRequest.setEnabled(false);
                btnSendRequest.setText("Pending");
            } else {
                status.setVisibility(View.GONE);
                btnSendRequest.setEnabled(true);
                btnSendRequest.setText("Add");
                btnSendRequest.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onSendRequest(user);
                        btnSendRequest.setEnabled(false);
                        btnSendRequest.setText("Sent");
                    }
                });
            }
        }
    }
}
