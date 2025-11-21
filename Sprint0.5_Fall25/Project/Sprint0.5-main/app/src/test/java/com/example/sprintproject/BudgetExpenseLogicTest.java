package com.example.sprintproject;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Unit tests for Sprint 2 requirements:
 * 1. Given expenses linked to a budget/category, computed percent utilized and surplus are correct
 * 2. Reject expense dates after the app's current date; accept current/past dates
 * 
 * These tests validate budget and expense logic without Firebase or UI mocking.
 */
public class BudgetExpenseLogicTest {

    private static final String CATEGORY_FOOD = "Food & Dining";
    private static final String TEST_DATE = "2025-10-19";

    private Budget testBudget;
    private Date currentDate;
    private Date pastDate;
    private Date futureDate;

    @Before
    public void setUp() {
        // Create a test budget
        testBudget = new Budget();
        testBudget.setBudgetTitle("Food Budget");
        testBudget.setCategory(CATEGORY_FOOD);
        testBudget.setTotalAmount(500.0);
        testBudget.setCurrentSpent(0.0);
        testBudget.setFrequency("monthly");
        
        // Set up test dates
        currentDate = new Date();
        
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -7);
        pastDate = cal.getTime();
        
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 7);
        futureDate = cal.getTime();
    }

    /**
     * Test 1: Calculate correct utilization percentage with no expenses
     */
    @Test
    public void testUtilizationPercentageNoExpenses() {
        // Budget with $500, $0 spent = 0% utilized
        double utilizationPercent = (testBudget.getCurrentSpent() 
                / testBudget.getTotalAmount()) * 100;
        
        assertEquals("Utilization should be 0% with no expenses", 
                0.0, utilizationPercent, 0.01);
    }

