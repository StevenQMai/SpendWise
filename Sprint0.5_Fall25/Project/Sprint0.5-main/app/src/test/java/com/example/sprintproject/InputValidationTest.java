package com.example.sprintproject;

import com.example.sprintproject.util.InputValidator;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Sprint 1 requirements:
 * 1. Detection of whitespace-only, null, and empty inputs for account login and creation
 * 2. Input validation logic
 * 
 * These tests validate the app's input validation logic without UI mocking.
 */
public class InputValidationTest {

    /**
     * Helper method to validate email format
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        // Basic email validation
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Helper method to validate password
     */
    private boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        // Password must be at least 6 characters
        return password.length() >= 6;
    }

    /**
     * Helper method to validate username
     */
    private boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        // Username must contain at least one alphanumeric character
        // and not consist only of special characters
        return username.matches(".*[A-Za-z0-9].*");
    }

    /**
     * Test 1: Detect null email input
     */
    @Test
    public void testNullEmailDetection() {
        String email = null;
        assertFalse("Null email should be invalid", isValidEmail(email));
    }

    /**
     * Test 2: Detect empty email input
     */
    @Test
    public void testEmptyEmailDetection() {
        String email = "";
        assertFalse("Empty email should be invalid", isValidEmail(email));
    }

    /**
     * Test 3: Detect whitespace-only email input
     */
    @Test
    public void testWhitespaceOnlyEmailDetection() {
        String email = "   ";
        assertFalse("Whitespace-only email should be invalid", isValidEmail(email));
    }

    /**
     * Test 4: Accept valid email
     */
    @Test
    public void testValidEmailAccepted() {
        String email = "user@example.com";
        assertTrue("Valid email should be accepted", isValidEmail(email));
    }

    /**
     * Test 5: Reject invalid email format
     */
    @Test
    public void testInvalidEmailFormatRejected() {
        String email = "invalid-email";
        assertFalse("Invalid email format should be rejected", isValidEmail(email));
    }

    /**
     * Test 6: Detect null password input
     */
    @Test
    public void testNullPasswordDetection() {
        String password = null;
        assertFalse("Null password should be invalid", isValidPassword(password));
    }

    /**
     * Test 7: Detect empty password input
     */
    @Test
    public void testEmptyPasswordDetection() {
        String password = "";
        assertFalse("Empty password should be invalid", isValidPassword(password));
    }

    /**
     * Test 8: Detect whitespace-only password input
     */
    @Test
    public void testWhitespaceOnlyPasswordDetection() {
        String password = "     ";
        assertFalse("Whitespace-only password should be invalid", isValidPassword(password));
    }

    /**
     * Test 9: Reject password shorter than minimum length
     */
    @Test
    public void testShortPasswordRejected() {
        String password = "12345";
        assertFalse("Password shorter than 6 characters should be invalid", isValidPassword(password));
    }

    /**
     * Test 10: Accept valid password
     */
    @Test
    public void testValidPasswordAccepted() {
        String password = "ValidPass123"; // Test data, not a real password
        assertTrue("Valid password should be accepted", isValidPassword(password));
    }

    /**
     * Test 11: Detect null username input
     */
    @Test
    public void testNullUsernameDetection() {
        String username = null;
        assertFalse("Null username should be invalid", isValidUsername(username));
    }

    /**
     * Test 12: Detect empty username input
     */
    @Test
    public void testEmptyUsernameDetection() {
        String username = "";
        assertFalse("Empty username should be invalid", isValidUsername(username));
    }

    /**
     * Test 13: Detect whitespace-only username input
     */
    @Test
    public void testWhitespaceOnlyUsernameDetection() {
        String username = "   ";
        assertFalse("Whitespace-only username should be invalid", isValidUsername(username));
    }

    /**
     * Test 14: Accept valid username
     */
    @Test
    public void testValidUsernameAccepted() {
        String username = "JohnDoe";
        assertTrue("Valid username should be accepted", isValidUsername(username));
    }

    /**
     * Test 15: Test complete login validation with valid inputs
     */
    @Test
    public void testCompleteLoginValidation_Valid() {
        String email = "user@example.com";
        String password = "Password123";
        
        assertTrue("Valid login credentials should pass validation", 
                   isValidEmail(email) && isValidPassword(password));
    }

    /**
     * Test 16: Test complete login validation with invalid inputs
     */
    @Test
    public void testCompleteLoginValidation_Invalid() {
        String email = "";
        String password = "   ";
        
        assertFalse("Invalid login credentials should fail validation", 
                    isValidEmail(email) && isValidPassword(password));
    }

    /**
     * Test 17: Test account creation validation with all valid inputs
     */
    @Test
    public void testAccountCreationValidation_AllValid() {
        String username = "JohnDoe";
        String email = "john@example.com";
        String password = "TestPass456"; // Test data, not a real password
        
        boolean isValid = isValidUsername(username) && 
                         isValidEmail(email) && 
                         isValidPassword(password);
        
        assertTrue("All valid inputs should pass account creation validation", isValid);
    }

    /**
     * Test 18: Test account creation validation with mixed valid/invalid inputs
     */
    @Test
    public void testAccountCreationValidation_MixedInputs() {
        String username = "JohnDoe";
        String email = "invalid-email";
        String password = "TestPass789"; // Test data, not a real password
        
        boolean isValid = isValidUsername(username) && 
                         isValidEmail(email) && 
                         isValidPassword(password);
        
        assertFalse("Invalid email should fail account creation validation", isValid);
    }

    /**
     * Test 19: Reject Invalid Username
     */
    @Test
    public void testValidUsernameRejected() {
        String username = ";.;.;.;.;.;..;.";
        assertFalse("Invalid Username Should not be accepted", isValidUsername(username));
    }

    /**
     * Test 20: Test validateStartDate with null context (uses System.currentTimeMillis)
     */
    @Test
    public void testValidateStartDateWithNullContext() {
        long currentTime = System.currentTimeMillis();
        long futureDate = currentTime + (2L * 24L * 60L * 60L * 1000L); // 2 days in future
        
        String result = InputValidator.validateStartDate(futureDate, null);
        
        assertNull("Future date should be valid", result);
    }

    /**
     * Test 21: Test validateStartDate with date in the past
     */
    @Test
    public void testValidateStartDateInPast() {
        long currentTime = System.currentTimeMillis();
        long pastDate = currentTime - (2L * 24L * 60L * 60L * 1000L); // 2 days in past
        
        String result = InputValidator.validateStartDate(pastDate, null);
        
        assertNotNull("Past date should be invalid", result);
        assertTrue("Error message should mention past", 
                result.contains("past") || result.contains("cannot"));
    }

    /**
     * Test 22: Test validateStartDate with today's date
     */
    @Test
    public void testValidateStartDateToday() {
        long currentTime = System.currentTimeMillis();
        
        String result = InputValidator.validateStartDate(currentTime, null);
        
        assertNull("Today's date should be valid", result);
    }

    /**
     * Test 23: Test validateStartDate with zero timestamp
     */
    @Test
    public void testValidateStartDateZero() {
        String result = InputValidator.validateStartDate(0, null);
        
        assertNotNull("Zero timestamp should be invalid", result);
        assertTrue("Error message should mention selection", result.contains("select"));
    }

    /**
     * Test 24: Test deprecated validateStartDate method (backward compatibility)
     */
    @Test
    @SuppressWarnings("deprecation")
    public void testDeprecatedValidateStartDate() {
        long currentTime = System.currentTimeMillis();
        long futureDate = currentTime + (1L * 24L * 60L * 60L * 1000L); // 1 day in future
        
        String result = InputValidator.validateStartDate(futureDate);
        
        assertNull("Future date should be valid using deprecated method", result);
    }

    /**
     * Test 25: Test validateStartDate exactly one day in the past (edge case)
     */
    @Test
    public void testValidateStartDateEdgeCase() {
        long currentTime = System.currentTimeMillis();
        long exactlyOneDayAgo = currentTime - (24L * 60L * 60L * 1000L) - 1L;
        
        String result = InputValidator.validateStartDate(exactlyOneDayAgo, null);
        
        assertNotNull("Date more than one day ago should be invalid", result);
    }

    /**
     * Test 26: Test validateBudgetTitle with valid input
     */
    @Test
    public void testValidateBudgetTitleValid() {
        String result = InputValidator.validateBudgetTitle("Monthly Groceries");
        
        assertNull("Valid budget title should return null", result);
    }

    /**
     * Test 27: Test validateBudgetTitle with empty input
     */
    @Test
    public void testValidateBudgetTitleEmpty() {
        String result = InputValidator.validateBudgetTitle("");
        
        assertNotNull("Empty budget title should be invalid", result);
    }

    /**
     * Test 28: Test validateBudgetAmount with valid input
     */
    @Test
    public void testValidateBudgetAmountValid() {
        String result = InputValidator.validateBudgetAmount("500.50");
        
        assertNull("Valid budget amount should return null", result);
    }

    /**
     * Test 29: Test validateBudgetAmount with negative value
     */
    @Test
    public void testValidateBudgetAmountNegative() {
        String result = InputValidator.validateBudgetAmount("-100");
        
        assertNotNull("Negative budget amount should be invalid", result);
    }

    /**
     * Test 30: Test validateCategory with valid input
     */
    @Test
    public void testValidateCategoryValid() {
        String result = InputValidator.validateCategory("Food");
        
        assertNull("Valid category should return null", result);
    }

    /**
     * Test 31: Test validateCategory with placeholder
     */
    @Test
    public void testValidateCategoryPlaceholder() {
        String result = InputValidator.validateCategory("Select Category");
        
        assertNotNull("Placeholder category should be invalid", result);
    }

    /**
     * Test 32: Test validateFrequency with valid input
     */
    @Test
    public void testValidateFrequencyValid() {
        String result = InputValidator.validateFrequency("weekly");
        
        assertNull("Valid frequency should return null", result);
    }

    /**
     * Test 33: Test validateFrequency with invalid input
     */
    @Test
    public void testValidateFrequencyInvalid() {
        String result = InputValidator.validateFrequency("daily");
        
        assertNotNull("Invalid frequency should return error", result);
    }


}

