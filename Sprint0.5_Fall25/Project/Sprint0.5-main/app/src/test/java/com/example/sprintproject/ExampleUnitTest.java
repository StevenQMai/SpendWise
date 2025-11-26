package com.example.sprintproject;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.model.ChatMessage;
import com.example.sprintproject.service.CommandParser;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    private static final String TEST_DATE = "2024-10-18";
    private static final String CATEGORY_FOOD = "Food & Dining";
    private static final String TITLE_COFFEE = "Coffee";
    private static final String DESC_MORNING_COFFEE = "Morning coffee";
    private static final String CATEGORY_TRANSPORTATION = "Transportation";

    @Test
    public void additionIsCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void testEmailNullInput() {
        String result = InputValidator.validateEmailWithMessage(null);
        assertEquals("Email cannot be empty", result);
        String result2 = InputValidator.validateEmailWithMessage("");
        assertEquals("Email cannot be empty", result2);
    }

    @Test
    public void testPasswordNullInput() {
        String result = InputValidator.validatePasswordWithMessage(null);
        assertEquals("Password cannot be empty", result);
        String result2 = InputValidator.validatePasswordWithMessage("");
        assertEquals("Password cannot be empty", result2);

    }

    // Expense Validation Tests
    @Test
    public void testExpenseCreationValidExpenseReturnTrue() {
        // A valid expense with all required fields 
        Expense expense = new Expense(
                "expense123",
                TITLE_COFFEE,
                TEST_DATE,
                5.50,
                CATEGORY_FOOD,
                DESC_MORNING_COFFEE
        );

        boolean isValid = expense.isValidExpense();

        // Should return true since its a valid expense 
        assertTrue("Valid expense should return true", isValid);
    }

    @Test
    public void testExpenseAmountInvalidAmountReturnFalse() {
        // Testing an expense with 0 amount
        Expense expense = new Expense(
                "expense123",
                TITLE_COFFEE,
                TEST_DATE,
                0.0,  // Expense with amount = 0 -> should be invalid
                CATEGORY_FOOD,
                DESC_MORNING_COFFEE
        );
        boolean isValid = expense.isValidAmount();

        // Should return false since we can't make expenses where the amount is 0
        assertFalse("Expense with amount = 0 should be invalid", isValid);
    }

    /**
     * Negative amount validation tests for testing 
     * Ensures additional unit test coverage
     */
    @Test
    public void testExpenseAmountNegativeAmountReturnFalse() {
        // Arrange
        Expense expense = new Expense(
                "expense456",
                "Refund",
                TEST_DATE,
                -10.0,  // Negative amount should be invalid
                CATEGORY_FOOD,
                "Incorrect charge"
        );

        boolean isValid = expense.isValidAmount();

        assertFalse("Expense with negative amount should be invalid", isValid);
    }

    // Test that expense with empty/null title is invalid for testing 
    @Test
    public void testExpenseCreationEmptyTitleReturnFalse() {
        // Arrange - Test with null title
        Expense expenseNull = new Expense(
                "expense789",
                null,  // Null title should be invalid
                TEST_DATE,
                15.99,
                CATEGORY_TRANSPORTATION,
                "Bus fare"
        );

        Expense expenseEmpty = new Expense(
                "expense790",
                "",  
                TEST_DATE,
                15.99,
                CATEGORY_TRANSPORTATION,
                "Bus fare"
        );

        boolean isValidNull = expenseNull.isValidExpense();
        boolean isValidEmpty = expenseEmpty.isValidExpense();

        assertFalse("Expense with null title should be invalid", isValidNull);
        assertFalse("Expense with empty title should be invalid", isValidEmpty);
    }

    // Test expense priority functionality
    // Tests high priority and low priority expense categorization
    @Test
    public void testExpensePriorityFunctionality() {

        // high priority expense (priority >= 4)
        Expense highPriorityExpense = new Expense(
            "expense001",
            "Emergency Repair",
            TEST_DATE,
            250.00,
            CATEGORY_TRANSPORTATION,
            "Car breakdown repair"
        );
        highPriorityExpense.setPriority(4);
        
        assertTrue("Priority 4 should be high priority", highPriorityExpense.isHighPriority());
        assertFalse("Priority 4 should not be low priority", highPriorityExpense.isLowPriority());
        
        // low priority expense (priority <= 2)
        Expense lowPriorityExpense = new Expense(
            "expense002",
            TITLE_COFFEE,
            TEST_DATE,
            5.50,
            CATEGORY_FOOD,
            DESC_MORNING_COFFEE
        );
        lowPriorityExpense.setPriority(1);
        
        assertTrue("Priority 1 should be low priority", lowPriorityExpense.isLowPriority());
        assertFalse("Priority 1 should not be high priority", lowPriorityExpense.isHighPriority());
    }

    // Test savings circle validation functionality
    // Tests validation for group name and goal amount
    @Test
    public void testSavingsCircleValidation() {
        // empty group name
        String groupNameError = InputValidator.validateGroupName(null);
        assertEquals("Empty group name should return error", "Group name cannot be empty", groupNameError);
        
        // invalid goal amount (negative)
        String amountError = InputValidator.validateGoalAmount("-100");
        assertEquals("Negative goal amount should return error", "Goal amount must be greater than 0", amountError);
        
        // invalid goal amount (zero)
        amountError = InputValidator.validateGoalAmount("0");
        assertEquals("Zero goal amount should return error", "Goal amount must be greater than 0", amountError);
        
        // valid goal amount
        amountError = InputValidator.validateGoalAmount("5000");
        assertNull("Valid goal amount should return null", amountError);
    }

    // Chatbot Functionality Tests
    // Tests command detection logic for chatbot custom commands
    @Test
    public void testCommandParserWeeklySummaryDetection() {
        // Test various weekly summary command formats
        CommandParser.CommandType result1 = CommandParser.detectCommand("summarize my spending this week");
        assertEquals("Should detect weekly summary command", 
                CommandParser.CommandType.WEEKLY_SUMMARY, result1);
        
        CommandParser.CommandType result2 = CommandParser.detectCommand("Can you give me a summary of my weekly expenses?");
        assertEquals("Should detect weekly summary with different wording", 
                CommandParser.CommandType.WEEKLY_SUMMARY, result2);
        
        CommandParser.CommandType result3 = CommandParser.detectCommand("Show me my spending last week");
        assertEquals("Should detect weekly summary for last week", 
                CommandParser.CommandType.WEEKLY_SUMMARY, result3);
        
        // Test that non-weekly commands return different types
        CommandParser.CommandType result4 = CommandParser.detectCommand("How are my budgets doing?");
        assertEquals("Should detect budget status command", 
                CommandParser.CommandType.BUDGET_STATUS, result4);
        
        // Test general query for unrelated input
        CommandParser.CommandType result5 = CommandParser.detectCommand("What is the weather today?");
        assertEquals("Should return general query for unrelated input", 
                CommandParser.CommandType.GENERAL_QUERY, result5);
    }

    // Tests ChatMessage model creation and role validation
    @Test
    public void testChatMessageCreationAndRoleValidation() {
        String conversationId = "conv123";
        String userContent = "What is my spending summary?";
        String assistantContent = "Here is your spending summary...";
        
        // Test user message creation
        ChatMessage userMessage = new ChatMessage(conversationId, "user", userContent);
        assertEquals("User message should have correct conversation ID", 
                conversationId, userMessage.getConversationId());
        assertEquals("User message should have correct role", 
                "user", userMessage.getRole());
        assertEquals("User message should have correct content", 
                userContent, userMessage.getContent());
        assertFalse("User message should not be marked as error", 
                userMessage.isError());
        assertTrue("User message should have timestamp set", 
                userMessage.getTimestamp() > 0);
        
        // Test assistant message creation
        ChatMessage assistantMessage = new ChatMessage(conversationId, "assistant", assistantContent);
        assertEquals("Assistant message should have correct role", 
                "assistant", assistantMessage.getRole());
        assertEquals("Assistant message should have correct content", 
                assistantContent, assistantMessage.getContent());
        assertFalse("Assistant message should not be marked as error by default", 
                assistantMessage.isError());
        
        // Test error message creation
        ChatMessage errorMessage = new ChatMessage(conversationId, "assistant", "Error occurred", true);
        assertTrue("Error message should be marked as error", 
                errorMessage.isError());
        assertEquals("Error message should have correct role", 
                "assistant", errorMessage.getRole());
    }

    @Test
    public void testChatMessageTimestampIncreases() throws InterruptedException {
        ChatMessage first = new ChatMessage("c1", "user", "Hello");
        Thread.sleep(2);
        ChatMessage second = new ChatMessage("c1", "assistant", "Hi there");

        assertTrue("Second message should have later timestamp",
                second.getTimestamp() > first.getTimestamp());
    }

    @Test
    public void testCommandParserBudgetStatusVariants() {
        assertEquals(CommandParser.CommandType.BUDGET_STATUS,
                CommandParser.detectCommand("Show me my budget status"));

        assertEquals(CommandParser.CommandType.BUDGET_STATUS,
                CommandParser.detectCommand("How are my budgets doing?"));

        assertEquals(CommandParser.CommandType.BUDGET_STATUS,
                CommandParser.detectCommand("What's left in my budgets?"));
    }

    @Test
    public void testCommandParserCaseInsensitivity() {
        CommandParser.CommandType result1 = CommandParser.detectCommand("SUMMARIZE MY SPENDING THIS WEEK");
        CommandParser.CommandType result2 = CommandParser.detectCommand("Summarize My Spending This Week");

        assertEquals("Uppercase should still detect weekly summary",
                CommandParser.CommandType.WEEKLY_SUMMARY, result1);

        assertEquals("Mixed case should still detect weekly summary",
                CommandParser.CommandType.WEEKLY_SUMMARY, result2);
    }

}

