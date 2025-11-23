package com.example.sprintproject.service;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.sprintproject.R;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Base class for warning services that monitor progress and trigger warnings
 * Implements common notification queue and banner display logic
 * @param <T> The type of warning object
 */
public abstract class BaseWarningService<T> {
    protected static final double WARNING_THRESHOLD_MIN = 80.0; // 80%
    protected static final double WARNING_THRESHOLD_MAX = 90.0; // 90% (inclusive)
    protected static final long WARNING_COOLDOWN_MS = 30000; // 30 seconds
    protected static final long BANNER_DISPLAY_DURATION_MS = 5000; // 5 seconds
    
    protected final NumberFormat currencyFormat;
    protected final Queue<T> warningQueue = new ConcurrentLinkedQueue<>();
    protected final Map<String, Long> lastWarningTime = new HashMap<>();
    protected final Map<String, Double> warnedItems = new HashMap<>();
    
    protected Activity currentActivity;
    protected boolean isShowingBanner = false;
    protected View currentBannerView;
    protected Handler bannerHandler = new Handler(Looper.getMainLooper());
    protected Runnable bannerDismissRunnable;
    
    protected BaseWarningService() {
        currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    }
    
    protected abstract String getTag();
    
    /**
     * Set the current activity for showing banners
     * @param activity The current activity
     */
    public void setCurrentActivity(Activity activity) {
        this.currentActivity = activity;
        Log.d(getTag(), "Activity set: "
                + (activity != null ? activity.getClass().getSimpleName() : "null"));
        if (activity != null && !warningQueue.isEmpty() && !isShowingBanner) {
            activity.runOnUiThread(() -> {
                if (!isShowingBanner && !warningQueue.isEmpty()) {
                    Log.d(getTag(), "Processing queued warnings after activity set");
                    processNextWarning();
                }
            });
        }
    }
    
    /**
     * Clear the current activity reference
     */
    public void clearCurrentActivity() {
        if (!isShowingBanner) {
            this.currentActivity = null;
        }
    }
    
    /**
     * Process the next warning in the queue
     */
    protected void processNextWarning() {
        if (isShowingBanner || currentActivity == null || warningQueue.isEmpty()) {
            return;
        }
        
        T warning = warningQueue.poll();
        if (warning != null) {
            showWarningBanner(warning);
        }
    }
    
