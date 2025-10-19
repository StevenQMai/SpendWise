package com.example.sprintproject;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sprintproject.util.InputValidator;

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
}