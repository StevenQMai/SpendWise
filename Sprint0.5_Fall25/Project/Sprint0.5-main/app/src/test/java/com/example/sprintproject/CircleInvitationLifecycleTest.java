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
     * Comprehensive test for CircleInvitation lifecycle covering creation,
     * status transitions, acceptance, decline, and all getters/setters.
     * This test verifies the complete invitation workflow from creation
     * through various state changes.
     */
    @Test
    public void testCompleteInvitationLifecycle() {
        // Step 1: Verify initial state after creation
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
        
        // Step 2: Test acceptance workflow
        long beforeAcceptTime = System.currentTimeMillis();
        testInvitation.accept();
        assertFalse("Accepted invitation should not be pending", testInvitation.isPending());
        assertEquals("Status should be accepted", 
                     CircleInvitation.STATUS_ACCEPTED, testInvitation.getStatus());
        assertTrue("Responded timestamp should be set after acceptance", 
                   testInvitation.getRespondedAt() >= beforeAcceptTime);
        assertTrue("Responded timestamp should be recent", 
                   testInvitation.getRespondedAt() <= System.currentTimeMillis());
        
        // Step 3: Test decline workflow with new invitation
        CircleInvitation declineInvitation = new CircleInvitation(
            "circle456", "Another Circle", "user1@test.com", "user2@test.com");
        long beforeDeclineTime = System.currentTimeMillis();
        declineInvitation.decline();
        assertFalse("Declined invitation should not be pending", declineInvitation.isPending());
        assertEquals("Status should be declined", 
                     CircleInvitation.STATUS_DECLINED, declineInvitation.getStatus());
        assertTrue("Responded timestamp should be set after decline", 
                   declineInvitation.getRespondedAt() >= beforeDeclineTime);
        
        // Step 4: Test empty constructor
        CircleInvitation emptyInvitation = new CircleInvitation();
        assertTrue("Empty constructor invitation should be pending", 
                   emptyInvitation.isPending());
        assertEquals("Status should be pending", 
                     CircleInvitation.STATUS_PENDING, emptyInvitation.getStatus());
        assertTrue("Created timestamp should be set", emptyInvitation.getCreatedAt() > 0);
        assertEquals("Responded timestamp should be 0", 0L, emptyInvitation.getRespondedAt());
        
        // Step 5: Test getters and setters
        CircleInvitation settersTest = new CircleInvitation();
        String testId = "invitation789";
        settersTest.setInvitationId(testId);
        assertEquals("Invitation ID should match", testId, settersTest.getInvitationId());
        
        String inviteeId = "user456";
        settersTest.setInviteeId(inviteeId);
        assertEquals("Invitee ID should match", inviteeId, settersTest.getInviteeId());
        
        settersTest.setStatus(CircleInvitation.STATUS_ACCEPTED);
        assertEquals("Status should be accepted", 
                     CircleInvitation.STATUS_ACCEPTED, settersTest.getStatus());
        
        long customTime = 1234567890L;
        settersTest.setCreatedAt(customTime);
        settersTest.setRespondedAt(customTime + 1000);
        assertEquals("Created timestamp should match", customTime, settersTest.getCreatedAt());
        assertEquals("Responded timestamp should match", 
                     customTime + 1000, settersTest.getRespondedAt());
        
        // Step 6: Test status constant values
        assertEquals("Pending constant should match", 
                     "pending", CircleInvitation.STATUS_PENDING);
        assertEquals("Accepted constant should match", 
                     "accepted", CircleInvitation.STATUS_ACCEPTED);
        assertEquals("Declined constant should match", 
                     "declined", CircleInvitation.STATUS_DECLINED);
    }
}

