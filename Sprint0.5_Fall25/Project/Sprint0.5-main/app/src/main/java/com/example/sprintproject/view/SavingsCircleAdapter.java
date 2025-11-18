package com.example.sprintproject.view;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.ExpenseRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SavingsCircleAdapter
        extends RecyclerView.Adapter<SavingsCircleAdapter.CircleViewHolder> {
    
    private List<SavingsCircle> circles;
    private final OnCircleClickListener listener;
    
    public SavingsCircleAdapter(List<SavingsCircle> circles, OnCircleClickListener listener) {
        this.circles = circles;
        this.listener = listener;
    }
    
    public void updateCircles(List<SavingsCircle> newCircles) {
        if (newCircles == null) {
            this.circles = new ArrayList<>();
        } else {
            this.circles = newCircles;
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public CircleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_savings_circle, parent, false);
        return new CircleViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CircleViewHolder holder, int position) {
        SavingsCircle circle = circles.get(position);
        holder.bind(circle, listener);
    }
    
    @Override
    public int getItemCount() {
        return circles.size();
    }
    
    public interface OnCircleClickListener {
        void onCircleClick(SavingsCircle circle);
    }
    
    static class CircleViewHolder extends RecyclerView.ViewHolder {
        private final View statusIndicator;
        private final TextView groupNameTextView;
        private final TextView challengeTitleTextView;
        private final TextView frequencyTextView;
        private final TextView goalAmountTextView;
        private final TextView progressTextView;
        private final ProgressBar progressBar;
        private final TextView memberCountTextView;
        private final TextView dateCreatedTextView;
        
        CircleViewHolder(@NonNull View itemView) {
            super(itemView);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
            groupNameTextView = itemView.findViewById(R.id.groupNameText);
            challengeTitleTextView = itemView.findViewById(R.id.challengeTitleText);
            frequencyTextView = itemView.findViewById(R.id.frequencyText);
            goalAmountTextView = itemView.findViewById(R.id.goalAmountText);
            progressTextView = itemView.findViewById(R.id.progressPercentageText);
            progressBar = itemView.findViewById(R.id.progressBar);
            memberCountTextView = itemView.findViewById(R.id.memberCountText);
            dateCreatedTextView = itemView.findViewById(R.id.dateCreatedText);
        }
        
        void bind(SavingsCircle circle, OnCircleClickListener listener) {
            groupNameTextView.setText(circle.getGroupName());
            challengeTitleTextView.setText(circle.getChallengeTitle());
            frequencyTextView.setText(circle.getFrequency());
            
            double goalAmount = circle.getGoalAmount();
            double baseContributions = circle.calculateTotalContributions();
            
            // Initially display base contributions
            updateProgressUI(baseContributions, goalAmount, circle);
            
            // Fetch linked expenses and update UI
            ExpenseRepository expenseRepository = ExpenseRepository.getInstance();
            expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
                @Override
                public void onSuccess(List<Expense> expenses) {
                    double linkedExpensesTotal = 0.0;
                    for (Expense expense : expenses) {
                        if (circle.getCircleId().equals(expense.getCircleRef())) {
                            linkedExpensesTotal += expense.getAmount();
                        }
                    }
                    
                    // Update UI with total including linked expenses
                    double totalContributions = baseContributions + linkedExpensesTotal;
                    updateProgressUI(totalContributions, goalAmount, circle);
                }
                
                @Override
                public void onError(String error) {
                    // Keep showing base contributions on error
                    android.util.Log.e("SavingsCircleAdapter", "Error fetching expenses: " + error);
                }
            });
            
            // Member count
            int memberCount = circle.getMemberIds() != null ? circle.getMemberIds().size() : 0;
            String memberText = memberCount == 1 ? "1 member" : memberCount + " members";
            memberCountTextView.setText(memberText);
            
            // Format date
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.US);
            String dateText = "Created: " + dateFormat.format(new Date(circle.getCreatedAt()));
            dateCreatedTextView.setText(dateText);
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCircleClick(circle);
                }
            });
        }
        
        private void updateProgressUI(double contributions, double goalAmount, SavingsCircle circle) {
            double progress = (contributions / goalAmount) * 100.0;
            progress = Math.min(100.0, Math.max(0.0, progress));
            
            // Set status indicator color based on progress
            GradientDrawable drawable = (GradientDrawable) statusIndicator.getBackground();
            if (drawable != null) {
                if (progress >= 100) {
                    drawable.setColor(Color.parseColor("#4CAF50")); // Green - Completed
                } else if (progress >= 50) {
                    drawable.setColor(Color.parseColor("#2196F3")); // Blue - In Progress (>50%)
                } else {
                    drawable.setColor(Color.parseColor("#FFC107")); // Yellow - In Progress (<50%)
                }
            }
            
            // Format amounts
            goalAmountTextView.setText(String.format(Locale.US, "of $%.2f", goalAmount));
            progressTextView.setText(String.format(Locale.US, "$%.2f contributed", contributions));
            progressBar.setProgress((int) progress);
        }
    }
}
