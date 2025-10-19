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
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void testEmail_NullInput() {
        String result = InputValidator.validateEmailWithMessage(null);
        assertEquals("Email cannot be empty", result);
        String result2 = InputValidator.validateEmailWithMessage("");
        assertEquals("Email cannot be empty", result2);
    }

    @Test
    public void testPassword_NullInput() {
        String result = InputValidator.validatePasswordWithMessage(null);
        assertEquals("Password cannot be empty", result);
        String result2 = InputValidator.validatePasswordWithMessage("");
        assertEquals("Password cannot be empty", result2);

    }

    // Expense Validation Tests
    @Test
    public void testExpenseCreation_ValidExpense_ReturnTrue() {
        // A valid expense with all required fields
        Expense expense = new Expense(
                "expense123",
                "Coffee",
                "2024-10-18",
                5.50,
                "Food & Dining",
                "Morning coffee"
        );

        boolean isValid = expense.isValidExpense();

        // Should return true since its a valid expense
        assertTrue("Valid expense should return true", isValid);
    }

    @Test
    public void testExpenseAmount_InvalidAmount_ReturnFalse() {
        // Testing an expense with 0 amount
        Expense expense = new Expense(
                "expense123",
                "Coffee",
                "2024-10-18",
                0.0,  // Expense with amount = 0 -> should be invalid
                "Food & Dining",
                "Morning coffee"
        );
        boolean isValid = expense.isValidAmount();

        // Should return false since we can't make expenses where the amount is 0
        assertFalse("Expense with amount = 0 should be invalid", isValid);
    }
}