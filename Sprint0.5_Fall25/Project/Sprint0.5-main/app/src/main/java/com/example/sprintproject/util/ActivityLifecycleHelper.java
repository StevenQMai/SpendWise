package com.example.sprintproject.util;

import android.app.Activity;
import com.example.sprintproject.service.BudgetWarningService;
import com.example.sprintproject.service.SavingsCircleWarningService;

/**
 * Helper class to reduce duplication in Activity lifecycle methods
 * Centralizes common onResume and onPause logic for warning services
 */
public final class ActivityLifecycleHelper {
    
    private ActivityLifecycleHelper() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Setup warning services when activity resumes
     * Call this in onResume() of activities that need warning notifications
     * @param activity The current activity
     */
    public static void setupWarningServices(Activity activity) {
        BudgetWarningService.getInstance().setCurrentActivity(activity);
        SavingsCircleWarningService.getInstance().setCurrentActivity(activity);
    }
    
    /**
     * Clear warning services when activity pauses
     * Call this in onPause() of activities that need warning notifications
     */
    public static void clearWarningServices() {
        BudgetWarningService.getInstance().clearCurrentActivity();
        SavingsCircleWarningService.getInstance().clearCurrentActivity();
    }
}
