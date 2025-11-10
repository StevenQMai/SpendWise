package com.example.sprintproject.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Weekly frequency strategy - calculates 7-day challenge periods.
 * Implements Strategy pattern for weekly savings challenges.
 */
public class WeeklyFrequencyStrategy implements FrequencyStrategy {
    
    private static final int DAYS_IN_WEEK = 7;
    private static final String FREQUENCY_NAME = "weekly";
    
    @Override
    public long calculateEndDate(long startDate) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        cal.add(Calendar.DAY_OF_YEAR, DAYS_IN_WEEK);
        return cal.getTimeInMillis();
    }
    
    @Override
    public String getFrequencyName() {
        return FREQUENCY_NAME;
    }
    
    @Override
    public int getTotalDays() {
        return DAYS_IN_WEEK;
    }
    
    @Override
    public String formatPeriodDescription(long startDate, long endDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d", Locale.getDefault());
        String startStr = dateFormat.format(new Date(startDate));
        String endStr = dateFormat.format(new Date(endDate));
        return String.format(Locale.getDefault(), "Week: %s - %s", startStr, endStr);
    }
    
    /**
     * Calculate which week number this is for the member
     * @param acceptedAt When member accepted invitation
     * @param currentTime Current time
     * @return Week number (1-based)
     */
    public int getWeekNumber(long acceptedAt, long currentTime) {
        long diffMs = currentTime - acceptedAt;
        int daysPassed = (int) (diffMs / (1000 * 60 * 60 * 24));
        return (daysPassed / DAYS_IN_WEEK) + 1;
    }
}
