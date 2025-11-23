package com.example.sprintproject.service;

import android.util.Log;
import android.widget.TextView;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;

import java.util.List;
import java.util.Locale;

/**
 * Service for monitoring budget spending and triggering warnings
 * Extends BaseWarningService for common warning functionality
 */
public class BudgetWarningService extends BaseWarningService<BudgetWarningService.BudgetWarning> {
    private static final String TAG = "BudgetWarningService";
    
    private static BudgetWarningService instance;
    private final BudgetRepository budgetRepository;
    
    private BudgetWarningService() {
        super();
        budgetRepository = BudgetRepository.getInstance();
    }
    
    public static synchronized BudgetWarningService getInstance() {
        if (instance == null) {
            instance = new BudgetWarningService();
        }
        return instance;
    }
    
    @Override
    protected String getTag() {
        return TAG;
    }
    
    @Override
    protected void configureWarningBanner(BudgetWarning warning, TextView titleText,
                                          TextView messageText) {
        Budget budget = warning.getBudget();
        double utilization = warning.getUtilization();
        
        titleText.setText("Budget Warning");
        
        double remaining = budget.getTotalAmount() - budget.getCurrentSpent();
        String message = String.format(Locale.getDefault(),
            "%.1f%% of %s budget used\n"
            + "Spent: %s | Remaining: %s",
            utilization,
            budget.getBudgetTitle(),
            currencyFormat.format(budget.getCurrentSpent()),
            currencyFormat.format(remaining));
        
        messageText.setText(message);
    }
    
    /**
     * Check a budget and trigger warning if threshold is reached
     * @param budget Budget to check
     */
    public void checkBudget(Budget budget) {
        if (budget == null) {
            Log.w(TAG, "checkBudget called with null budget");
            return;
        }
        
        if (budget.getTotalAmount() <= 0) {
            Log.d(TAG, "Budget " + budget.getBudgetTitle() + " has zero or negative total amount");
            return;
        }
        
        if (!budget.isActive()) {
            Log.d(TAG, "Budget " + budget.getBudgetTitle()
                    + " is not active, skipping warning check");
            return;
        }
        
        double utilization = budget.calculateProgress();
        String budgetId = budget.getBudgetId();
        
        Log.d(TAG, "Checking budget: " + budget.getBudgetTitle()
                + " | Utilization: " + String.format(Locale.getDefault(), "%.2f", utilization) + "%"
                + " | Spent: " + budget.getCurrentSpent()
                + " | Total: " + budget.getTotalAmount());
        
        if (shouldWarn(budgetId, utilization, budget.getBudgetTitle())) {
            BudgetWarning warning = new BudgetWarning(budget, utilization);
            warningQueue.offer(warning);
            
            Log.d(TAG, "Budget warning queued: " + budget.getBudgetTitle()
                    + " at " + String.format(Locale.getDefault(), "%.1f", utilization)
                    + "% | Queue size: " + warningQueue.size());
            
            if (currentActivity != null) {
                currentActivity.runOnUiThread(() -> {
                    if (!isShowingBanner) {
                        processNextWarning();
                    } else {
                        Log.d(TAG, "Banner already showing, warning queued");
                    }
                });
            } else {
                Log.w(TAG, "No current activity available, warning queued for later");
            }
        }
    }
    
    /**
     * Check all active budgets for warnings
     */
    public void checkAllBudgets() {
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                for (Budget budget : budgets) {
                    if (budget.isActive()) {
                        checkBudget(budget);
                    }
                }
            }
            
            @Override
            public void onError(String error) {
                Log.e(TAG, "Error checking budgets: " + error);
            }
        });
    }
    
    /**
     * Data class for budget warnings
     */
    static class BudgetWarning {
        private final Budget budget;
        private final double utilization;
        
        BudgetWarning(Budget budget, double utilization) {
            this.budget = budget;
            this.utilization = utilization;
        }
        
        Budget getBudget() {
            return budget;
        }
        
        double getUtilization() {
            return utilization;
        }
    }
}

