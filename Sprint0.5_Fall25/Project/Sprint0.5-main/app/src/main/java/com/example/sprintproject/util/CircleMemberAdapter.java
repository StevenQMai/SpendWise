package com.example.sprintproject.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.CircleMember;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying CircleMember items in a RecyclerView.
 */
public class CircleMemberAdapter extends
        RecyclerView.Adapter<CircleMemberAdapter.MemberViewHolder> {
    
    private List<CircleMember> members;
    private final Context context;
    private double goalAmount;
    private long currentTime;
    
    public CircleMemberAdapter(Context context, double goalAmount) {
        this.members = new ArrayList<>();
        this.context = context;
        this.goalAmount = goalAmount;
        this.currentTime = System.currentTimeMillis();
    }
    
    /**
     * Update the member list
     * @param newMembers New list of members
     */
    public void updateMembers(List<CircleMember> newMembers) {
        this.members = newMembers != null ? new ArrayList<>(newMembers) : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    /**
     * Update goal amount (for progress calculation)
     * @param newGoalAmount New goal amount
     */
    public void updateGoalAmount(double newGoalAmount) {
        this.goalAmount = newGoalAmount;
        notifyDataSetChanged();
    }
    
    /**
     * Update current time (for DateManager integration)
     * @param time Current timestamp
     */
    public void updateCurrentTime(long time) {
        this.currentTime = time;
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
        CircleMember member = members.get(position);
        holder.bind(member);
    }
    
    @Override
    public int getItemCount() {
        return members.size();
    }
    
    /**
     * ViewHolder for member items
     */
    class MemberViewHolder extends RecyclerView.ViewHolder {
        
        private final TextView memberInitialText;
        private final TextView memberEmailText;
        private final TextView creatorBadge;
        private final TextView completionBadge;
        private final TextView contributionAmountText;
        private final TextView startDateText;
        private final TextView endDateText;
        private final TextView periodStatusText;
        private final ProgressBar memberProgressBar;
        
        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            
            memberInitialText = itemView.findViewById(R.id.memberInitialText);
            memberEmailText = itemView.findViewById(R.id.memberEmailText);
            creatorBadge = itemView.findViewById(R.id.creatorBadge);
            completionBadge = itemView.findViewById(R.id.completionBadge);
            contributionAmountText = itemView.findViewById(R.id.contributionAmountText);
            startDateText = itemView.findViewById(R.id.startDateText);
            endDateText = itemView.findViewById(R.id.endDateText);
            periodStatusText = itemView.findViewById(R.id.periodStatusText);
            memberProgressBar = itemView.findViewById(R.id.memberProgressBar);
        }
        
        /**
         * Bind member data to views
         * @param member CircleMember to display
         */
        public void bind(CircleMember member) {
            // Display member email
            String email = member.getMemberEmail();
            if (email != null && !email.isEmpty()) {
                memberEmailText.setText(email);
                
                // Set initial (first letter of email)
                String initial = email.substring(0, 1).toUpperCase(Locale.getDefault());
                memberInitialText.setText(initial);
            } else {
                memberEmailText.setText("Unknown Member");
                memberInitialText.setText("?");
            }
            
            // Show creator badge if applicable
            if (member.isCreator()) {
                creatorBadge.setVisibility(View.VISIBLE);
            } else {
                creatorBadge.setVisibility(View.GONE);
            }
            
            // Show completion badge if member completed goal
            if (member.isCompleted()) {
                completionBadge.setVisibility(View.VISIBLE);
            } else {
                completionBadge.setVisibility(View.GONE);
            }
            
            // Display contribution amount
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            contributionAmountText.setText(currencyFormat.format(member.getContribution()));
            
            // Display dates
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
            startDateText.setText(dateFormat.format(new Date(member.getPeriodStartDate())));
            endDateText.setText(dateFormat.format(new Date(member.getPeriodEndDate())));
            
            // Display period status (check completion first)
            if (member.isCompleted()) {
                periodStatusText.setText("GOAL ACHIEVED");
                periodStatusText.setTextColor(context.getResources().getColor(
                        android.R.color.holo_green_light, null));
            } else if (member.hasPeriodEnded(currentTime)) {
                periodStatusText.setText("Period ended");
                periodStatusText.setTextColor(context.getResources().getColor(
                        android.R.color.holo_blue_dark, null));
            } else if (member.isInActivePeriod(currentTime)) {
                int daysLeft = member.getDaysRemaining(currentTime);
                periodStatusText.setText(daysLeft + " days left");
                periodStatusText.setTextColor(context.getResources().getColor(
                        android.R.color.holo_orange_dark, null));
            } else {
                periodStatusText.setText("Not started");
                periodStatusText.setTextColor(context.getResources().getColor(
                        android.R.color.darker_gray, null));
            }
            
            // Calculate and display progress
            int progress = 0;
            if (goalAmount > 0) {
                progress = (int) ((member.getContribution() / goalAmount) * 100);
                progress = Math.min(100, Math.max(0, progress));
            }
            memberProgressBar.setProgress(progress);
        }
    }
}
