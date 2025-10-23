package com.example.sprintproject.util;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying category budget breakdowns in a RecyclerView
 */
public class CategoryBudgetAdapter extends RecyclerView.Adapter<CategoryBudgetAdapter
        .CategoryViewHolder> {

    private List<CategoryBudgetItem> categories;

    /**
     * Constructor for CategoryBudgetAdapter
     */
    public CategoryBudgetAdapter() {
        this.categories = new ArrayList<>();
    }

    /**
     * Update the list of category items and refresh the display
     * @param newCategories new list of category budget items
     */
    public void updateCategories(List<CategoryBudgetItem> newCategories) {
        android.util.Log.d("CategoryBudgetAdapter", "updateCategories called with " 
                + newCategories.size() + " items");
        
        int oldSize = this.categories.size();
        this.categories.clear();
        this.categories.addAll(newCategories);
        
        android.util.Log.d("CategoryBudgetAdapter", "Adapter now has " 
                + this.categories.size() + " items");
        
        // Notify about the specific changes for better RecyclerView updates
        if (oldSize > 0) {
            notifyItemRangeRemoved(0, oldSize);
        }
        if (newCategories.size() > 0) {
            notifyItemRangeInserted(0, newCategories.size());
        }
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_budget, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        android.util.Log.d("CategoryBudgetAdapter", "onBindViewHolder called for position " 
                + position + " of " + categories.size());
        CategoryBudgetItem item = categories.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        int count = categories.size();
        android.util.Log.d("CategoryBudgetAdapter", "getItemCount() returning " + count);
        return count;
    }

    /**
     * ViewHolder for category budget items
     */
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCategoryName;
        private final TextView tvCategorySpent;
        private final TextView tvCategoryBudget;
        private final TextView tvCategoryRemaining;
        private final ProgressBar categoryProgressBar;

        /**
         * Constructor for CategoryViewHolder
         * @param itemView the view for this item
         */
        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvCategorySpent = itemView.findViewById(R.id.tvCategorySpent);
            tvCategoryBudget = itemView.findViewById(R.id.tvCategoryBudget);
            tvCategoryRemaining = itemView.findViewById(R.id.tvCategoryRemaining);
            categoryProgressBar = itemView.findViewById(R.id.categoryProgressBar);
        }

        /**
         * Bind category data to the view
         * @param item the category budget item to display
         */
        void bind(CategoryBudgetItem item) {
            android.util.Log.d("CategoryBudgetAdapter", "Binding category: " 
                    + item.getCategoryName() + " - Spent: $" + item.getSpent() 
                    + ", Budgeted: $" + item.getBudgeted());
            
            tvCategoryName.setText(item.getCategoryName());
            tvCategorySpent.setText(String.format(Locale.getDefault(),
                    "Spent: $%.2f", item.getSpent()));
            tvCategoryBudget.setText(String.format(Locale.getDefault(),
                    "of $%.2f", item.getBudgeted()));
            
            double remaining = item.getRemaining();
            tvCategoryRemaining.setText(String.format(Locale.getDefault(),
                    "Remaining: $%.2f", remaining));

            // Calculate progress percentage
            int progress = 0;
            if (item.getBudgeted() > 0) {
                progress = (int) ((item.getSpent() / item.getBudgeted()) * 100);
            }
            categoryProgressBar.setProgress(Math.min(progress, 100));

            // Color code based on spending
            if (remaining < 0) {
                // Over budget - red
                tvCategoryRemaining.setTextColor(Color.parseColor("#F44336"));
                categoryProgressBar.setProgressTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.parseColor("#F44336")));
            } else if (progress >= 90) {
                // Nearly at budget - yellow/orange
                tvCategoryRemaining.setTextColor(Color.parseColor("#FF9800"));
                categoryProgressBar.setProgressTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.parseColor("#FF9800")));
            } else {
                // Under budget - green
                tvCategoryRemaining.setTextColor(Color.parseColor("#4CAF50"));
                categoryProgressBar.setProgressTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.parseColor("#4CAF50")));
            }
        }
    }

    /**
     * Data class representing a category budget item
     */
    public static class CategoryBudgetItem {
        private final String categoryName;
        private final double spent;
        private final double budgeted;

        /**
         * Constructor for CategoryBudgetItem
         * @param categoryName name of the category
         * @param spent amount spent in this category
         * @param budgeted total budgeted amount for this category
         */
        public CategoryBudgetItem(String categoryName, double spent, double budgeted) {
            this.categoryName = categoryName;
            this.spent = spent;
            this.budgeted = budgeted;
        }

        /**
         * Get the category name
         * @return category name
         */
        public String getCategoryName() {
            return categoryName;
        }

        /**
         * Get the spent amount
         * @return spent amount
         */
        public double getSpent() {
            return spent;
        }

        /**
         * Get the budgeted amount
         * @return budgeted amount
         */
        public double getBudgeted() {
            return budgeted;
        }

        /**
         * Get the remaining amount
         * @return remaining amount (budgeted - spent)
         */
        public double getRemaining() {
            return budgeted - spent;
        }
    }
}
