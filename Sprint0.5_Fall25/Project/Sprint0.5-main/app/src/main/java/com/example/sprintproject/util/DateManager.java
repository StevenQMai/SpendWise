package com.example.sprintproject.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

/**
 * Singleton utility for managing app-wide custom date functionality.
 * Allows setting a custom "current date" that persists across activities and app restarts.
 * Used for testing expense validation, budget rollovers, and other date-dependent features.
 */
public class DateManager {
    private static final String PREFS_NAME = "DateManagerPrefs";
    private static final String KEY_CUSTOM_DATE = "customDate";
    private static final String KEY_IS_CUSTOM = "isCustomDateSet";

    private static DateManager instance;
    private SharedPreferences prefs;
    private Calendar customDate;
    private boolean isCustomDateSet;

    private DateManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME,
                Context.MODE_PRIVATE);
        loadCustomDate();
    }

    /**
     * Get singleton instance of DateManager
     * @param context application context
     * @return the singleton instance
     */
    public static synchronized DateManager getInstance(Context context) {
        if (instance == null) {
            instance = new DateManager(context);
        }
        return instance;
    }

    /**
     * Load custom date from SharedPreferences
     */
    private void loadCustomDate() {
        isCustomDateSet = prefs.getBoolean(KEY_IS_CUSTOM, false);
        if (isCustomDateSet) {
            long savedTimeMillis = prefs.getLong(KEY_CUSTOM_DATE, 0);
            if (savedTimeMillis > 0) {
                customDate = Calendar.getInstance();
                customDate.setTimeInMillis(savedTimeMillis);
            } else {
                isCustomDateSet = false;
            }
        }
    }

    /**
     * Set a custom date to be used app-wide
     * @param year the year
     * @param month the month (0-11, where 0 = January)
     * @param dayOfMonth the day of month
     */
    public void setCustomDate(int year, int month, int dayOfMonth) {
        customDate = Calendar.getInstance();
        customDate.set(year, month, dayOfMonth, 0, 0, 0);
        customDate.set(Calendar.MILLISECOND, 0);
        isCustomDateSet = true;

        // Save to SharedPreferences
        prefs.edit()
                .putLong(KEY_CUSTOM_DATE, customDate.getTimeInMillis())
                .putBoolean(KEY_IS_CUSTOM, true)
                .apply();
    }

    /**
     * Set a custom date using a Calendar instance
     * @param calendar the calendar to use as custom date
     */
    public void setCustomDate(Calendar calendar) {
        if (calendar != null) {
            setCustomDate(calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
        }
    }

    /**
     * Reset to using the actual system date
     */
    public void resetToSystemDate() {
        isCustomDateSet = false;
        customDate = null;

        // Clear from SharedPreferences
        prefs.edit()
                .remove(KEY_CUSTOM_DATE)
                .putBoolean(KEY_IS_CUSTOM, false)
                .apply();
    }

    /**
     * Check if a custom date is currently set
     * @return true if custom date is active
     */
    public boolean isCustomDateSet() {
        return isCustomDateSet;
    }

    /**
     * Get the current date (custom if set, otherwise system date)
     * @return Calendar instance representing the current date
     */
    public Calendar getCurrentDate() {
        if (isCustomDateSet && customDate != null) {
            // Return a copy to prevent external modification
            Calendar copy = Calendar.getInstance();
            copy.setTimeInMillis(customDate.getTimeInMillis());
            return copy;
        } else {
            return Calendar.getInstance();
        }
    }

    /**
     * Get the current time in milliseconds (custom if set, otherwise system time)
     * @return time in milliseconds
     */
    public long getCurrentTimeMillis() {
        if (isCustomDateSet && customDate != null) {
            return customDate.getTimeInMillis();
        } else {
            return System.currentTimeMillis();
        }
    }

    /**
     * Get a Calendar instance with the current date/time
     * This is the main method to use instead of Calendar.getInstance()
     * @param context application context
     * @return Calendar with current or custom date
     */
    public static Calendar getCalendarInstance(Context context) {
        return getInstance(context).getCurrentDate();
    }

    /**
     * Get current time in milliseconds
     * This is the main method to use instead of System.currentTimeMillis()
     * @param context application context
     * @return time in milliseconds
     */
    public static long getTimeMillis(Context context) {
        return getInstance(context).getCurrentTimeMillis();
    }

    /**
     * Get a formatted string of the current date for display
     * @return formatted date string
     */
    public String getCurrentDateFormatted() {
        Calendar cal = getCurrentDate();
        return String.format("%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * Get a formatted string of the current date for display
     * @return formatted date string
     */
    public String getCurrentDateFormatted() {
        Calendar cal = getCurrentDate();
        return String.format("%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }
}
