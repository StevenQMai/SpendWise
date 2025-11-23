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
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.SavingsCircleRepository;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Service for monitoring savings circle progress and triggering warnings
 * Implements a notification queue to prevent overlapping pop-ups
 */
public class SavingsCircleWarningService {
    private static final String TAG = "SavingsCircleWarningService";
    private static final double WARNING_THRESHOLD_MIN = 80.0; // 80%
    private static final double WARNING_THRESHOLD_MAX = 90.0; // 90% (inclusive)
    
    private static SavingsCircleWarningService instance;
    private final SavingsCircleRepository circleRepository;
    private final NumberFormat currencyFormat;
    
    // Notification queue to prevent overlapping pop-ups
    private final Queue<SavingsCircleWarning> warningQueue =
            new ConcurrentLinkedQueue<>();
    // Track last warning per circle
    private final Map<String, Long> lastWarningTime = new HashMap<>();
    // 30 seconds between warnings for same circle
    private static final long WARNING_COOLDOWN_MS = 30000;
    
    // Track which circles have already been warned
    // (to avoid duplicate warnings)
    // circleId -> last warned percentage
    private final Map<String, Double> warnedCircles = new HashMap<>();
    
    // Current activity reference for showing banners
    private Activity currentActivity;
    private boolean isShowingBanner = false;
    private View currentBannerView;
    private Handler bannerHandler = new Handler(Looper.getMainLooper());
    private Runnable bannerDismissRunnable;
    private static final long BANNER_DISPLAY_DURATION_MS = 5000; // 5 seconds
    
    private SavingsCircleWarningService() {
        circleRepository = SavingsCircleRepository.getInstance();
        currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    }
    
    public static synchronized SavingsCircleWarningService getInstance() {
        if (instance == null) {
            instance = new SavingsCircleWarningService();
        }
        return instance;
    }
    
