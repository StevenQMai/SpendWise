package com.example.sprintproject.util;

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
import com.example.sprintproject.model.Budget;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

//Budget Adapter
public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {
    
    private List<Budget> budgets = new ArrayList<>();
    private final OnBudgetClickListener listener;

    public BudgetAdapter(OnBudgetClickListener listener) {
        this.listener = listener;
    }

    public void setBudgets(List<Budget> budgets) {
        this.budgets = budgets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        Budget budget = budgets.get(position);
        holder.bind(budget, listener);
    }

    //Obtains the item count
    @Override
    public int getItemCount() {
        return budgets.size();
    }

    static class BudgetViewHolder extends RecyclerView.ViewHolder {
        private final View statusIndicator;
        private final TextView budgetTitle;
        private final TextView statusText;
        private final TextView categoryText;
        private final TextView frequencyText;
        private final ProgressBar budgetProgressBar;
        private final TextView spentAmountText;
        private final TextView totalAmountText;
        private final TextView extraSavingsText;
        private final TextView dateRangeText;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
            budgetTitle = itemView.findViewById(R.id.budgetTitle);
            statusText = itemView.findViewById(R.id.statusText);
            categoryText = itemView.findViewById(R.id.categoryText);
            frequencyText = itemView.findViewById(R.id.frequencyText);
            budgetProgressBar = itemView.findViewById(R.id.budgetProgressBar);
            spentAmountText = itemView.findViewById(R.id.spentAmountText);
            totalAmountText = itemView.findViewById(R.id.totalAmountText);
            extraSavingsText = itemView.findViewById(R.id.extraSavingsText);
            dateRangeText = itemView.findViewById(R.id.dateRangeText);
        }

        public void bind(Budget budget, OnBudgetClickListener listener) {
            try {
                // Set title with group indicator if linked to savings circle
                String title = budget.getBudgetTitle() != null
                        ? budget.getBudgetTitle() : "Untitled Budget";
                if (budget.getCircleRef() != null && !budget.getCircleRef().isEmpty()) {
                    title = "👥 " + title; // Add group icon for circle-linked budgets
                }
                budgetTitle.setText(title);

                // Set category and frequency
                categoryText.setText(budget.getCategory() != null
                        ? budget.getCategory() : "N/A");
                frequencyText.setText(capitalize(budget.getFrequency() != null
                        ? budget.getFrequency() : "N/A"));

                // Format currency
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

                // Set amounts
                spentAmountText.setText(String.format("%s spent",
                        currencyFormat.format(budget.getCurrentSpent())));
                totalAmountText.setText(String.format("of %s",
                        currencyFormat.format(budget.getTotalAmount())));

                // Sets progress bar
                double progress = budget.calculateProgress();
                budgetProgressBar.setProgress((int) Math.min(progress, 100));

                // Updates progress bar color based on progress
                updateProgressBarColor(budgetProgressBar, progress);

                // Sets status indicator and text based on budget status
                String status = budget.getStatus() != null
                        ? budget.getStatus() : "in_progress";
                updateStatusIndicator(status);

                // Show extra savings if budget is completed with savings
                if ("completed".equals(status) && budget.getExtraSavings() > 0) {
                    extraSavingsText.setVisibility(View.VISIBLE);
                    extraSavingsText.setText(String.format("Extra Savings: %s",
                            currencyFormat.format(budget.getExtraSavings())));
                } else {
                    extraSavingsText.setVisibility(View.GONE);
                }

                // Set date range
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d", Locale.US);
                String startDateStr = dateFormat.format(new Date(budget.getStartDate()));
                String endDateStr = dateFormat.format(new Date(budget.getEndDate()));
                dateRangeText.setText(String.format("%s - %s", startDateStr, endDateStr));

                // Set click listener
                itemView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onBudgetClick(budget);
                    }
                });
            } catch (Exception e) {
                // Silently handle error, don't crash
                budgetTitle.setText("Error loading budget");
            }
        }

        private void updateProgressBarColor(ProgressBar progressBar, double progress) {
            int color;
            if (progress >= 100) {
                color = Color.parseColor("#F44336"); // Red
            } else if (progress >= 75) {
                color = Color.parseColor("#FFC107"); // Yellow
            } else {
                color = Color.parseColor("#4CAF50"); // Green
            }
            progressBar.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(color));
        }

        private void updateStatusIndicator(String status) {
            int color;
            String statusLabel;

            switch (status.toLowerCase()) {
            case "completed":
                color = Color.parseColor("#4CAF50"); // Green
                statusLabel = "Completed";
                break;
            case "in_progress":
                color = Color.parseColor("#FFC107"); // Yellow
                statusLabel = "In Progress";
                break;
            case "incomplete":
                color = Color.parseColor("#F44336"); // Red
                statusLabel = "Incomplete";
                break;
            default:
                color = Color.parseColor("#9E9E9E"); // Gray
                statusLabel = "Unknown";
                break;
            }

            // Update status indicator circle color
            GradientDrawable drawable = (GradientDrawable) statusIndicator.getBackground();
            if (drawable != null) {
                drawable.setColor(color);
            }

            // Update status text
            statusText.setText(statusLabel);
            statusText.setTextColor(color);

            // Update status badge background
            GradientDrawable badgeDrawable = (GradientDrawable) statusText.getBackground();
            if (badgeDrawable != null) {
                // Set background with 20% opacity
                int backgroundColor = Color.argb(51,
                        Color.red(color),
                        Color.green(color),
                        Color.blue(color));
                badgeDrawable.setColor(backgroundColor);
            }
        }

        private String capitalize(String str) {
            if (str == null || str.isEmpty()) {
                return str;
            }
            return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
        }
    }

    public interface OnBudgetClickListener {
        void onBudgetClick(Budget budget);
    }
}
