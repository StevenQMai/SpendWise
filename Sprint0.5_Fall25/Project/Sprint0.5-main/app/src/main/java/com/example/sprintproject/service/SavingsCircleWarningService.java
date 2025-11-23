package com.example.sprintproject.service;

import android.util.Log;
import android.widget.TextView;

import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.SavingsCircleRepository;

import java.util.List;
import java.util.Locale;

/**
 * Service for monitoring savings circle progress and triggering warnings
 * Extends BaseWarningService for common warning functionality
 */
public class SavingsCircleWarningService
        extends BaseWarningService<SavingsCircleWarningService.SavingsCircleWarning> {
    private static final String TAG = "SavingsCircleWarningService";
    
    private static SavingsCircleWarningService instance;
    private final SavingsCircleRepository circleRepository;
    
    private SavingsCircleWarningService() {
        super();
        circleRepository = SavingsCircleRepository.getInstance();
    }
    
    public static synchronized SavingsCircleWarningService getInstance() {
        if (instance == null) {
            instance = new SavingsCircleWarningService();
        }
        return instance;
    }
    
    @Override
    protected String getTag() {
        return TAG;
    }
    
    @Override
    protected void configureWarningBanner(SavingsCircleWarning warning, TextView titleText,
                                          TextView messageText) {
        SavingsCircle circle = warning.getCircle();
        double progress = warning.getProgress();
        
        titleText.setText("Savings Circle Goal");
        
        String circleName;
        if (circle.getGroupName() != null && !circle.getGroupName().isEmpty()) {
            circleName = circle.getGroupName();
        } else if (circle.getChallengeTitle() != null) {
            circleName = circle.getChallengeTitle();
        } else {
            circleName = "Savings Circle";
        }
        
        double totalContributions = circle.calculateTotalContributions();
        double remaining = circle.getGoalAmount() - totalContributions;
        
        String message = String.format(Locale.getDefault(),
            "%.1f%% of %s goal reached\n"
            + "Contributed: %s | Remaining: %s",
            progress,
            circleName,
            currencyFormat.format(totalContributions),
            currencyFormat.format(remaining));
        
        messageText.setText(message);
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
        
        if (!circle.isActive()) {
            Log.d(TAG, "Circle " + circle.getGroupName()
                    + " is not active, skipping warning check");
            return;
        }
        
        double progress = circle.calculateProgress();
        String circleId = circle.getCircleId();
        
        Log.d(TAG, "Checking circle: " + circle.getGroupName()
                + " | Progress: " + String.format(Locale.getDefault(), "%.2f", progress) + "%"
                + " | Contributed: " + circle.calculateTotalContributions()
                + " | Goal: " + circle.getGoalAmount());
        
        if (shouldWarn(circleId, progress, circle.getGroupName())) {
            SavingsCircleWarning warning = new SavingsCircleWarning(circle, progress);
            warningQueue.offer(warning);
            
            Log.d(TAG, "Circle warning queued: " + circle.getGroupName()
                    + " at " + String.format(Locale.getDefault(), "%.1f", progress)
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
     * Data class for savings circle warnings
     */
    static class SavingsCircleWarning {
        private final SavingsCircle circle;
        private final double progress;
        
        SavingsCircleWarning(SavingsCircle circle, double progress) {
            this.circle = circle;
            this.progress = progress;
        }
        
        SavingsCircle getCircle() {
            return circle;
        }
        
        double getProgress() {
            return progress;
        }
    }
}

