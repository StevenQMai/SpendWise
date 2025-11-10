package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CircleMemberAdapter extends RecyclerView.Adapter<CircleMemberAdapter.MemberViewHolder> {

    private List<MemberData> members;

    public CircleMemberAdapter() {
        this.members = new ArrayList<>();
    }

    public void updateMembers(List<MemberData> newMembers) {
        if (newMembers == null) {
            this.members = new ArrayList<>();
        } else {
            this.members = new ArrayList<>(newMembers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_circle_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        MemberData member = members.get(position);
        holder.bind(member);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        private final TextView memberNameText;
        private final TextView memberRoleText;
        private final TextView memberContributionText;

        MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberNameText = itemView.findViewById(R.id.memberNameText);
            memberRoleText = itemView.findViewById(R.id.memberRoleText);
            memberContributionText = itemView.findViewById(R.id.memberContributionText);
        }

        void bind(MemberData member) {
            // Display member email or ID
            String displayName = member.getEmail() != null && !member.getEmail().isEmpty()
                    ? member.getEmail() : "Member " + member.getMemberId().substring(0, 8);
            memberNameText.setText(displayName);

            // Display role (Creator or Member)
            if (member.isCreator()) {
                memberRoleText.setText("Creator");
                memberRoleText.setVisibility(View.VISIBLE);
            } else {
                memberRoleText.setVisibility(View.GONE);
            }

            // Display contribution
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            memberContributionText.setText(currencyFormat.format(member.getContribution()));
        }
    }

    /**
     * Data class for member information
     */
    public static class MemberData {
        private final String memberId;
        private final String email;
        private final double contribution;
        private final boolean isCreator;
        private final boolean isCurrentUser;

        public MemberData(String memberId, String email, double contribution,
                         boolean isCreator, boolean isCurrentUser) {
            this.memberId = memberId;
            this.email = email;
            this.contribution = contribution;
            this.isCreator = isCreator;
            this.isCurrentUser = isCurrentUser;
        }

        public String getMemberId() {
            return memberId;
        }

        public String getEmail() {
            return email;
        }

        public double getContribution() {
            return contribution;
        }

        public boolean isCreator() {
            return isCreator;
        }

        public boolean isCurrentUser() {
            return isCurrentUser;
        }
    }
}

