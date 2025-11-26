package com.example.sprintproject.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Singleton utility class for managing app theme (Light/Dark mode)
 * Handles theme persistence in SharedPreferences and dynamic theme application
 */
public class ThemeManager {
    private static final String PREFS_NAME = "ThemeManagerPrefs";
    private static final String KEY_THEME_PREFERENCE = "theme_preference";
    
    // Theme mode constants
    public static final int MODE_LIGHT = AppCompatDelegate.MODE_NIGHT_NO;
    public static final int MODE_DARK = AppCompatDelegate.MODE_NIGHT_YES;
    
    // Theme preference strings for database storage
    public static final String PREFERENCE_LIGHT = "light";
    public static final String PREFERENCE_DARK = "dark";
    
    private static ThemeManager instance;
    private SharedPreferences prefs;
    
    private ThemeManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Get singleton instance of ThemeManager
     * @param context application context
     * @return the singleton instance
     */
    public static synchronized ThemeManager getInstance(Context context) {
        if (instance == null) {
            instance = new ThemeManager(context);
        }
        return instance;
    }
    
    /**
     * Get current theme mode from SharedPreferences
     * Defaults to Light Mode (MODE_NIGHT_NO) for first-time users
     * @return int representing theme mode (MODE_NIGHT_NO or MODE_NIGHT_YES)
     */
    public int getCurrentTheme() {
        // Default to Light Mode if not set
        int defaultMode = MODE_LIGHT;
        return prefs.getInt(KEY_THEME_PREFERENCE, defaultMode);
    }
    
    /**
     * Get current theme preference as string ("light" or "dark")
     * @return "light" or "dark"
     */
    public String getCurrentThemePreference() {
        int mode = getCurrentTheme();
        return (mode == MODE_DARK) ? PREFERENCE_DARK : PREFERENCE_LIGHT;
    }
    
    /**
     * Set theme mode and persist to SharedPreferences
     * @param mode theme mode (MODE_NIGHT_NO or MODE_NIGHT_YES)
     */
    public void setTheme(int mode) {
        if (mode != MODE_LIGHT && mode != MODE_DARK) {
            mode = MODE_LIGHT; // Default to light if invalid
        }
        prefs.edit().putInt(KEY_THEME_PREFERENCE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }
    
    /**
     * Set theme from string preference ("light" or "dark")
     * @param preference "light" or "dark"
     */
    public void setThemeFromPreference(String preference) {
        if (PREFERENCE_DARK.equals(preference)) {
            setTheme(MODE_DARK);
        } else {
            setTheme(MODE_LIGHT);
        }
    }
    
    /**
     * Apply theme to an activity
     * Should be called before setContentView() in onCreate()
     * @param activity the activity to apply theme to
     */
    public void applyTheme(Activity activity) {
        int currentTheme = getCurrentTheme();
        AppCompatDelegate.setDefaultNightMode(currentTheme);
    }
    
    /**
     * Check if current theme is dark mode
     * @param context context to check current configuration
     * @return true if dark mode is active
     */
    public boolean isDarkMode(Context context) {
        int currentTheme = getCurrentTheme();
        if (currentTheme == MODE_DARK) {
            return true;
        }
        // Also check system configuration as fallback
        int nightModeFlags = context.getResources().getConfiguration().uiMode 
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }
    
    /**
     * Get theme-aware text color for charts
     * Returns white for dark mode, black for light mode
     * @param context context to check theme
     * @return color int for chart text
     */
    public int getChartTextColor(Context context) {
        return isDarkMode(context) ? Color.WHITE : Color.BLACK;
    }
    
    /**
     * Get theme-aware secondary text color for charts
     * Returns light gray for dark mode, dark gray for light mode
     * @param context context to check theme
     * @return color int for secondary chart text
     */
    public int getChartSecondaryTextColor(Context context) {
        return isDarkMode(context) ? Color.LTGRAY : Color.GRAY;
    }
    
    /**
     * Get theme-aware background color for charts
     * Returns dark background for dark mode, light background for light mode
     * @param context context to check theme
     * @return color int for chart background
     */
    public int getChartBackgroundColor(Context context) {
        return isDarkMode(context) ? Color.parseColor("#1C1B1F") : Color.WHITE;
    }
    
    /**
     * Get theme-aware entry label color for pie charts
     * Returns white for dark mode, black for light mode
     * @param context context to check theme
     * @return color int for chart entry labels
     */
    public int getChartEntryLabelColor(Context context) {
        return isDarkMode(context) ? Color.WHITE : Color.BLACK;
    }
    
    /**
     * Reset theme to default (Light Mode)
     * Used on logout
     */
    public void resetToDefault() {
        setTheme(MODE_LIGHT);
    }
}

