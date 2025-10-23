package com.example.sprintproject.util;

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
 * RecyclerView adapter for displaying budget breakdown by category
 */
public class CategoryBudgetAdapter extends RecyclerView.Adapter<CategoryBudgetAdapter.CategoryViewHolder> {
    
    private List<CategoryBudgetItem> categories;
    
    public CategoryBudgetAdapter() {
        this.categories = new ArrayList<>();
    }
    
    /**
     * Update the list of categories
     * @param newCategories new list of category items
     */
    public void updateCategories(List<CategoryBudgetItem> newCategories) {
        android.util.Log.d("CategoryBudgetAdapter", "updateCategories called with " 
                + newCategories.size() + " items");
        
        int oldSize = categories.size();
        this.categories.clear();
        this.categories.addAll(newCategories);
        
        android.util.Log.d("CategoryBudgetAdapter", "Adapter now has " 
                + categories.size() + " items");
        
        // Notify about changes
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
        holder.bind(categories.get(position));
    }
    
    @Override
    public int getItemCount() {
        int count = categories.size();
        android.util.Log.d("CategoryBudgetAdapter", "getItemCount() returning " + count);
        return count;
    }
    
    /**
     * ViewHolder for category items
     */
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCategoryName;
        private final TextView tvSpent;
        private final TextView tvBudgeted;
        private final TextView tvRemaining;
        private final ProgressBar progressBar;
        
        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvBudgeted = itemView.findViewById(R.id.tvBudgeted);
            tvRemaining = itemView.findViewById(R.id.tvRemaining);
            progressBar = itemView.findViewById(R.id.categoryProgressBar);
        }
        
        void bind(CategoryBudgetItem item) {
            android.util.Log.d("CategoryBudgetAdapter", "Binding category: " 
                    + item.getCategoryName() + " - Spent: $" + item.getSpent() 
                    + ", Budgeted: $" + item.getBudgeted());
            
            tvCategoryName.setText(item.getCategoryName());
            tvSpent.setText(String.format(Locale.getDefault(), 
                    "Spent: $%.2f", item.getSpent()));
            tvBudgeted.setText(String.format(Locale.getDefault(), 
                    "Budget: $%.2f", item.getBudgeted()));
            
            double remaining = item.getBudgeted() - item.getSpent();
            tvRemaining.setText(String.format(Locale.getDefault(), 
                    "Remaining: $%.2f", remaining));
            
            // Update progress bar
            int progress = 0;
            if (item.getBudgeted() > 0) {
                progress = (int) ((item.getSpent() / item.getBudgeted()) * 100);
            }
            progressBar.setProgress(Math.min(progress, 100));
            
            // Change progress bar and text color based on budget status
            if (item.getSpent() > item.getBudgeted()) {
                // Over budget - show red
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(
                        itemView.getContext().getColor(R.color.budget_over_limit)));
                tvRemaining.setTextColor(itemView.getContext().getColor(R.color.budget_over_limit));
            } else {
                // Within budget - show green
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(
                        itemView.getContext().getColor(R.color.budget_remaining_positive)));
                tvRemaining.setTextColor(itemView.getContext().getColor(R.color.budget_remaining_positive));
            }
        }
    }
    
    /**
     * Data class for category budget items
     */
    public static class CategoryBudgetItem {
        private final String categoryName;
        private final double spent;
        private final double budgeted;
        
        public CategoryBudgetItem(String categoryName, double spent, double budgeted) {
            this.categoryName = categoryName;
            this.spent = spent;
            this.budgeted = budgeted;
        }
        
        public String getCategoryName() {
            return categoryName;
        }
        
        public double getSpent() {
            return spent;
        }
        
        public double getBudgeted() {
            return budgeted;
        }
    }
}
