package com.example.sprintproject;

import com.example.sprintproject.model.Budget;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

public class BudgetActiveStatusTest {
    @Test
    public void testIsActiveCurrentPeriod() {
        Budget budget = new Budget();
        Calendar cal = Calendar.getInstance();
        budget.setStartDate(cal.getTimeInMillis());
        cal.add(Calendar.DAY_OF_MONTH, 7);
        budget.setEndDate(cal.getTimeInMillis());
        assertTrue(budget.isActive());
    }
    @Test
    public void testIsActivePastPeriod() {
        Budget budget = new Budget();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -14);
        budget.setStartDate(cal.getTimeInMillis());
        cal.add(Calendar.DAY_OF_MONTH, 7);
        budget.setEndDate(cal.getTimeInMillis());
        assertFalse(budget.isActive());
    }
    @Test
    public void testIsActiveFuturePeriod() {
        Budget budget = new Budget();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 7);
        budget.setStartDate(cal.getTimeInMillis());
        cal.add(Calendar.DAY_OF_MONTH, 7);
        budget.setEndDate(cal.getTimeInMillis());
        assertFalse(budget.isActive());
    }

    @Test

    public void testIsActiveWhenTodayEnds() {
        Budget budget = new Budget();


        Calendar cal = Calendar.getInstance();
        long today = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, -5);
        budget.setStartDate(cal.getTimeInMillis());

        budget.setEndDate(today);

        assertTrue(budget.isActive());
    }

    @Test

    public void testIsActiveIncludes2DatesPrev() {
        Budget budget = new Budget();

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -10);
        budget.setStartDate(cal.getTimeInMillis());

        cal.add(Calendar.DAY_OF_MONTH, -3);
        budget.setEndDate(cal.getTimeInMillis());
        assertFalse(budget.isActive());
    }


}

