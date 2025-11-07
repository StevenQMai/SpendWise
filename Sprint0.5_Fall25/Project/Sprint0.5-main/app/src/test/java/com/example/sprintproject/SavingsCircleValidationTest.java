package com.example.sprintproject;

import com.example.sprintproject.model.CircleInvitation;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.util.InputValidator;

import org.junit.Test;

import static org.junit.Assert.*;

public class SavingsCircleValidationTest {
    
    // Test constants (SonarQube S2068: not real data)
    @SuppressWarnings("squid:S2068")
    private static final String VALID_GROUP_NAME = "Family Savings";
    
    @SuppressWarnings("squid:S2068")
    private static final String VALID_CHALLENGE = "Summer Vacation Fund";
    
    @SuppressWarnings("squid:S2068")
    private static final String VALID_FREQUENCY_WEEKLY = "weekly";
    
    @SuppressWarnings("squid:S2068")
    private static final String VALID_FREQUENCY_MONTHLY = "monthly";
    
    @SuppressWarnings("squid:S2068")
    private static final String VALID_NOTES = "Optional notes";
    
    @SuppressWarnings("squid:S2068")
    private static final String VALID_VACATION_FUND = "Vacation Fund";
    
    @SuppressWarnings("squid:S2068")
    private static final String TEST_CREATOR_ID = "creator123";
    
    @SuppressWarnings("squid:S2068")
    private static final String VALID_AMOUNT = "1000";
    
    @Test
    public void testValidGroupName() {
        assertNull(InputValidator.validateGroupName(VALID_GROUP_NAME));
    }
    
    @Test
    public void testEmptyGroupName() {
        assertNotNull(InputValidator.validateGroupName(""));
        assertNotNull(InputValidator.validateGroupName(null));
        assertNotNull(InputValidator.validateGroupName("   "));
    }
    
