package com.example.sprintproject;

import com.example.sprintproject.model.CircleInvitation;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for CircleInvitation lifecycle and state management
 * Tests invitation creation, acceptance, decline, and status transitions
 */
public class CircleInvitationLifecycleTest {

    private CircleInvitation testInvitation;
    private static final String TEST_CIRCLE_ID = "circle123";
    private static final String TEST_CIRCLE_NAME = "Test Savings Circle";
    private static final String TEST_INVITER_EMAIL = "inviter@example.com";
    private static final String TEST_INVITEE_EMAIL = "invitee@example.com";

    @Before
    public void setUp() {
        // Create a new invitation using the full constructor
        testInvitation = new CircleInvitation(
            TEST_CIRCLE_ID,
            TEST_CIRCLE_NAME,
            TEST_INVITER_EMAIL,
            TEST_INVITEE_EMAIL
        );
    }

    /**
     * Test complete invitation lifecycle: creation -> acceptance -> status verification
     */
    @Test
    public void testInvitationLifecycle_CreationToAcceptance() {
        // Verify initial state after creation
        assertTrue("New invitation should be pending", testInvitation.isPending());
        assertEquals("Status should be pending", 
                     CircleInvitation.STATUS_PENDING, testInvitation.getStatus());
        assertEquals("Circle ID should match", TEST_CIRCLE_ID, testInvitation.getCircleId());
        assertEquals("Circle name should match", TEST_CIRCLE_NAME, testInvitation.getCircleName());
        assertEquals("Inviter email should match", 
                     TEST_INVITER_EMAIL, testInvitation.getInviterEmail());
        assertEquals("Invitee email should match", 
                     TEST_INVITEE_EMAIL, testInvitation.getInviteeEmail());
        assertTrue("Created timestamp should be set", testInvitation.getCreatedAt() > 0);
        assertEquals("Responded timestamp should be 0 initially", 
                     0L, testInvitation.getRespondedAt());
        
        // Record time before acceptance
        long beforeAcceptTime = System.currentTimeMillis();
        
        // Accept the invitation
        testInvitation.accept();
        
        // Verify acceptance state
        assertFalse("Accepted invitation should not be pending", testInvitation.isPending());
        assertEquals("Status should be accepted", 
                     CircleInvitation.STATUS_ACCEPTED, testInvitation.getStatus());
        assertTrue("Responded timestamp should be set after acceptance", 
                   testInvitation.getRespondedAt() >= beforeAcceptTime);
        assertTrue("Responded timestamp should be recent", 
                   testInvitation.getRespondedAt() <= System.currentTimeMillis());
    }

    /**
     * Test invitation lifecycle: creation -> decline -> status verification
     */
    @Test
    public void testInvitationLifecycle_CreationToDecline() {
        // Verify initial pending state
        assertTrue("Invitation should start as pending", testInvitation.isPending());
        
        // Record time before decline
        long beforeDeclineTime = System.currentTimeMillis();
        
        // Decline the invitation
        testInvitation.decline();
        
        // Verify decline state
        assertFalse("Declined invitation should not be pending", testInvitation.isPending());
        assertEquals("Status should be declined", 
                     CircleInvitation.STATUS_DECLINED, testInvitation.getStatus());
        assertTrue("Responded timestamp should be set after decline", 
                   testInvitation.getRespondedAt() >= beforeDeclineTime);
        assertTrue("Responded timestamp should be recent", 
                   testInvitation.getRespondedAt() <= System.currentTimeMillis());
    }

    /**
     * Test that invitation can be created with empty constructor
     */
    @Test
    public void testInvitationCreation_EmptyConstructor() {
        CircleInvitation emptyInvitation = new CircleInvitation();
        
        // Verify default values
        assertTrue("Empty constructor invitation should be pending", 
                   emptyInvitation.isPending());
        assertEquals("Status should be pending", 
                     CircleInvitation.STATUS_PENDING, emptyInvitation.getStatus());
        assertTrue("Created timestamp should be set", emptyInvitation.getCreatedAt() > 0);
        assertEquals("Responded timestamp should be 0", 0L, emptyInvitation.getRespondedAt());
    }

    /**
     * Test invitation status transitions and edge cases
     */
    @Test
    public void testInvitationStatusTransitions() {
        // Test initial pending state
        assertTrue("Should be pending initially", testInvitation.isPending());
        
        // Accept and verify
        testInvitation.accept();
        assertEquals("Should be accepted", 
                     CircleInvitation.STATUS_ACCEPTED, testInvitation.getStatus());
        assertFalse("Should not be pending after acceptance", testInvitation.isPending());
        
        // Create new invitation and test decline
        CircleInvitation newInvitation = new CircleInvitation(
            "circle456", "Another Circle", "user1@test.com", "user2@test.com");
        newInvitation.decline();
        assertEquals("Should be declined", 
                     CircleInvitation.STATUS_DECLINED, newInvitation.getStatus());
        assertFalse("Should not be pending after decline", newInvitation.isPending());
    }

    /**
     * Test invitation getters and setters work correctly
     */
    @Test
    public void testInvitationGettersAndSetters() {
        // Test setting invitation ID
        String testId = "invitation789";
        testInvitation.setInvitationId(testId);
        assertEquals("Invitation ID should match", testId, testInvitation.getInvitationId());
        
        // Test setting invitee ID
        String inviteeId = "user456";
        testInvitation.setInviteeId(inviteeId);
        assertEquals("Invitee ID should match", inviteeId, testInvitation.getInviteeId());
        
        // Test setting custom status
        testInvitation.setStatus(CircleInvitation.STATUS_ACCEPTED);
        assertEquals("Status should be accepted", 
                     CircleInvitation.STATUS_ACCEPTED, testInvitation.getStatus());
        
        // Test setting timestamps
        long customTime = 1234567890L;
        testInvitation.setCreatedAt(customTime);
        testInvitation.setRespondedAt(customTime + 1000);
        assertEquals("Created timestamp should match", customTime, testInvitation.getCreatedAt());
        assertEquals("Responded timestamp should match", 
                     customTime + 1000, testInvitation.getRespondedAt());
    }
}

