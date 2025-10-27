package com.example.sprintproject.util;

import android.util.Patterns;

public class InputValidator {

    private InputValidator() {
        // Private constructor to hide implicit public one
    }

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
     * Validates if the username is valid
     * @param username Username string to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (isNullOrEmpty(username)) {
            return false;
        }
        // Username must contain at least one alphanumeric character
        // Using simple loop to avoid ReDoS vulnerability from regex backtracking
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a string is null, empty, or contains only whitespace
     * @param input String to check
     * @return true if null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String input) {
        return input == null || input.trim().isEmpty();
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

    /**
     * Validates username with detailed error message
     * @param username Username to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateUsernameWithMessage(String username) {
        if (isNullOrEmpty(username)) {
            return "Username cannot be empty";
        }
        if (!isValidUsername(username)) {
            return "Username must contain at least one letter or number";
        }
        return null;
    }

    /**
     * Validates budget title
     * @param title Budget title to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateBudgetTitle(String title) {
        if (isNullOrEmpty(title)) {
            return "Budget title cannot be empty";
        }
        if (title.length() > 50) {
            return "Budget title must be 50 characters or less";
        }
        return null;
    }

    /**
     * Validates budget amount
     * @param amountStr Amount string to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateBudgetAmount(String amountStr) {
        if (isNullOrEmpty(amountStr)) {
            return "Budget amount cannot be empty";
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                return "Budget amount must be greater than 0";
            }
            if (amount > 1000000) {
                return "Budget amount is too large";
            }
            return null;
        } catch (NumberFormatException e) {
            return "Please enter a valid number";
        }
    }

    /**
     * Validates that a category is selected
     * @param category Category to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateCategory(String category) {
        if (isNullOrEmpty(category) || category.equals("Select Category")) {
            return "Please select a category";
        }
        return null;
    }

    /**
     * Validates that a frequency is selected
     * @param frequency Frequency to validate
     * @return Error message if invalid, null if valid
     */
    public static String validateFrequency(String frequency) {
        if (isNullOrEmpty(frequency)) {
            return "Please select a frequency";
        }
        if (!frequency.equalsIgnoreCase("weekly") && !frequency.equalsIgnoreCase("monthly")) {
            return "Frequency must be Weekly or Monthly";
        }
        return null;
    }

    /**
     * Validates start date
     * @param startDate Start date in milliseconds
     * @param context Context to get DateManager instance (can be null for default behavior)
     * @return Error message if invalid, null if valid
     */
    public static String validateStartDate(long startDate, android.content.Context context) {
        if (startDate == 0) {
            return "Please select a start date";
        }

        // Get current date (custom or system)
        long currentDate;
        if (context != null) {
            currentDate = DateManager.getInstance(context).getCurrentTimeMillis();
        } else {
            currentDate = System.currentTimeMillis();
        }
        long oneDayInMillis = 24L * 60L * 60L * 1000L;

        // Allow today or future dates
        if (startDate < (currentDate - oneDayInMillis)) {
            return "Start date cannot be in the past";
        }

        return null;
    }

    /**
     * Validates start date (backward compatibility)
     * @param startDate Start date in milliseconds
     * @return Error message if invalid, null if valid
     * @deprecated Use validateStartDate(long, Context) instead for custom date support.
     *             This method will be removed in a future version.
     *             Scheduled for removal: Q2 2026
     */
    @Deprecated
    @SuppressWarnings("squid:S1133") // Scheduled for removal Q2 2026
    public static String validateStartDate(long startDate) {
        return validateStartDate(startDate, null);
    }
}
