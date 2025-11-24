package com.example.sprintproject;

import com.example.sprintproject.model.Budget;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Budget.updateRemainingAmount() method
 * Tests the calculation and update of remaining budget amount
 */
public class BudgetRemainingAmountTest {

    private Budget testBudget;

    @Before
    public void setUp() {
        // Create a test budget
        testBudget = new Budget();
        testBudget.setBudgetTitle("Test Budget");
        testBudget.setCategory("Food & Dining");
        testBudget.setTotalAmount(1000.0);
        testBudget.setCurrentSpent(0.0);
        testBudget.setFrequency("monthly");
    }

    /**
     * Test 1: updateRemainingAmount calculates correctly when no expenses
     */
    @Test
    public void testUpdateRemainingAmountNoExpenses() {
        // Budget: $1000 total, $0 spent
        testBudget.setTotalAmount(1000.0);
        testBudget.setCurrentSpent(0.0);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Remaining should equal total amount
        double expectedRemaining = 1000.0;
        double actualRemaining = testBudget.getRemainingAmount();
        
        assertEquals("Remaining amount should equal total when no expenses", 
                     expectedRemaining, actualRemaining, 0.01);
    }

    /**
     * Test 2: updateRemainingAmount calculates correctly with expenses
     */
    @Test
    public void testUpdateRemainingAmountWithExpenses() {
        // Budget: $1000 total, $350 spent
        testBudget.setTotalAmount(1000.0);
        testBudget.setCurrentSpent(350.0);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Remaining should be total - spent
        double expectedRemaining = 650.0;
        double actualRemaining = testBudget.getRemainingAmount();
        
        assertEquals("Remaining amount should be total minus spent", 
                     expectedRemaining, actualRemaining, 0.01);
    }

    /**
     * Test 3: updateRemainingAmount handles zero total amount
     */
    @Test
    public void testUpdateRemainingAmountZeroTotalAmount() {
        // Budget: $0 total, $0 spent
        testBudget.setTotalAmount(0.0);
        testBudget.setCurrentSpent(0.0);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Remaining should be 0
        double expectedRemaining = 0.0;
        double actualRemaining = testBudget.getRemainingAmount();
        
        assertEquals("Remaining amount should be 0 when total is 0", 
                     expectedRemaining, actualRemaining, 0.01);
    }

    /**
     * Test 4: updateRemainingAmount handles over-budget scenario
     */
    @Test
    public void testUpdateRemainingAmountOverBudget() {
        // Budget: $500 total, $750 spent (over budget)
        testBudget.setTotalAmount(500.0);
        testBudget.setCurrentSpent(750.0);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Remaining should be negative (total - spent)
        double expectedRemaining = -250.0;
        double actualRemaining = testBudget.getRemainingAmount();
        
        assertEquals("Remaining amount should be negative when over budget", 
                     expectedRemaining, actualRemaining, 0.01);
    }

    /**
     * Test 5: updateRemainingAmount updates correctly after multiple expense additions
     */
    @Test
    public void testUpdateRemainingAmountAfterMultipleExpenses() {
        // Budget: $1000 total
        testBudget.setTotalAmount(1000.0);
        
        // Add expenses incrementally
        testBudget.updateSpentAmount(100.0);
        testBudget.updateRemainingAmount();
        assertEquals("After first expense", 900.0, testBudget.getRemainingAmount(), 0.01);
        
        testBudget.updateSpentAmount(200.0);
        testBudget.updateRemainingAmount();
        assertEquals("After second expense", 700.0, testBudget.getRemainingAmount(), 0.01);
        
        testBudget.updateSpentAmount(150.0);
        testBudget.updateRemainingAmount();
        assertEquals("After third expense", 550.0, testBudget.getRemainingAmount(), 0.01);
    }

