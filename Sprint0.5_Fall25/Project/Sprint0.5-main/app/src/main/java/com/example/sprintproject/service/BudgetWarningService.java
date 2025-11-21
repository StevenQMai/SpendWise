package com.example.sprintproject.service;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Service for monitoring budget spending and triggering warnings
 * Implements a notification queue to prevent overlapping pop-ups
 */
public class BudgetWarningService {
    private static final String TAG = "BudgetWarningService";
    private static final double WARNING_THRESHOLD_MIN = 80.0; // 80%
    private static final double WARNING_THRESHOLD_MAX = 90.0; // 90%
    
    private static BudgetWarningService instance;
    private final BudgetRepository budgetRepository;
    private final NumberFormat currencyFormat;
    
    // Notification queue to prevent overlapping pop-ups
    private final Queue<BudgetWarning> warningQueue = new ConcurrentLinkedQueue<>();
    private final Map<String, Long> lastWarningTime = new HashMap<>(); // Track last warning per budget
    private static final long WARNING_COOLDOWN_MS = 30000; // 30 seconds between warnings for same budget
    
    // Track which budgets have already been warned (to avoid duplicate warnings)
    private final Map<String, Double> warnedBudgets = new HashMap<>(); // budgetId -> last warned percentage
    
    // Current activity reference for showing banners
    private Activity currentActivity;
    private boolean isShowingBanner = false;
    private View currentBannerView;
    private Handler bannerHandler = new Handler(Looper.getMainLooper());
    private Runnable bannerDismissRunnable;
    private static final long BANNER_DISPLAY_DURATION_MS = 5000; // 5 seconds
    
    private BudgetWarningService() {
        budgetRepository = BudgetRepository.getInstance();
        currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    }
    
    public static synchronized BudgetWarningService getInstance() {
        if (instance == null) {
            instance = new BudgetWarningService();
        }
        return instance;
    }
    
    /**
     * Set the current activity for showing dialogs
     * Should be called from each activity's onResume()
     */
    public void setCurrentActivity(Activity activity) {
        this.currentActivity = activity;
        // Process any queued warnings when activity becomes available
        if (!warningQueue.isEmpty() && !isShowingBanner) {
            processNextWarning();
        }
    }
    
    /**
     * Clear the current activity reference
     * Should be called from each activity's onPause()
     */
    public void clearCurrentActivity() {
        // Don't clear if we're showing a banner (keep reference)
        if (!isShowingBanner) {
            this.currentActivity = null;
        }
    }
    
