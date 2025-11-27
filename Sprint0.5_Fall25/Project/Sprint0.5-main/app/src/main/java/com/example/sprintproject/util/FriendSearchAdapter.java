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

    private static final String STATUS_ALREADY_FRIENDS = "Already friends";
    private static final String STATUS_REQUEST_PENDING = "Request pending";
    private static final String BUTTON_TEXT_FRIENDS = "Friends";
    private static final String BUTTON_TEXT_PENDING = "Pending";
    private static final String BUTTON_TEXT_ADD = "Add";
    private static final String BUTTON_TEXT_SENT = "Sent";
    private static final String EMAIL_SEPARATOR = "@";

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
                : user.getEmail().split(EMAIL_SEPARATOR)[0]);
            email.setText(user.getEmail());

            loadProfilePicture(user.getProfilePictureUrl());
            updateFriendStatus(user.getUid());
        }

        /**
         * Load profile picture for the user
         * @param avatarIdOrUrl the avatar identifier or URL
         */
        private void loadProfilePicture(String avatarIdOrUrl) {
            if (avatarIdOrUrl != null && !avatarIdOrUrl.isEmpty()) {
                if (AvatarHelper.isAvatarIdentifier(avatarIdOrUrl)) {
                    loadAvatarDrawable(avatarIdOrUrl);
                } else {
                    loadImageFromUrl(avatarIdOrUrl);
                }
            } else {
                profilePicture.setImageResource(R.drawable.ic_avatar_placeholder);
            }
        }

        /**
         * Load avatar from drawable resources
         * @param avatarId the avatar identifier
         */
        private void loadAvatarDrawable(String avatarId) {
            int drawableId = AvatarHelper.getAvatarDrawableId(itemView.getContext(), avatarId);
            profilePicture.setImageResource(drawableId != 0 
                    ? drawableId 
                    : AvatarHelper.getPlaceholderDrawableId());
        }

        /**
         * Load image from URL using Glide
         * @param url the image URL
         */
        private void loadImageFromUrl(String url) {
            Glide.with(itemView.getContext())
                    .load(url)
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .error(R.drawable.ic_avatar_placeholder)
                    .into(profilePicture);
        }

        /**
         * Update friend status UI based on relationship
         * @param userId the user ID to check status for
         */
        private void updateFriendStatus(String userId) {
            boolean isFriend = friendsList.contains(userId);
            boolean isPending = pendingRequests.contains(userId);

            if (isFriend) {
                status.setVisibility(View.VISIBLE);
                status.setText(STATUS_ALREADY_FRIENDS);
                btnSendRequest.setEnabled(false);
                btnSendRequest.setText(BUTTON_TEXT_FRIENDS);
            } else if (isPending) {
                status.setVisibility(View.VISIBLE);
                status.setText(STATUS_REQUEST_PENDING);
                btnSendRequest.setEnabled(false);
                btnSendRequest.setText(BUTTON_TEXT_PENDING);
            } else {
                status.setVisibility(View.GONE);
                btnSendRequest.setEnabled(true);
                btnSendRequest.setText(BUTTON_TEXT_ADD);
                btnSendRequest.setOnClickListener(v -> handleSendRequest());
            }
        }

        /**
         * Handle send friend request action
         */
        private void handleSendRequest() {
            if (listener != null) {
                User user = searchResults.get(getAdapterPosition());
                listener.onSendRequest(user);
                btnSendRequest.setEnabled(false);
                btnSendRequest.setText(BUTTON_TEXT_SENT);
            }
        }
    }
}
