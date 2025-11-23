package com.example.sprintproject.service;

import android.app.Activity;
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

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;

import java.text.NumberFormat;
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
    private static final double WARNING_THRESHOLD_MAX = 90.0; // 90% (inclusive)
    
    private static BudgetWarningService instance;
    private final BudgetRepository budgetRepository;
    private final NumberFormat currencyFormat;
    
    // Notification queue to prevent overlapping pop-ups
    private final Queue<BudgetWarning> warningQueue =
            new ConcurrentLinkedQueue<>();
    // Track last warning per budget
    private final Map<String, Long> lastWarningTime = new HashMap<>();
    // 30 seconds between warnings for same budget
    private static final long WARNING_COOLDOWN_MS = 30000;
    
    // Track which budgets have already been warned (to avoid duplicate warnings)
    // budgetId -> last warned percentage
    private final Map<String, Double> warnedBudgets = new HashMap<>();
    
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
     * @param activity The activity to set as current
     */
    public void setCurrentActivity(Activity activity) {
        this.currentActivity = activity;
        Log.d(TAG, "Activity set: "
                + (activity != null ? activity.getClass().getSimpleName() : "null"));
        // Process any queued warnings when activity becomes available (on UI thread)
        if (activity != null && !warningQueue.isEmpty() && !isShowingBanner) {
            activity.runOnUiThread(() -> {
                if (!isShowingBanner && !warningQueue.isEmpty()) {
                    Log.d(TAG, "Processing queued warnings after activity set");
                    processNextWarning();
                }
            });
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
        if (budget == null) {
            Log.w(TAG, "checkBudget called with null budget");
            return;
        }
        
        if (budget.getTotalAmount() <= 0) {
            Log.d(TAG, "Budget " + budget.getBudgetTitle() + " has zero or negative total amount");
            return;
        }
        
        // Only check active budgets
        if (!budget.isActive()) {
            Log.d(TAG, "Budget " + budget.getBudgetTitle()
                    + " is not active, skipping warning check");
            return;
        }
        
        double utilization = budget.calculateProgress();
        String budgetId = budget.getBudgetId();
        
        Log.d(TAG, "Checking budget: " + budget.getBudgetTitle()
                + " | Utilization: " + String.format("%.2f", utilization) + "%"
                + " | Spent: " + budget.getCurrentSpent()
                + " | Total: " + budget.getTotalAmount());
        
        // Check if budget is in warning range (80-90% inclusive)
        if (utilization >= WARNING_THRESHOLD_MIN && utilization <= WARNING_THRESHOLD_MAX) {
            Log.d(TAG, "Budget in warning range: " + utilization + "%");
            
            // Check if we've already warned for this exact percentage (avoid duplicate warnings)
            Double lastWarned = warnedBudgets.get(budgetId);
            
            // Only warn if:
            // 1. We haven't warned for this budget yet, OR
            // 2. The utilization has increased by at least 2% since last warning
            boolean shouldWarn = false;
            if (lastWarned == null) {
                shouldWarn = true;
                Log.d(TAG, "First warning for budget: " + budget.getBudgetTitle());
            } else if ((utilization - lastWarned) >= 2.0) {
                shouldWarn = true;
                Log.d(TAG, "Utilization increased by "
                        + String.format("%.2f", utilization - lastWarned)
                        + "% since last warning");
            } else {
                Log.d(TAG, "Skipping warning - utilization only increased by "
                        + String.format("%.2f", utilization - lastWarned)
                        + "% (need 2%+)");
            }
            
            if (shouldWarn) {
                // Check cooldown period
                Long lastWarningTime = this.lastWarningTime.get(budgetId);
                long currentTime = System.currentTimeMillis();
                
                if (lastWarningTime == null
                        || (currentTime - lastWarningTime) >= WARNING_COOLDOWN_MS) {
                    // Create warning and add to queue
                    BudgetWarning warning = new BudgetWarning(budget, utilization);
                    warningQueue.offer(warning);
                    
                    // Update tracking
                    warnedBudgets.put(budgetId, utilization);
                    this.lastWarningTime.put(budgetId, currentTime);
                    
                    Log.d(TAG, "Budget warning queued: " + budget.getBudgetTitle()
                            + " at " + String.format("%.1f", utilization)
                            + "% | Queue size: " + warningQueue.size());
                    
                    // Try to show immediately if activity is available (run on main thread)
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
                } else {
                    long timeSinceLastWarning = currentTime - lastWarningTime;
                    Log.d(TAG, "Cooldown active - "
                            + (WARNING_COOLDOWN_MS - timeSinceLastWarning)
                            + "ms remaining");
                }
            }
        } else if (utilization < WARNING_THRESHOLD_MIN) {
            // Budget is below threshold, remove from warned list
            // (allows re-warning if it goes back up)
            warnedBudgets.remove(budgetId);
            Log.d(TAG, "Budget below threshold, removed from warned list");
        } else if (utilization > WARNING_THRESHOLD_MAX) {
            Log.d(TAG, "Budget above 90% threshold: " + utilization + "%");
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
     * Must be called on main/UI thread
     */
    private void processNextWarning() {
        if (isShowingBanner) {
            Log.d(TAG, "Already showing banner, skipping");
            return;
        }
        
        if (currentActivity == null) {
            Log.w(TAG, "No current activity, cannot show banner");
            return;
        }
        
        if (currentActivity.isFinishing()) {
            Log.w(TAG, "Activity is finishing, cannot show banner");
            return;
        }
        
        if (warningQueue.isEmpty()) {
            Log.d(TAG, "Warning queue is empty");
            return;
        }
        
        BudgetWarning warning = warningQueue.poll();
        if (warning != null) {
            Log.d(TAG, "Processing warning from queue: " + warning.getBudget().getBudgetTitle());
            showWarningBanner(warning);
        }
    }
    
    /**
     * Show warning banner for a budget (stays for 5 seconds)
     * Must be called on main/UI thread
     * @param warning The budget warning to display
     */
    private void showWarningBanner(BudgetWarning warning) {
        if (currentActivity == null || currentActivity.isFinishing()) {
            Log.w(TAG, "Activity unavailable, putting warning back in queue");
            // Activity no longer available, put warning back in queue
            warningQueue.offer(warning);
            return;
        }
        
        try {
            isShowingBanner = true;
            
            Budget budget = warning.getBudget();
            double utilization = warning.getUtilization();
            double remaining = budget.getTotalAmount() - budget.getCurrentSpent();
            
            Log.d(TAG, "Displaying banner for: " + budget.getBudgetTitle()
                    + " at " + utilization + "%");
            
            // Inflate banner layout
            LayoutInflater inflater = LayoutInflater.from(currentActivity);
            View bannerView = inflater.inflate(R.layout.banner_budget_warning, null);
            
            // Set banner content
            TextView titleText = bannerView.findViewById(R.id.warningTitle);
            TextView messageText = bannerView.findViewById(R.id.warningMessage);
            ImageButton dismissButton = bannerView.findViewById(R.id.btnDismissBanner);
            
            if (titleText == null || messageText == null || dismissButton == null) {
                Log.e(TAG, "Banner view elements not found!");
                isShowingBanner = false;
                processNextWarning();
                return;
            }
            
            String message = String.format(Locale.getDefault(),
                "%.1f%% of %s budget used\n"
                + "Spent: %s | Remaining: %s",
                utilization,
                budget.getBudgetTitle(),
                currencyFormat.format(budget.getCurrentSpent()),
                currencyFormat.format(remaining));
            
            messageText.setText(message);
            
            // Get the decor view and add banner as overlay at the top
            ViewGroup decorView = (ViewGroup) currentActivity.getWindow().getDecorView();
            
            // Create FrameLayout params for overlay positioning
            android.widget.FrameLayout.LayoutParams params =
                    new android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
            params.gravity = android.view.Gravity.TOP;
            
            bannerView.setLayoutParams(params);
            
            // Remove any existing banner first
            if (currentBannerView != null) {
                ViewGroup parent = (ViewGroup) currentBannerView.getParent();
                if (parent != null) {
                    parent.removeView(currentBannerView);
                }
            }
            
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
            dismissButton.setOnClickListener(v -> {
                Log.d(TAG, "Banner dismissed manually");
                dismissBanner();
            });
            
            // Set up auto-dismiss after 5 seconds
            bannerDismissRunnable = () -> {
                Log.d(TAG, "Banner auto-dismissing after 5 seconds");
                dismissBanner();
            };
            bannerHandler.postDelayed(bannerDismissRunnable, BANNER_DISPLAY_DURATION_MS);
            
            Log.d(TAG, "Budget warning banner displayed: " + budget.getBudgetTitle()
                    + " at " + String.format("%.1f", utilization) + "%");
        } catch (Exception e) {
            Log.e(TAG, "Error showing banner: " + e.getMessage(), e);
            isShowingBanner = false;
            // Put warning back in queue to retry
            warningQueue.offer(warning);
            processNextWarning();
        }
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
            public void onAnimationStart(Animation animation) { }
            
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
            public void onAnimationRepeat(Animation animation) { }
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

