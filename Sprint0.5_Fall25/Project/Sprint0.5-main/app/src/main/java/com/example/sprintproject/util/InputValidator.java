package com.example.sprintproject.util;

import android.text.TextUtils;
import android.util.Patterns;

public class InputValidator {

    /**
     * Validates if the email is in correct format
     * @param email Email string to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Validates if the password meets minimum requirements
     * @param password Password string to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (isNullOrEmpty(password)) {
            return false;
        }
        return password.length() >= 6;
    }

    /**
     * Checks if a string is null, empty, or contains only whitespace
     * @param input String to check
     * @return true if null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String input) {
        return TextUtils.isEmpty(input) || input.trim().isEmpty();
    }

    /**
     * Checks if two passwords match
     * @param password First password
     * @param confirmPassword Second password to compare
     * @return true if they match, false otherwise
     */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        if (isNullOrEmpty(password) || isNullOrEmpty(confirmPassword)) {
            return false;
        }
        return password.equals(confirmPassword);
    }

    /**
     * Validates email with detailed error message
     * @param email Email to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateEmailWithMessage(String email) {
        if (isNullOrEmpty(email)) {
            return "Email cannot be empty";
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address";
        }
        return null;
    }

    /**
     * Validates password with detailed error message
     * @param password Password to validate
     * @return Error message if invalid, null if valid
     */
    public static String validatePasswordWithMessage(String password) {
        if (isNullOrEmpty(password)) {
            return "Password cannot be empty";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters";
        }
        return null;
    }
}

