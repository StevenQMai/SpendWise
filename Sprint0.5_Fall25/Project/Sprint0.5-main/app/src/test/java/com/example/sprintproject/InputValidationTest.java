package com.example.sprintproject;

import com.example.sprintproject.util.InputValidator;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for input validation logic
 * Tests validation for account login, creation, and budget fields
 */
public class InputValidationTest {

    // Test data constants
    private static final String VALID_EMAIL = "user@example.com";
    private static final String INVALID_EMAIL = "invalid-email";
    @SuppressWarnings("squid:S2068") // Test constant, not a real password
    private static final String VALID_PASSWORD = "ValidPass123";
    @SuppressWarnings("squid:S2068") // Test constant, not a real password
    private static final String SHORT_PASSWORD = "12345";
    private static final String VALID_USERNAME = "JohnDoe";
    private static final String SPECIAL_CHARS_ONLY = ";.;.;.;.;.;..;.";
    private static final String WHITESPACE = "   ";
    private static final String EMPTY = "";
    
    // Time constants
    private static final long ONE_DAY_MS = 24L * 60L * 60L * 1000L;
    private static final long TWO_DAYS_MS = 2L * ONE_DAY_MS;

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidPassword(String password) {
        return password != null && !password.trim().isEmpty() && password.length() >= 6;
    }

    private boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        // Check for at least one alphanumeric character without ReDoS vulnerability
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void testEmailValidation() {
        // Test invalid cases
        assertFalse("Null email should be invalid", isValidEmail(null));
        assertFalse("Empty email should be invalid", isValidEmail(EMPTY));
        assertFalse("Whitespace-only email should be invalid", isValidEmail(WHITESPACE));
        assertFalse("Invalid email format should be rejected", isValidEmail(INVALID_EMAIL));
        
        // Test valid case
        assertTrue("Valid email should be accepted", isValidEmail(VALID_EMAIL));
    }

    @Test
    public void testPasswordValidation() {
        // Test invalid cases
        assertFalse("Null password should be invalid", isValidPassword(null));
        assertFalse("Empty password should be invalid", isValidPassword(EMPTY));
        assertFalse("Whitespace-only password should be invalid", isValidPassword(WHITESPACE));
        assertFalse("Short password should be rejected", isValidPassword(SHORT_PASSWORD));
        
        // Test valid case
        assertTrue("Valid password should be accepted", isValidPassword(VALID_PASSWORD));
    }

    @Test
    public void testUsernameValidation() {
        // Test invalid cases
        assertFalse("Null username should be invalid", isValidUsername(null));
        assertFalse("Empty username should be invalid", isValidUsername(EMPTY));
        assertFalse("Whitespace-only username should be invalid", isValidUsername(WHITESPACE));
        assertFalse("Special chars only should be invalid", isValidUsername(SPECIAL_CHARS_ONLY));
        
        // Test valid case
        assertTrue("Valid username should be accepted", isValidUsername(VALID_USERNAME));
    }

    @Test
    public void testCompleteLoginValidation() {
        // Valid login
        assertTrue("Valid credentials should pass", 
                isValidEmail(VALID_EMAIL) && isValidPassword(VALID_PASSWORD));
        
        // Invalid login
        assertFalse("Invalid credentials should fail", 
                isValidEmail(EMPTY) && isValidPassword(WHITESPACE));
    }

    @Test
    public void testAccountCreationValidation() {
        // All valid
        assertTrue("All valid inputs should pass", 
                isValidUsername(VALID_USERNAME) && isValidEmail(VALID_EMAIL) 
                && isValidPassword(VALID_PASSWORD));
        
        // Mixed invalid
        assertFalse("Invalid email should fail validation", 
                isValidUsername(VALID_USERNAME) && isValidEmail(INVALID_EMAIL) 
                && isValidPassword(VALID_PASSWORD));
    }

    @Test
    public void testValidateStartDate() {
        long currentTime = System.currentTimeMillis();
        
        // Valid cases
        assertNull("Future date should be valid", 
                InputValidator.validateStartDate(currentTime + TWO_DAYS_MS, null));
        assertNull("Current date should be valid", 
                InputValidator.validateStartDate(currentTime, null));
        
        // Invalid cases
        assertNotNull("Past date should be invalid", 
                InputValidator.validateStartDate(currentTime - TWO_DAYS_MS, null));
        assertNotNull("Zero timestamp should be invalid", 
                InputValidator.validateStartDate(0, null));
    }

    @Test
    public void testValidateBudgetFields() {
        // Budget title
        assertNull("Valid title should pass", 
                InputValidator.validateBudgetTitle("Monthly Groceries"));
        assertNotNull("Empty title should fail", 
                InputValidator.validateBudgetTitle(EMPTY));
        
        // Budget amount
        assertNull("Valid amount should pass", 
                InputValidator.validateBudgetAmount("500.50"));
        assertNotNull("Negative amount should fail", 
                InputValidator.validateBudgetAmount("-100"));
        
        // Category
        assertNull("Valid category should pass", 
                InputValidator.validateCategory("Food"));
        assertNotNull("Placeholder category should fail", 
                InputValidator.validateCategory("Select Category"));
        
        // Frequency
        assertNull("Valid frequency should pass", 
                InputValidator.validateFrequency("weekly"));
        assertNotNull("Invalid frequency should fail", 
                InputValidator.validateFrequency("daily"));
    }
}

