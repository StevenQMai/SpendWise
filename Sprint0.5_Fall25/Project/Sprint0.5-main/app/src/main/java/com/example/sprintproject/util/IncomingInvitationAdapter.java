package com.example.sprintproject.util;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.CircleInvitation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying incoming circle invitations with accepting/declining buttons
 */
public class IncomingInvitationAdapter extends
        RecyclerView.Adapter<IncomingInvitationAdapter.InvitationViewHolder> {

    private List<CircleInvitation> invitations;
    private OnInvitationActionListener acceptListener;
    private OnInvitationActionListener declineListener;

    public IncomingInvitationAdapter(OnInvitationActionListener acceptListener,
                                     OnInvitationActionListener declineListener) {
        this.invitations = new ArrayList<>();
        this.acceptListener = acceptListener;
        this.declineListener = declineListener;
    }

    public void setInvitations(List<CircleInvitation> invitations) {
        this.invitations = invitations != null ? invitations : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InvitationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_incoming_invitation, parent, false);
        return new InvitationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvitationViewHolder holder, int position) {
        CircleInvitation invitation = invitations.get(position);
        holder.bind(invitation);
    }

    @Override
    public int getItemCount() {
        return invitations.size();
    }

    public interface OnInvitationActionListener {
        void onAction(String invitationId, String circleId);
    }

    class InvitationViewHolder extends RecyclerView.ViewHolder {
        private TextView circleNameText;
        private TextView inviterEmailText;
        private TextView invitationDateText;
        private Button btnAccept;
        private Button btnDecline;

        public InvitationViewHolder(@NonNull View itemView) {
            super(itemView);
            circleNameText = itemView.findViewById(R.id.circleNameText);
            inviterEmailText = itemView.findViewById(R.id.inviterEmailText);
            invitationDateText = itemView.findViewById(R.id.invitationDateText);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnDecline = itemView.findViewById(R.id.btnDecline);
        }

        public void bind(CircleInvitation invitation) {
            circleNameText.setText(invitation.getCircleName());
            inviterEmailText.setText("From: " + invitation.getInviterEmail());
            
            // Format invitation date
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy",
                    Locale.getDefault());
            String dateStr = sdf.format(new Date(invitation.getCreatedAt()));
            invitationDateText.setText("Invited: " + dateStr);

            // Accept button
            btnAccept.setOnClickListener(v -> {
                if (acceptListener != null) {
                    acceptListener.onAction(invitation.getInvitationId(),
                            invitation.getCircleId());
                }
            });

            // Decline button
            btnDecline.setOnClickListener(v -> {
                if (declineListener != null) {
                    declineListener.onAction(invitation.getInvitationId(),
                            invitation.getCircleId());
                }
            });
        }
    }
}
