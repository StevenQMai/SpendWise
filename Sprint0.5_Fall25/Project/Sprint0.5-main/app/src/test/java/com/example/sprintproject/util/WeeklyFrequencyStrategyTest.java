package com.example.sprintproject.util;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

public class WeeklyFrequencyStrategyTest {
    private WeeklyFrequencyStrategy strategy;

    @Before
    public void setUp() {
        strategy = new WeeklyFrequencyStrategy();
    }

    @Test
    public void testBasicProperties() {
        assertEquals("weekly", strategy.getFrequencyName());
        assertEquals(7, strategy.getTotalDays());
    }

    @Test
    public void testCalculateEndDate() {
        long startDate = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        cal.add(Calendar.DAY_OF_YEAR, 7);
        assertEquals(cal.getTimeInMillis(), strategy.calculateEndDate(startDate));
    }

    @Test
    public void testGetWeekNumber() {
        long acceptedAt = System.currentTimeMillis();
        long currentTime = acceptedAt + (14 * 24 * 60 * 60 * 1000L);
        assertEquals(3, strategy.getWeekNumber(acceptedAt, currentTime));
    }

    @Test
    public void testFormatPeriodDescription() {
        long startDate = System.currentTimeMillis();
        long endDate = startDate + (7 * 24 * 60 * 60 * 1000L);
        String desc = strategy.formatPeriodDescription(startDate, endDate);
        assertNotNull(desc);
        assertTrue(desc.contains("Week:"));
    }
}
