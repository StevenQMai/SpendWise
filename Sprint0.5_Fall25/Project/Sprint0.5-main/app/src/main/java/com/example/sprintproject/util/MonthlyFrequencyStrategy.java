package com.example.sprintproject.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Monthly frequency strategy - calculates month-long challenge periods.
 * Implements Strategy pattern for monthly savings challenges .
 */
public class MonthlyFrequencyStrategy implements FrequencyStrategy {
    
    private static final String FREQUENCY_NAME = "monthly";
    private static final int APPROXIMATE_DAYS_IN_MONTH = 30;
    
    @Override
    public long calculateEndDate(long startDate) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        cal.add(Calendar.MONTH, 1);
        return cal.getTimeInMillis();
    }
    
    @Override
    public String getFrequencyName() {
        return FREQUENCY_NAME;
    }
    
    @Override
    public int getTotalDays() {
        // Return approximate, actual varies by month
        return APPROXIMATE_DAYS_IN_MONTH;
    }
    
    @Override
    public String formatPeriodDescription(long startDate, long endDate) {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM yyyy", Locale.getDefault());
        String monthStr = monthFormat.format(new Date(startDate));
        return String.format(Locale.getDefault(), "Month: %s", monthStr);
    }
    
    /**
     * Calculate actual days in the current month period
     * @param startDate Period start date
     * @return Actual number of days in this month
     */
    public int getActualDaysInPeriod(long startDate) {
        Calendar start = Calendar.getInstance();
        start.setTimeInMillis(startDate);
        
        Calendar end = Calendar.getInstance();
        end.setTimeInMillis(startDate);
        end.add(Calendar.MONTH, 1);
        
        long diffMs = end.getTimeInMillis() - start.getTimeInMillis();
        return (int) (diffMs / (1000 * 60 * 60 * 24));
    }
    
    /**
     * Get month name for display
     * @param timestamp Timestamp in the month
     * @return Month name (e.g., "November")
     */
    public String getMonthName(long timestamp) {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM", Locale.getDefault());
        return monthFormat.format(new Date(timestamp));
    }
}
