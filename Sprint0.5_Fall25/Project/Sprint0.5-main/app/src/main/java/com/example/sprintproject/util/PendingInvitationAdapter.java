package com.example.sprintproject.util;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PendingInvitationAdapter extends
        RecyclerView.Adapter<PendingInvitationAdapter.InvitationViewHolder> {

    private List<Map<String, Object>> invitations;
    private OnInvitationActionListener listener;

    public interface OnInvitationActionListener {
        void onCancelInvitation(String invitationId, String inviteeEmail);
    }

    public PendingInvitationAdapter(OnInvitationActionListener listener) {
        this.invitations = new ArrayList<>();
        this.listener = listener;
    }

    public void setInvitations(List<Map<String, Object>> invitations) {
        this.invitations = invitations != null ? invitations : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InvitationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pending_invitation, parent, false);
        return new InvitationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvitationViewHolder holder, int position) {
        Map<String, Object> invitation = invitations.get(position);
        holder.bind(invitation);
    }

    @Override
    public int getItemCount() {
        return invitations.size();
    }

    class InvitationViewHolder extends RecyclerView.ViewHolder {
        private TextView inviteeEmailText;
        private TextView invitationStatusText;
        private Button btnCancelInvitation;

        public InvitationViewHolder(@NonNull View itemView) {
            super(itemView);
            inviteeEmailText = itemView.findViewById(R.id.inviteeEmailText);
            invitationStatusText = itemView.findViewById(R.id.invitationStatusText);
            btnCancelInvitation = itemView.findViewById(R.id.btnCancelInvitation);
        }

        public void bind(Map<String, Object> invitation) {
            String inviteeEmail = (String) invitation.get("inviteeEmail");
            String status = (String) invitation.get("status");
            String invitationId = (String) invitation.get("id");
            Object invitedAtObj = invitation.get("invitedAt");

            inviteeEmailText.setText(inviteeEmail != null ? inviteeEmail : "Unknown");
            
            // Format status with timestamp
            String statusText = "Pending";
            if (invitedAtObj != null) {
                try {
                    Date invitedAt;
                    if (invitedAtObj instanceof com.google.firebase.Timestamp) {
                        invitedAt = ((com.google.firebase.Timestamp) invitedAtObj).toDate();
                    } else if (invitedAtObj instanceof Date) {
                        invitedAt = (Date) invitedAtObj;
                    } else {
                        invitedAt = new Date((Long) invitedAtObj);
                    }
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, h:mm a",
                            Locale.getDefault());
                    statusText = "Sent " + sdf.format(invitedAt);
                } catch (Exception e) {
                    statusText = "Pending";
                }
            }
            invitationStatusText.setText(statusText);

            // Cancel button
            btnCancelInvitation.setOnClickListener(v -> {
                if (listener != null && invitationId != null) {
                    listener.onCancelInvitation(invitationId, inviteeEmail);
                }
            });
        }
    }
}
