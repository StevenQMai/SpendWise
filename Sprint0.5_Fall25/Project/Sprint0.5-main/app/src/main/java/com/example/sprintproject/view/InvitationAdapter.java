package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.CircleInvitation;

import java.util.ArrayList;
import java.util.List;

public class InvitationAdapter extends
    RecyclerView.Adapter<InvitationAdapter.InvitationViewHolder> {
    
    private List<CircleInvitation> invitations;
    private final OnInvitationActionListener listener;
    
    public InvitationAdapter(List<CircleInvitation> invitations,
        OnInvitationActionListener listener) {
        this.invitations = invitations != null ? invitations : new ArrayList<>();
        this.listener = listener;
    }
    
    public void updateInvitations(List<CircleInvitation> newInvitations) {
        if (newInvitations == null) {
            this.invitations = new ArrayList<>();
        } else {
            this.invitations = newInvitations;
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public InvitationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_invitation, parent, false);
        return new InvitationViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull InvitationViewHolder holder, int position) {
        CircleInvitation invitation = invitations.get(position);
        holder.bind(invitation, listener);
    }
    
    @Override
    public int getItemCount() {
        return invitations.size();
    }
    
    public interface OnInvitationActionListener {
        void onAccept(CircleInvitation invitation);
        void onDecline(CircleInvitation invitation);
    }
    
    static class InvitationViewHolder extends RecyclerView.ViewHolder {
        private final TextView circleNameText;
        private final TextView inviterText;
        private final TextView challengeTitleText;
        private final TextView statusBadge;
        private final Button btnAccept;
        private final Button btnDecline;
        
        InvitationViewHolder(@NonNull View itemView) {
            super(itemView);
            circleNameText = itemView.findViewById(R.id.circleNameText);
            inviterText = itemView.findViewById(R.id.inviterText);
            challengeTitleText = itemView.findViewById(R.id.challengeTitleText);
            statusBadge = itemView.findViewById(R.id.statusBadge);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnDecline = itemView.findViewById(R.id.btnDecline);
        }
        
        void bind(CircleInvitation invitation, OnInvitationActionListener listener) {
            circleNameText.setText(invitation.getCircleName());
            inviterText.setText("Invited by: " + invitation.getInviterEmail());
            
            // Challenge title - we'll need to fetch this from the circle if available
            // For now, just show the circle name
            challengeTitleText.setText("Circle: " + invitation.getCircleName());
            
            // Status badge
            if (CircleInvitation.STATUS_PENDING.equals(invitation.getStatus())) {
                statusBadge.setText("Pending");
                statusBadge.setTextColor(0xFFFF9800); // Orange
            } else {
                statusBadge.setVisibility(View.GONE);
            }
            
            // Set up button listeners
            btnAccept.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAccept(invitation);
                }
            });
            
            btnDecline.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDecline(invitation);
                }
            });
        }
    }
}