    /**
     * Test 6: updateRemainingAmount with decimal amounts
     */
    @Test
    public void testUpdateRemainingAmountDecimalAmounts() {
        // Budget: $1000.50 total, $123.75 spent
        testBudget.setTotalAmount(1000.50);
        testBudget.setCurrentSpent(123.75);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Remaining should be 876.75
        double expectedRemaining = 876.75;
        double actualRemaining = testBudget.getRemainingAmount();
        
        assertEquals("Remaining amount should handle decimals correctly", 
                     expectedRemaining, actualRemaining, 0.01);
    }

    /**
     * Test 7: updateRemainingAmount maintains consistency with getRemainingAmount
     */
    @Test
    public void testUpdateRemainingAmountConsistencyWithGetter() {
        // Set values directly
        testBudget.setTotalAmount(800.0);
        testBudget.setCurrentSpent(300.0);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Get remaining amount
        double remaining = testBudget.getRemainingAmount();
        
        // Manually calculate expected
        double expected = 800.0 - 300.0;
        
        assertEquals("Remaining amount should match manual calculation", 
                     expected, remaining, 0.01);
    }

    /**
     * Test 8: updateRemainingAmount works with very large amounts
     */
    @Test
    public void testUpdateRemainingAmountVeryLargeAmounts() {
        // Budget: $1,000,000 total, $250,000 spent
        testBudget.setTotalAmount(1000000.0);
        testBudget.setCurrentSpent(250000.0);
        
        // Update remaining amount
        testBudget.updateRemainingAmount();
        
        // Remaining should be $750,000
        double expectedRemaining = 750000.0;
        double actualRemaining = testBudget.getRemainingAmount();
        
        assertEquals("Remaining amount should handle large amounts correctly", 
                     expectedRemaining, actualRemaining, 0.01);
    }

    /**
     * Test 9: this methods handles situations with negative amounts
     */
    @Test
    public void testUpdateRemainingAmountLessThan0Spent() {

        testBudget.setTotalAmount(10.0);
        testBudget.setCurrentSpent((-55.0));

        testBudget.updateRemainingAmount();

        double goal = 65.0;

        double reality = testBudget.getRemainingAmount();

        assertEquals("The reamaining amount should increase when you spend negative money!", goal, reality, 0.01);

    }

    /**
     * Test 10: this helps update the remaining amount once you reset how much you have spent
     */
    @Test
    public void testUpdateRemainingSpentAfterResetAmount() {
        testBudget.setTotalAmount(600.0);
        testBudget.setCurrentSpent((155.0));

        testBudget.updateRemainingAmount();


        testBudget.setCurrentSpent(0.0);
        testBudget.updateRemainingAmount();


        double expectedGoal = 600.0;

        double realityGoal = testBudget.getRemainingAmount();
        assertEquals("The remaining should reset back to the orgial total after the amount is spent/reset! ", expectedGoal, realityGoal, 0.01);
    }
    @Test
    public void testUpdateSpentAmountAccumulates() {
        testBudget.setTotalAmount(1000.0);

        testBudget.updateSpentAmount(50.0);
        assertEquals(50.0, testBudget.getCurrentSpent(), 0.01);

        testBudget.updateSpentAmount(25.5);
        assertEquals(75.5, testBudget.getCurrentSpent(), 0.01);

        testBudget.updateSpentAmount(124.5);
        assertEquals(200.0, testBudget.getCurrentSpent(), 0.01);
    }

    @Test
    public void testUpdateSpentAmountWithNegativeInput() {
        testBudget.setTotalAmount(500.0);
        testBudget.setCurrentSpent(100.0);

        testBudget.updateSpentAmount(-50.0);

        assertEquals("Spent should decrease when adding negative numbers",
                50.0, testBudget.getCurrentSpent(), 0.01);
    }

    @Test
    public void testUpdateRemainingAmountClampToZero() {
        testBudget.setTotalAmount(100.0);
        testBudget.setCurrentSpent(500.0); // overspent

        testBudget.updateRemainingAmount();

        assertTrue("Remaining should be <= 0 when overspent",
                testBudget.getRemainingAmount() <= 0);
    }


    }

