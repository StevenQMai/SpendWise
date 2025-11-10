package com.example.sprintproject;

import com.example.sprintproject.model.AuthResult;
import com.example.sprintproject.model.User;
import org.junit.Test;
import static org.junit.Assert.*;

public class AuthResultTest {

    @Test
    public void testSuccessWithoutUser() {
        AuthResult result = new AuthResult(true, "Login successful");
        assertTrue(result.isSuccess());
        assertEquals("Login successful", result.getMessage());
        assertNull(result.getUser());
    }

    @Test
    public void testFailureWithMessage() {
        AuthResult result = new AuthResult(false, "Invalid credentials");
        assertFalse(result.isSuccess());
        assertEquals("Invalid credentials", result.getMessage());
    }

    @Test
    public void testSuccessWithUser() {
        User user = new User("user123", "test@example.com", "testuser");
        AuthResult result = new AuthResult(true, "Account created", user);
        assertTrue(result.isSuccess());
        assertEquals(user, result.getUser());
        assertEquals("user123", result.getUser().getUid());
    }
}

