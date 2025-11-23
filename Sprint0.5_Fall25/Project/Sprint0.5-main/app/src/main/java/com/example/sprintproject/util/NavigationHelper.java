package com.example.sprintproject.util;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import com.example.sprintproject.R;
import com.example.sprintproject.view.BudgetActivity;
import com.example.sprintproject.view.ChatbotActivity;
import com.example.sprintproject.view.ExpenseLogActivity;
import com.example.sprintproject.view.MainActivity;
import com.example.sprintproject.view.SavingsCircleActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Utility class to handle bottom navigation setup across activities
 * Eliminates code duplication by centralizing navigation logic
 */
public final class NavigationHelper {
    private static final String TAG = "NavigationHelper";

    private NavigationHelper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Setup bottom navigation for an activity
     * @param activity The current activity
     * @param bottomNavigation The bottom navigation view
     * @param currentNavId The currently selected navigation item ID
     */
    public static void setupBottomNavigation(Activity activity, 
                                            BottomNavigationView bottomNavigation,
                                            int currentNavId) {
        if (bottomNavigation == null) {
            Log.w(TAG, "Bottom navigation is null");
            return;
        }

        bottomNavigation.setSelectedItemId(currentNavId);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == currentNavId) {
                // Already on this screen
                return true;
            }

            Intent intent = null;
            if (itemId == R.id.nav_home) {
                intent = new Intent(activity, MainActivity.class);
            } else if (itemId == R.id.nav_budget) {
                intent = new Intent(activity, BudgetActivity.class);
            } else if (itemId == R.id.nav_log) {
                intent = new Intent(activity, ExpenseLogActivity.class);
            } else if (itemId == R.id.nav_chat) {
                intent = new Intent(activity, ChatbotActivity.class);
            } else if (itemId == R.id.nav_profile) {
                intent = new Intent(activity, SavingsCircleActivity.class);
            }

            if (intent != null) {
                activity.startActivity(intent);
                activity.finish();
                return true;
            }

            return false;
        });
    }
}
