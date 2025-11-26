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
import com.example.sprintproject.model.Friend;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Adapter for displaying friend requests
 */
public class FriendRequestAdapter
        extends RecyclerView.Adapter<FriendRequestAdapter.RequestViewHolder> {

    private List<Friend> requests;
    private OnRequestActionListener listener;

    public FriendRequestAdapter(OnRequestActionListener listener) {
        this.requests = new ArrayList<>();
        this.listener = listener;
    }

    public void setRequests(List<Friend> requests) {
        this.requests = requests != null ? requests : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Friend request = requests.get(position);
        holder.bind(request);
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public interface OnRequestActionListener {
        void onAcceptRequest(Friend friend);
        void onDeclineRequest(Friend friend);
    }

    class RequestViewHolder extends RecyclerView.ViewHolder {
        private CircleImageView profilePicture;
        private TextView username;
        private TextView email;
        private Button btnAccept;
        private Button btnDecline;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            profilePicture = itemView.findViewById(R.id.requestProfilePicture);
            username = itemView.findViewById(R.id.requestUsername);
            email = itemView.findViewById(R.id.requestEmail);
            btnAccept = itemView.findViewById(R.id.btnAcceptRequest);
            btnDecline = itemView.findViewById(R.id.btnDeclineRequest);
        }

        public void bind(Friend request) {
            username.setText(request.getUsername() != null ? request.getUsername() : "User");
            email.setText(request.getEmail());

            // Load profile picture
            String avatarIdOrUrl = request.getProfilePictureUrl();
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

            btnAccept.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAcceptRequest(request);
                }
            });

            btnDecline.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeclineRequest(request);
                }
            });
        }
    }
}