    /**
     * Set the current activity for showing banners
     * Should be called from each activity's onResume()
     * @param activity The current activity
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
     * Check a savings circle and trigger warning if threshold is reached
     * @param circle SavingsCircle to check
     */
    public void checkCircle(SavingsCircle circle) {
        if (circle == null) {
            Log.w(TAG, "checkCircle called with null circle");
            return;
        }
        
        if (circle.getGoalAmount() <= 0) {
            Log.d(TAG, "Circle " + circle.getGroupName()
                    + " has zero or negative goal amount");
            return;
        }
        
        // Only check active circles
        if (!circle.isActive()) {
            Log.d(TAG, "Circle " + circle.getGroupName()
                    + " is not active, skipping warning check");
            return;
        }
        
        double progress = circle.calculateProgress();
        String circleId = circle.getCircleId();
        
        Log.d(TAG, "Checking circle: " + circle.getGroupName() 
              + " | Progress: " + String.format("%.2f", progress) + "%"
              + " | Contributed: " + circle.calculateTotalContributions() 
              + " | Goal: " + circle.getGoalAmount());
        
        // Check if circle is in warning range (80-90% inclusive)
        if (progress >= WARNING_THRESHOLD_MIN
                && progress <= WARNING_THRESHOLD_MAX) {
            Log.d(TAG, "Circle in warning range: " + progress + "%");
            
            // Check if we've already warned for this exact percentage (avoid duplicate warnings)
            Double lastWarned = warnedCircles.get(circleId);
            
            // Only warn if:
            // 1. We haven't warned for this circle yet, OR
            // 2. The progress has increased by at least 2% since last warning
            boolean shouldWarn = false;
            if (lastWarned == null) {
                shouldWarn = true;
                Log.d(TAG, "First warning for circle: " + circle.getGroupName());
            } else if ((progress - lastWarned) >= 2.0) {
                shouldWarn = true;
                Log.d(TAG, "Progress increased by "
                        + String.format("%.2f", progress - lastWarned) 
                      + "% since last warning");
            } else {
                Log.d(TAG, "Skipping warning - progress only increased by " 
                      + String.format("%.2f", progress - lastWarned)
                      + "% (need 2%+)");
            }
            
            if (shouldWarn) {
                Long lastWarningTime = this.lastWarningTime.get(circleId);
                long currentTime = System.currentTimeMillis();
                
                if (lastWarningTime == null
                        || (currentTime - lastWarningTime)
                        >= WARNING_COOLDOWN_MS) {
                    // Create warning and add to queue
                    SavingsCircleWarning warning = new SavingsCircleWarning(circle, progress);
                    warningQueue.offer(warning);
                    
                    // Update tracking
                    warnedCircles.put(circleId, progress);
                    this.lastWarningTime.put(circleId, currentTime);
                    
                    Log.d(TAG, "Circle warning queued: " + circle.getGroupName()
                            + " at " 
                          + String.format("%.1f", progress) + "% | Queue size: "
                            + warningQueue.size());
                    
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
        } else if (progress < WARNING_THRESHOLD_MIN) {
            // Circle is below threshold, remove from warned list
            // (allows re-warning if it goes back up)
            warnedCircles.remove(circleId);
            Log.d(TAG, "Circle below threshold, removed from warned list");
        } else if (progress > WARNING_THRESHOLD_MAX) {
            Log.d(TAG, "Circle above 90% threshold: " + progress + "%");
        }
    }
    
    /**
     * Check all active savings circles for warnings
     */
    public void checkAllCircles() {
        circleRepository.getUserCircles(new SavingsCircleRepository.CircleCallback() {
            @Override
            public void onSuccess(List<SavingsCircle> circles) {
                for (SavingsCircle circle : circles) {
                    if (circle.isActive()) {
                        checkCircle(circle);
                    }
                }
            }
            
            @Override
            public void onError(String error) {
                Log.e(TAG, "Error checking circles: " + error);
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
        
        SavingsCircleWarning warning = warningQueue.poll();
        if (warning != null) {
            Log.d(TAG, "Processing warning from queue: " + warning.getCircle().getGroupName());
            showWarningBanner(warning);
        }
    }
    
    /**
     * Show warning banner for a savings circle (stays for 5 seconds)
     * Must be called on main/UI thread
     * @param warning The warning to display
     */
    private void showWarningBanner(SavingsCircleWarning warning) {
        if (currentActivity == null || currentActivity.isFinishing()) {
            Log.w(TAG, "Activity unavailable, putting warning back in queue");
            // Activity no longer available, put warning back in queue
            warningQueue.offer(warning);
            return;
        }
        
        try {
            isShowingBanner = true;
            
            SavingsCircle circle = warning.getCircle();
            double progress = warning.getProgress();
            double totalContributions = circle.calculateTotalContributions();
            double remaining = circle.getGoalAmount() - totalContributions;
            
            Log.d(TAG, "Displaying banner for: " + circle.getGroupName() + " at " + progress + "%");
            
            // Inflate banner layout (reuse budget warning banner)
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
            
            // Set title
            titleText.setText("Savings Circle Goal");
            
            // Format message for savings circle
            String circleName = circle.getGroupName() != null
                    && !circle.getGroupName().isEmpty() 
                ? circle.getGroupName() 
                : (circle.getChallengeTitle() != null
                    ? circle.getChallengeTitle() : "Savings Circle");
            
            String message = String.format(Locale.getDefault(),
                "%.1f%% of %s goal reached\n"
                + "Contributed: %s | Remaining: %s",
                progress,
                circleName,
                currencyFormat.format(totalContributions),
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
            
            Log.d(TAG, "Savings circle warning banner displayed: "
                    + circle.getGroupName() + " at " 
                  + String.format("%.1f", progress) + "%");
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
        if (currentBannerView == null || currentActivity == null
                || currentActivity.isFinishing()) {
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
        warnedCircles.clear();
        lastWarningTime.clear();
        isShowingBanner = false;
    }
    
    /**
     * Data class for savings circle warnings
     */
    private static class SavingsCircleWarning {
        private final SavingsCircle circle;
        private final double progress;
        
        /**
         * Constructor
         * @param circle The savings circle
         * @param progress The progress percentage
         */
        SavingsCircleWarning(SavingsCircle circle, double progress) {
            this.circle = circle;
            this.progress = progress;
        }
        
        /**
         * Get circle
         * @return The savings circle
         */
        SavingsCircle getCircle() {
            return circle;
        }
        
        /**
         * Get progress
         * @return The progress percentage
         */
        double getProgress() {
            return progress;
        }
    }
}

