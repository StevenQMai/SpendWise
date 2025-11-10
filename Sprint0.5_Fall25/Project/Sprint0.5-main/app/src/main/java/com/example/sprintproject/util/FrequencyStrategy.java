package com.example.sprintproject.util;

import java.util.Calendar;

/**
 * Strategy interface for calculating challenge period dates based on frequency.
 * Implements Strategy pattern for runtime behavior selection.
 */
public interface FrequencyStrategy {
    
    /**
     * Calculate the end date for a challenge period
     * @param startDate The start date in milliseconds
     * @return The end date in milliseconds
     */
    long calculateEndDate(long startDate);
    
    /**
     * Get the frequency name
     * @return Frequency name (e.g., "weekly", "monthly")
     */
    String getFrequencyName();
    
    /**
     * Get total days in this frequency period
     * @return Number of days
     */
    int getTotalDays();
    
    /**
     * Format period description for display
     * @param startDate Start date in milliseconds
     * @param endDate End date in milliseconds
     * @return Formatted string (e.g., "Week 1 of 1")
     */
    String formatPeriodDescription(long startDate, long endDate);
}