    /**
     * Show a warning banner for the given warning
     * @param warning The warning to display
     */
    protected void showWarningBanner(T warning) {
        if (currentActivity == null) {
            Log.w(getTag(), "Cannot show banner - no activity reference");
            return;
        }
        
        currentActivity.runOnUiThread(() -> {
            isShowingBanner = true;
            
            View bannerView = LayoutInflater.from(currentActivity)
                    .inflate(R.layout.banner_budget_warning, null);
            
            TextView titleText = bannerView.findViewById(R.id.warningTitle);
            TextView messageText = bannerView.findViewById(R.id.warningMessage);
            ImageButton closeButton = bannerView.findViewById(R.id.btnDismissBanner);
            
            configureWarningBanner(warning, titleText, messageText);
            
            closeButton.setOnClickListener(v -> dismissBanner());
            
            ViewGroup rootView = currentActivity.findViewById(android.R.id.content);
            if (rootView != null) {
                // Create layout parameters for banner-sized view at the top
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT);
                params.gravity = Gravity.TOP;
                bannerView.setLayoutParams(params);
                
                rootView.addView(bannerView, 0);
                currentBannerView = bannerView;
                
                TranslateAnimation slideDown = new TranslateAnimation(
                        Animation.RELATIVE_TO_SELF, 0.0f,
                        Animation.RELATIVE_TO_SELF, 0.0f,
                        Animation.RELATIVE_TO_SELF, -1.0f,
                        Animation.RELATIVE_TO_SELF, 0.0f);
                slideDown.setDuration(300);
                bannerView.startAnimation(slideDown);
                
                bannerDismissRunnable = this::dismissBanner;
                bannerHandler.postDelayed(bannerDismissRunnable, BANNER_DISPLAY_DURATION_MS);
            }
        });
    }
    
    /**
     * Configure the warning banner with specific content
     * @param warning The warning object
     * @param titleText The title TextView
     * @param messageText The message TextView
     */
    protected abstract void configureWarningBanner(T warning, TextView titleText, 
                                                   TextView messageText);
    
    /**
     * Dismiss the currently showing banner
     */
    protected void dismissBanner() {
        if (currentBannerView == null || !isShowingBanner) {
            return;
        }
        
        if (bannerDismissRunnable != null) {
            bannerHandler.removeCallbacks(bannerDismissRunnable);
            bannerDismissRunnable = null;
        }
        
        TranslateAnimation slideUp = new TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0.0f,
                Animation.RELATIVE_TO_SELF, 0.0f,
                Animation.RELATIVE_TO_SELF, 0.0f,
                Animation.RELATIVE_TO_SELF, -1.0f);
        slideUp.setDuration(300);
        slideUp.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                // No action needed on animation start
            }
            
            @Override
            public void onAnimationEnd(Animation animation) {
                ViewGroup rootView = (ViewGroup) currentBannerView.getParent();
                if (rootView != null) {
                    rootView.removeView(currentBannerView);
                }
                currentBannerView = null;
                isShowingBanner = false;
                processNextWarning();
            }
            
            @Override
            public void onAnimationRepeat(Animation animation) {
                // No action needed on animation repeat
            }
        });
        
        currentBannerView.startAnimation(slideUp);
    }
    
    /**
     * Clear all warnings
     */
    public void clearWarnings() {
        warningQueue.clear();
        warnedItems.clear();
        lastWarningTime.clear();
    }
    
    /**
     * Check if should warn based on threshold and cooldown
     * @param itemId The ID of the item to check
     * @param progress The current progress percentage
     * @param itemName The name of the item for logging
     * @return true if should warn
     */
    protected boolean shouldWarn(String itemId, double progress, String itemName) {
        if (progress < WARNING_THRESHOLD_MIN || progress > WARNING_THRESHOLD_MAX) {
            if (progress < WARNING_THRESHOLD_MIN) {
                warnedItems.remove(itemId);
                Log.d(getTag(), itemName + " below threshold, removed from warned list");
            }
            return false;
        }
        
        Log.d(getTag(), itemName + " in warning range: " + progress + "%");
        
        Double lastWarned = warnedItems.get(itemId);
        boolean shouldWarn = false;
        
        if (lastWarned == null) {
            shouldWarn = true;
            Log.d(getTag(), "First warning for " + itemName);
        } else if ((progress - lastWarned) >= 2.0) {
            shouldWarn = true;
            Log.d(getTag(), "Progress increased by "
                    + String.format(Locale.getDefault(), "%.2f", progress - lastWarned)
                    + "% since last warning");
        } else {
            Log.d(getTag(), "Skipping warning - progress only increased by "
                    + String.format(Locale.getDefault(), "%.2f", progress - lastWarned)
                    + "% (need 2%+)");
        }
        
        if (shouldWarn) {
            Long lastWarningTimeForItem = lastWarningTime.get(itemId);
            long currentTime = System.currentTimeMillis();
            
            if (lastWarningTimeForItem == null
                    || (currentTime - lastWarningTimeForItem) >= WARNING_COOLDOWN_MS) {
                warnedItems.put(itemId, progress);
                lastWarningTime.put(itemId, currentTime);
                return true;
            } else {
                long timeSinceLastWarning = currentTime - lastWarningTimeForItem;
                Log.d(getTag(), "Cooldown active - "
                        + (WARNING_COOLDOWN_MS - timeSinceLastWarning) + "ms remaining");
            }
        }
        
        return false;
    }
}