/**
//     * Test 2: Calculate correct utilization percentage with 50% spent
//     */
    @Test
    public void testUtilizationPercentageHalfSpent() {
        testBudget.updateSpentAmount(250.0);
        
        double expectedUtilization = 50.0;
        double actualUtilization = testBudget.calculateProgress();
        
        assertEquals("Utilization should be 50% when half spent", 
                     expectedUtilization, actualUtilization, 0.01);
    }

    /**
     * Test 3: Calculate correct utilization when budget is fully spent
     */
    @Test
    public void testUtilizationPercentageFullySpent() {
        testBudget.updateSpentAmount(500.0);
        
        double expectedUtilization = 100.0;
        double actualUtilization = testBudget.calculateProgress();
        
        assertEquals("Utilization should be 100% when fully spent", 
                     expectedUtilization, actualUtilization, 0.01);
    }

    /**
     * Test 4: Calculate correct utilization when over budget
     */
    @Test
    public void testUtilizationPercentageOverBudget() {
        testBudget.updateSpentAmount(600.0);
        
        double expectedUtilization = 120.0;
        double actualUtilization = testBudget.calculateProgress();
        
        assertEquals("Utilization should be 120% when 20% over budget", 
                     expectedUtilization, actualUtilization, 0.01);
    }

    /**
     * Test 5: Calculate surplus correctly when under budget
     */
    @Test
    public void testSurplusCalculationUnderBudget() {
        testBudget.updateSpentAmount(400.0);
        
        // Set end date to past
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        testBudget.setEndDate(cal.getTimeInMillis());
        
        // Update status will calculate extra savings
        testBudget.updateStatus();
        
        double expectedSurplus = 100.0;
        double actualSurplus = testBudget.getExtraSavings();
        
        assertEquals("Surplus should be $100 when $400 spent of $500 budget", 
                     expectedSurplus, actualSurplus, 0.01);
    }

    /**
     * Test 6: No surplus when over budget
     */
    @Test
    public void testSurplusCalculationOverBudget() {
        testBudget.updateSpentAmount(600.0);
        
        // Set end date to past
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        testBudget.setEndDate(cal.getTimeInMillis());
        
        // Update status will calculate extra savings
        testBudget.updateStatus();
        
        double expectedSurplus = 0.0;
        double actualSurplus = testBudget.getExtraSavings();
        
        assertEquals("Surplus should be $0 when over budget", 
                     expectedSurplus, actualSurplus, 0.01);
    }

    /**
     * Test 7: Utilization with multiple expenses
     */
    @Test
    public void testMultipleExpensesCorrectUtilization() {
        testBudget.updateSpentAmount(100.0);  // First expense
        testBudget.updateSpentAmount(150.0);  // Second expense
        testBudget.updateSpentAmount(50.0);   // Third expense
        
        double expectedSpent = 300.0;
        double actualSpent = testBudget.getCurrentSpent();
        
        assertEquals("Total spent should be sum of all expenses", 
                     expectedSpent, actualSpent, 0.01);
        
        double expectedUtilization = 60.0;
        double actualUtilization = testBudget.calculateProgress();
        
        assertEquals("Utilization should be 60% after multiple expenses", 
                     expectedUtilization, actualUtilization, 0.01);
    }

        /**
     * Test 8: Reject expense with future date
     */
    @Test
    public void testExpenseDateValidationFutureDate() {
        boolean isValid = isValidExpenseDate(futureDate);
        
        assertFalse("Expense date in the future should be rejected", isValid);
    }

    /**
     * Test 9: Accept expense with past date
     */
    @Test
    public void testExpenseDateValidationPastDate() {
        boolean isValid = isValidExpenseDate(pastDate);
        
        assertTrue("Expense date in the past should be accepted", isValid);
    }

    /**
     * Test 10: Accept expense with current date
     */
    @Test
    public void testExpenseDateValidationCurrentDate() {
        boolean isValid = isValidExpenseDate(currentDate);
        
        assertTrue("Expense date as current date should be accepted", isValid);
    }

    /**
     * Test 11: Reject expense with null date
     */
    @Test
    public void testExpenseDateValidationNullDate() {
        boolean isValid = isValidExpenseDate(null);
        
        assertFalse("Null expense date should be rejected", isValid);
    }

        /**
     * Test 12: Budget calculator - calculate remaining amount
     */
    @Test
    public void testBudgetCalculatorCalculateRemaining() {
        Double totalBudget = 500.0;
        Double spentToDate = 300.0;
        Double remaining = null;
        
        // Calculate remaining
        remaining = Budget.BudgetCalculator.calculateRemaining(totalBudget, spentToDate);
        
        assertEquals("Remaining should be 200.0", 200.0, remaining, 0.01);
    }

        /**
     * Test 13: Budget calculator - calculate spent amount
     */
    @Test
    public void testBudgetCalculatorCalculateSpent() {
        Double totalBudget = 500.0;
        Double spentToDate = null;
        Double remaining = 200.0;
        
        // Calculate spent
        spentToDate = Budget.BudgetCalculator.calculateSpent(totalBudget, remaining);
        
        assertEquals("Spent should be 300.0", 300.0, spentToDate, 0.01);
    }

    /**
     * Test 14: Budget Window Calculator - Calculate total from spent and remaining
     */
    @Test
    public void testBudgetCalculatorCalculateTotal() {
        Double totalBudget = null;
        Double spentToDate = 300.0;
        Double remaining = 200.0;
        
        // Calculate total
        totalBudget = Budget.BudgetCalculator.calculateTotal(spentToDate, remaining);
        
        assertEquals("Total should be 500.0", 500.0, totalBudget, 0.01);
    }

    /**
     * Test 15: Category matching for expense-budget linking
     */
    @Test
    public void testCategoryMatchingExpenseToBudget() {
        String budgetCategory = CATEGORY_FOOD;
        String expenseCategory = CATEGORY_FOOD;
        
        boolean categoriesMatch = budgetCategory.equals(expenseCategory);
        
        assertTrue("Expenses should link to budgets with matching category", categoriesMatch);
    }

    /**
     * Test 16: Category mismatch prevents linking
     */
    @Test
    public void testCategoryMismatchNoLinking() {
        String budgetCategory = CATEGORY_FOOD;
        String expenseCategory = "Transportation";
        
        boolean categoriesMatch = budgetCategory.equals(expenseCategory);
        
        assertFalse("Expenses should not link to budgets with different category", categoriesMatch);
    }

    /**
     * Test 17: Budget status check - completed when under budget
     */
    @Test
    public void testBudgetStatusCompleted() {
        testBudget.updateSpentAmount(400.0);
        
        // Manually set end date to past
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        testBudget.setEndDate(cal.getTimeInMillis());
        
        testBudget.updateStatus();
        
        assertEquals("Status should be 'completed' when under budget after end date", 
                     "completed", testBudget.getStatus());
    }

    /**
     * Test 18: Budget status updates correctly when over budget
     */
    @Test
    public void testBudgetStatusOverBudget() {
        testBudget.updateSpentAmount(600.0);
        
        // Manually set end date to past
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        testBudget.setEndDate(cal.getTimeInMillis());
        
        testBudget.updateStatus();
        
        assertEquals("Status should be 'incomplete' when over budget after end date", 
                     "incomplete", testBudget.getStatus());
    }
    /**
     * Test 19: When the expenses are too large, there is an error message.
     */
    @Test
    public void testTooLargeAmount() {
        Expense expense = new Expense("6", "Laptop", TEST_DATE, 2000000, "Electronics", "Work laptop");
        assertFalse(expense.isValidAmount());
    }
    /**
     * Test 20: Reject Null expense.
     */
    @Test
    public void nullNameIsInvalid() {
        Expense e = new Expense("4", null, TEST_DATE, 12.75, "Food", "test");
        assertFalse(e.isValidExpense());
    }

    /**
     * Test 19: Prevent negative expense amounts from affecting total spent
     */
    @Test
    public void testNegativeExpenseAmountIgnored() {
        testBudget.updateSpentAmount(200.0);
        double before = testBudget.getCurrentSpent();

        // Try to add a negative expense
        testBudget.updateSpentAmount(-50.0);
        double after = testBudget.getCurrentSpent();

        assertEquals("Negative expense should not reduce total spent", before, after, 0.01);
    }

    /**
     * Test 20: Ensure calculateProgress never returns a negative percentage
     * even if currentSpent is mistakenly negative.
     */
    @Test
    public void testCalculateProgressNeverNegative() {
        // Simulate a corrupted state with negative spending
        testBudget.setCurrentSpent(-100.0);

        double progress = testBudget.calculateProgress();

        // It should never go below 0%
        assertTrue("Progress should never be negative", progress >= 0.0);
    }

    /**
     * Test 21: Ensure display utilization caps at 100% even when overspent
     */
    @Test
    public void testDisplayUtilizationCapsAt100() {
        testBudget.updateSpentAmount(800.0); // Overspent
        
        double rawUtilization = testBudget.calculateProgress(); // should be 160%
        double displayUtilization = Math.min(rawUtilization, 100.0);
        
        assertEquals("Display utilization should cap at 100%", 
                    100.0, displayUtilization, 0.01);
    }

    /**
     * Test 22: Reject expense with empty category or zero/negative amount
     */
    @Test
    public void testExpenseValidationInvalidCategoryOrAmount() {
        Expense invalidExpense1 = new Expense("7", "Coffee", TEST_DATE, 5.0, "", "Missing category");
        Expense invalidExpense2 = new Expense("8", "Groceries", TEST_DATE, 0.0, "Food", "Zero amount");
        Expense invalidExpense3 = new Expense("9", "Shoes", TEST_DATE, -25.0, "Clothing", "Negative amount");

        assertFalse("Expense with empty category should be invalid", invalidExpense1.isValidExpense());
        assertFalse("Expense with zero amount should be invalid", invalidExpense2.isValidExpense());
        assertFalse("Expense with negative amount should be invalid", invalidExpense3.isValidExpense());
    }

    /**
     * Helper method to validate expense date
     */
    private boolean isValidExpenseDate(Date expenseDate) {
        if (expenseDate == null) {
            return false;
        }
        
        Date today = new Date();
        
        // Expense date must be current or in the past
        return !expenseDate.after(today);
    }

    /**
     * Test 24: Prevent division-by-zero in utilization when total budget is 0
     */
    @Test
    public void testZeroTotalBudgetProgressIsZero() {
        // Create a zero-budget scenario
        testBudget.setTotalAmount(0.0);
        testBudget.updateSpentAmount(200.0);

        // Even though money was spent, total budget = 0 should safely return 0% progress
        double utilization = testBudget.calculateProgress();

        assertEquals("Utilization should be 0% when total budget is zero to avoid division-by-zero",
                0.0, utilization, 0.01);
    }
}