    /**
     * Check a budget and trigger warning if threshold is reached
     * @param budget Budget to check
     */
    public void checkBudget(Budget budget) {
        if (budget == null || budget.getTotalAmount() <= 0) {
            return;
        }
        
        double utilization = budget.calculateProgress();
        
        // Check if budget is in warning range (80-90%)
        if (utilization >= WARNING_THRESHOLD_MIN && utilization < WARNING_THRESHOLD_MAX) {
            // Check if we've already warned for this exact percentage (avoid duplicate warnings)
            String budgetId = budget.getBudgetId();
            Double lastWarned = warnedBudgets.get(budgetId);
            
            // Only warn if:
            // 1. We haven't warned for this budget yet, OR
            // 2. The utilization has increased by at least 2% since last warning
            if (lastWarned == null || (utilization - lastWarned) >= 2.0) {
                // Check cooldown period
                Long lastWarningTime = this.lastWarningTime.get(budgetId);
                long currentTime = System.currentTimeMillis();
                
                if (lastWarningTime == null || (currentTime - lastWarningTime) >= WARNING_COOLDOWN_MS) {
                    // Create warning and add to queue
                    BudgetWarning warning = new BudgetWarning(budget, utilization);
                    warningQueue.offer(warning);
                    
                    // Update tracking
                    warnedBudgets.put(budgetId, utilization);
                    this.lastWarningTime.put(budgetId, currentTime);
                    
                    Log.d(TAG, "Budget warning queued: " + budget.getBudgetTitle() + " at " + 
                          String.format("%.1f", utilization) + "%");
                    
                    // Try to show immediately if activity is available
                    if (currentActivity != null && !isShowingBanner) {
                        processNextWarning();
                    }
                }
            }
        } else if (utilization < WARNING_THRESHOLD_MIN) {
            // Budget is below threshold, remove from warned list (allows re-warning if it goes back up)
            warnedBudgets.remove(budget.getBudgetId());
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
     * Process the next warning in the queue
     */
    private void processNextWarning() {
        if (isShowingBanner || currentActivity == null || warningQueue.isEmpty()) {
            return;
        }
        
        BudgetWarning warning = warningQueue.poll();
        if (warning != null) {
            showWarningBanner(warning);
        }
    }
    
    /**
     * Show warning banner for a budget (stays for 5 seconds)
     */
    private void showWarningBanner(BudgetWarning warning) {
        if (currentActivity == null || currentActivity.isFinishing()) {
            // Activity no longer available, put warning back in queue
            warningQueue.offer(warning);
            return;
        }
        
        isShowingBanner = true;
        
        Budget budget = warning.getBudget();
        double utilization = warning.getUtilization();
        double remaining = budget.getTotalAmount() - budget.getCurrentSpent();
        
        // Inflate banner layout
        LayoutInflater inflater = LayoutInflater.from(currentActivity);
        View bannerView = inflater.inflate(R.layout.banner_budget_warning, null);
        
        // Set banner content
        TextView titleText = bannerView.findViewById(R.id.warningTitle);
        TextView messageText = bannerView.findViewById(R.id.warningMessage);
        ImageButton dismissButton = bannerView.findViewById(R.id.btnDismissBanner);
        
        String message = String.format(Locale.getDefault(),
            "%.1f%% of %s budget used\n" +
            "Spent: %s | Remaining: %s",
            utilization,
            budget.getBudgetTitle(),
            currencyFormat.format(budget.getCurrentSpent()),
            currencyFormat.format(remaining));
        
        messageText.setText(message);
        
        // Get the decor view and add banner as overlay at the top
        ViewGroup decorView = (ViewGroup) currentActivity.getWindow().getDecorView();
        ViewGroup contentRoot = decorView.findViewById(android.R.id.content);
        
        // Create FrameLayout params for overlay positioning
        android.widget.FrameLayout.LayoutParams params = new android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = android.view.Gravity.TOP;
        
        bannerView.setLayoutParams(params);
        
        // Add banner to decor view (overlays on top of everything)
        decorView.addView(bannerView);
        currentBannerView = bannerView;
        
        // Animate banner slide down
        TranslateAnimation slideDown = new TranslateAnimation(
            Animation.RELATIVE_TO_SELF, 0.0f,
            Animation.RELATIVE_TO_SELF, 0.0f,
            Animation.RELATIVE_TO_SELF, -1.0f,
            Animation.RELATIVE_TO_SELF, 0.0f);
        slideDown.setDuration(300);
        bannerView.startAnimation(slideDown);
        
        // Set up dismiss button
        dismissButton.setOnClickListener(v -> dismissBanner());
        
        // Set up auto-dismiss after 5 seconds
        bannerDismissRunnable = () -> dismissBanner();
        bannerHandler.postDelayed(bannerDismissRunnable, BANNER_DISPLAY_DURATION_MS);
        
        Log.d(TAG, "Budget warning banner displayed: " + budget.getBudgetTitle() + " at " + 
              String.format("%.1f", utilization) + "%");
    }
    
    /**
     * Dismiss the current banner and process next warning
     */
    private void dismissBanner() {
        if (currentBannerView == null || currentActivity == null || currentActivity.isFinishing()) {
            isShowingBanner = false;
            processNextWarning();
            return;
        }
        
        // Cancel any pending dismiss runnable
        if (bannerDismissRunnable != null) {
            bannerHandler.removeCallbacks(bannerDismissRunnable);
            bannerDismissRunnable = null;
        }
        
        // Animate banner slide up
        TranslateAnimation slideUp = new TranslateAnimation(
            Animation.RELATIVE_TO_SELF, 0.0f,
            Animation.RELATIVE_TO_SELF, 0.0f,
            Animation.RELATIVE_TO_SELF, 0.0f,
            Animation.RELATIVE_TO_SELF, -1.0f);
        slideUp.setDuration(300);
        slideUp.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}
            
            @Override
            public void onAnimationEnd(Animation animation) {
                // Remove banner from view
                ViewGroup rootView = (ViewGroup) currentBannerView.getParent();
                if (rootView != null) {
                    rootView.removeView(currentBannerView);
                }
                currentBannerView = null;
                isShowingBanner = false;
                
                // Process next warning in queue
                processNextWarning();
            }
            
            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        
        currentBannerView.startAnimation(slideUp);
    }
    
    /**
     * Clear all warnings (useful for testing or reset)
     */
    public void clearWarnings() {
        // Dismiss current banner if showing
        if (isShowingBanner && bannerDismissRunnable != null) {
            bannerHandler.removeCallbacks(bannerDismissRunnable);
            dismissBanner();
        }
        warningQueue.clear();
        warnedBudgets.clear();
        lastWarningTime.clear();
        isShowingBanner = false;
    }
    
    /**
     * Data class for budget warnings
     */
    private static class BudgetWarning {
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

