package com.example.sprintproject.util;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
public class MonthlyFrequencyStrategyTest {
    private MonthlyFrequencyStrategy strategy;

    @Before
    public void setUp() {
        strategy = new MonthlyFrequencyStrategy();
    }

    @Test
    public void testBasicProperties() {
        assertEquals("monthly", strategy.getFrequencyName());
        assertEquals(30, strategy.getTotalDays());
    }

    @Test
    public void testCalculateEndDate() {
        long startDate = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        cal.add(Calendar.MONTH, 1);
        assertEquals(cal.getTimeInMillis(), strategy.calculateEndDate(startDate));
    }

    @Test
    public void testGetActualDaysInPeriod() {
        int days = strategy.getActualDaysInPeriod(System.currentTimeMillis());
        assertTrue(days >= 28 && days <= 31);
    }

    @Test
    public void testFormattingMethods() {
        long timestamp = System.currentTimeMillis();
        String monthName = strategy.getMonthName(timestamp);
        assertNotNull(monthName);
        assertFalse(monthName.isEmpty());
        String desc = strategy.formatPeriodDescription(timestamp, timestamp + (30L * 24 * 60 * 60 * 1000L));
        assertNotNull(desc);
        assertTrue(desc.contains("Month:"));
    }
}

