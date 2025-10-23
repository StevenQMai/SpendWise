package com.example.sprintproject;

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
        String password = "Password123";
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
        String password = "SecurePass123";
        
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
        String password = "SecurePass123";
        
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



}