    @Test
    public void testGroupNameTooLong() {
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 51; i++) {
            longName.append("A");
        }
        assertNotNull(InputValidator.validateGroupName(longName.toString()));
    }
    
    @Test
    public void testValidChallengeTitle() {
        assertNull(InputValidator.validateChallengeTitle(VALID_CHALLENGE));
    }
    
    @Test
    public void testEmptyChallengeTitle() {
        assertNotNull(InputValidator.validateChallengeTitle(""));
        assertNotNull(InputValidator.validateChallengeTitle(null));
    }
    
    @Test
    public void testChallengeTitleTooLong() {
        StringBuilder longTitle = new StringBuilder();
        for (int i = 0; i < 101; i++) {
            longTitle.append("A");
        }
        assertNotNull(InputValidator.validateChallengeTitle(longTitle.toString()));
    }
    
    @Test
    public void testValidGoalAmount() {
        assertNull(InputValidator.validateGoalAmount("1000"));
        assertNull(InputValidator.validateGoalAmount("0.01"));
        assertNull(InputValidator.validateGoalAmount("999999.99"));
    }
    
    @Test
    public void testInvalidGoalAmount() {
        assertNotNull(InputValidator.validateGoalAmount("0"));
        assertNotNull(InputValidator.validateGoalAmount("-100"));
        assertNotNull(InputValidator.validateGoalAmount("abc"));
        assertNotNull(InputValidator.validateGoalAmount(""));
        assertNotNull(InputValidator.validateGoalAmount("10000001")); // Too large
    }
    
    @Test
    public void testValidFrequency() {
        assertNull(InputValidator.validateCircleFrequency(VALID_FREQUENCY_WEEKLY));
        assertNull(InputValidator.validateCircleFrequency(VALID_FREQUENCY_MONTHLY));
        assertNull(InputValidator.validateCircleFrequency("Weekly"));
        assertNull(InputValidator.validateCircleFrequency("MONTHLY"));
    }
    
    @Test
    public void testInvalidFrequency() {
        assertNotNull(InputValidator.validateCircleFrequency("daily"));
        assertNotNull(InputValidator.validateCircleFrequency(""));
        assertNotNull(InputValidator.validateCircleFrequency(null));
    }
    
    @Test
    public void testValidNotes() {
        assertNull(InputValidator.validateCircleNotes(VALID_NOTES));
        assertNull(InputValidator.validateCircleNotes("")); // Optional field
        assertNull(InputValidator.validateCircleNotes(null)); // Optional field
    }
    
    @Test
    public void testNotesTooLong() {
        StringBuilder longNotes = new StringBuilder();
        for (int i = 0; i < 501; i++) {
            longNotes.append("A");
        }
        assertNotNull(InputValidator.validateCircleNotes(longNotes.toString()));
    }
    
    @Test
    public void testValidateCircleCreationAllValid() {
        String result = InputValidator.validateCircleCreation(
            VALID_GROUP_NAME,
            VALID_VACATION_FUND,
            VALID_AMOUNT,
            VALID_FREQUENCY_MONTHLY,
            VALID_NOTES
        );
        assertNull(result);
    }
    
    @Test
    public void testValidateCircleCreationInvalidGroupName() {
        String result = InputValidator.validateCircleCreation(
            "",
            VALID_VACATION_FUND,
            VALID_AMOUNT,
            VALID_FREQUENCY_MONTHLY,
            VALID_NOTES
        );
        assertNotNull(result);
        assertTrue(result.contains("Group name"));
    }
    
    @Test
    public void testValidateCircleCreationInvalidAmount() {
        String result = InputValidator.validateCircleCreation(
            VALID_GROUP_NAME,
            VALID_VACATION_FUND,
            "0",
            VALID_FREQUENCY_MONTHLY,
            VALID_NOTES
        );
        assertNotNull(result);
    }
    
    @Test
    public void testSavingsCircleConstants() {
        // Verify constants are used (prevents magic strings)
        assertEquals("active", SavingsCircle.STATUS_ACTIVE);
        assertEquals("completed", SavingsCircle.STATUS_COMPLETED);
        assertEquals("cancelled", SavingsCircle.STATUS_CANCELLED);
        assertEquals(VALID_FREQUENCY_WEEKLY, SavingsCircle.FREQUENCY_WEEKLY);
        assertEquals(VALID_FREQUENCY_MONTHLY, SavingsCircle.FREQUENCY_MONTHLY);
    }
    
    @Test
    public void testCircleInvitationConstants() {
        assertEquals("pending", CircleInvitation.STATUS_PENDING);
        assertEquals("accepted", CircleInvitation.STATUS_ACCEPTED);
        assertEquals("declined", CircleInvitation.STATUS_DECLINED);
    }
    
    @Test
    public void testCircleCreatorCheck() {
        SavingsCircle circle = new SavingsCircle();
        circle.setCreatorId(TEST_CREATOR_ID);
        
        assertTrue(circle.isCreator(TEST_CREATOR_ID));
        assertFalse(circle.isCreator("user456"));
        assertFalse(circle.isCreator(null));
    }
    
    @Test
    public void testCircleIsActive() {
        SavingsCircle circle = new SavingsCircle();
        
        // Default should be active
        assertTrue(circle.isActive());
        
        circle.setStatus(SavingsCircle.STATUS_COMPLETED);
        assertFalse(circle.isActive());
        
        circle.setStatus(SavingsCircle.STATUS_ACTIVE);
        assertTrue(circle.isActive());
    }
    
    @Test
    public void testCircleProgressCalculationNoContributions() {
        SavingsCircle circle = new SavingsCircle();
        circle.setGoalAmount(1000.0);
        
        assertEquals(0.0, circle.calculateProgress(), 0.01);
    }
    
    @Test
    public void testCircleProgressCalculationZeroGoal() {
        SavingsCircle circle = new SavingsCircle();
        circle.setGoalAmount(0.0);
        
        assertEquals(0.0, circle.calculateProgress(), 0.01);
    }
    
    @Test
    public void testCircleTotalContributions() {
        SavingsCircle circle = new SavingsCircle();
        circle.setGoalAmount(1000.0);
        
        // Add contributions through the map
        java.util.Map<String, Double> contributions = new java.util.HashMap<>();
        contributions.put("user1", 300.0);
        contributions.put("user2", 200.0);
        circle.setMemberContributions(contributions);
        
        assertEquals(500.0, circle.calculateTotalContributions(), 0.01);
        assertEquals(50.0, circle.calculateProgress(), 0.01);
    }
    
    @Test
    public void testInvitationIsPending() {
        CircleInvitation invitation = new CircleInvitation();
        
        // Default should be pending
        assertTrue(invitation.isPending());
        
        invitation.setStatus(CircleInvitation.STATUS_ACCEPTED);
        assertFalse(invitation.isPending());
    }
    
    @Test
    public void testInvitationAccept() {
        CircleInvitation invitation = new CircleInvitation();
        long beforeTime = System.currentTimeMillis();
        
        invitation.accept();
        
        assertEquals(CircleInvitation.STATUS_ACCEPTED, invitation.getStatus());
        assertTrue(invitation.getRespondedAt() >= beforeTime);
        assertFalse(invitation.isPending());
    }
    
    @Test
    public void testInvitationDecline() {
        CircleInvitation invitation = new CircleInvitation();
        long beforeTime = System.currentTimeMillis();
        
        invitation.decline();
        
        assertEquals(CircleInvitation.STATUS_DECLINED, invitation.getStatus());
        assertTrue(invitation.getRespondedAt() >= beforeTime);
        assertFalse(invitation.isPending());
    }
    
    @Test
    public void testSavingsCircleConstructorWithCreator() {
        SavingsCircle circle = new SavingsCircle(
            "Test Group",
            TEST_CREATOR_ID,
            "creator@test.com",
            "Test Challenge",
            1000.0,
            VALID_FREQUENCY_WEEKLY,
            "Test notes"
        );
        
        assertEquals("Test Group", circle.getGroupName());
        assertEquals(TEST_CREATOR_ID, circle.getCreatorId());
        assertEquals("creator@test.com", circle.getCreatorEmail());
        assertEquals("Test Challenge", circle.getChallengeTitle());
        assertEquals(1000.0, circle.getGoalAmount(), 0.01);
        assertEquals(VALID_FREQUENCY_WEEKLY, circle.getFrequency());
        assertEquals("Test notes", circle.getNotes());
        assertEquals(SavingsCircle.STATUS_ACTIVE, circle.getStatus());
        assertTrue(circle.getMemberIds().contains(TEST_CREATOR_ID));
    }
}
