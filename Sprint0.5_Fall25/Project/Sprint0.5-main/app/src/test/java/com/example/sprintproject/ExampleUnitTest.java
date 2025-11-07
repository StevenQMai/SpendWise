package com.example.sprintproject;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.model.Expense;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    private static final String TEST_DATE = "2024-10-18";
    private static final String CATEGORY_FOOD = "Food & Dining";

    @Test
    public void additionIsCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void testEmailNullInput() {
        String result = InputValidator.validateEmailWithMessage(null);
        assertEquals("Email cannot be empty", result);
        String result2 = InputValidator.validateEmailWithMessage("");
        assertEquals("Email cannot be empty", result2);
    }

    @Test
    public void testPasswordNullInput() {
        String result = InputValidator.validatePasswordWithMessage(null);
        assertEquals("Password cannot be empty", result);
        String result2 = InputValidator.validatePasswordWithMessage("");
        assertEquals("Password cannot be empty", result2);

    }

    // Expense Validation Tests
    @Test
    public void testExpenseCreationValidExpenseReturnTrue() {
        // A valid expense with all required fields 
        Expense expense = new Expense(
                "expense123",
                "Coffee",
                TEST_DATE,
                5.50,
                CATEGORY_FOOD,
                "Morning coffee"
        );

        boolean isValid = expense.isValidExpense();

        // Should return true since its a valid expense 
        assertTrue("Valid expense should return true", isValid);
    }

    @Test
    public void testExpenseAmountInvalidAmountReturnFalse() {
        // Testing an expense with 0 amount
        Expense expense = new Expense(
                "expense123",
                "Coffee",
                TEST_DATE,
                0.0,  // Expense with amount = 0 -> should be invalid
                CATEGORY_FOOD,
                "Morning coffee"
        );
        boolean isValid = expense.isValidAmount();

        // Should return false since we can't make expenses where the amount is 0
        assertFalse("Expense with amount = 0 should be invalid", isValid);
    }

    /**
     * Negative amount validation tests for testing 
     * Ensures additional unit test coverage
     */
    @Test
    public void testExpenseAmountNegativeAmountReturnFalse() {
        // Arrange
        Expense expense = new Expense(
                "expense456",
                "Refund",
                TEST_DATE,
                -10.0,  // Negative amount should be invalid
                CATEGORY_FOOD,
                "Incorrect charge"
        );

        boolean isValid = expense.isValidAmount();

        assertFalse("Expense with negative amount should be invalid", isValid);
    }

    /**
     * Test that expense with empty/null title is invalid for testing 
     * Ensures additional unit test coverage
     */
    @Test
    public void testExpenseCreationEmptyTitleReturnFalse() {
        // Arrange - Test with null title
        Expense expenseNull = new Expense(
                "expense789",
                null,  // Null title should be invalid
                TEST_DATE,
                15.99,
                "Transportation",
                "Bus fare"
        );

        Expense expenseEmpty = new Expense(
                "expense790",
                "",  
                TEST_DATE,
                15.99,
                "Transportation",
                "Bus fare"
        );

        boolean isValidNull = expenseNull.isValidExpense();
        boolean isValidEmpty = expenseEmpty.isValidExpense();

        assertFalse("Expense with null title should be invalid", isValidNull);
        assertFalse("Expense with empty title should be invalid", isValidEmpty);
    }
}

