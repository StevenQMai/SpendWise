package com.example.sprintproject;

import com.example.sprintproject.model.Expense;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Expense formatting and utility methods
 * Tests expense formatting, description truncation, and priority methods
 */
public class ExpenseFormattingTest {

    private Expense testExpense;

    @Before
    public void setUp() {
        // Create a test expense
        testExpense = new Expense(
                "expense123",
                "Test Expense",
                "2024-10-15",
                123.45,
                "Food & Dining",
                "Test description"
        );
    }

    /**
     * Test 1: getFormattedAmount formats correctly with default currency
     */
    @Test
    public void testGetFormattedAmount_DefaultCurrency() {
        testExpense.setAmount(1234.56);
        testExpense.setCurrency("USD");
        
        String formatted = testExpense.getFormattedAmount();
        
        // Should format as "USD 1,234.56"
        assertTrue("Formatted amount should contain currency", 
                   formatted.contains("USD"));
        assertTrue("Formatted amount should contain formatted number", 
                   formatted.contains("1,234.56"));
    }

    /**
     * Test 2: getFormattedAmount handles small amounts correctly
     */
    @Test
    public void testGetFormattedAmount_SmallAmount() {
        testExpense.setAmount(5.50);
        testExpense.setCurrency("USD");
        
        String formatted = testExpense.getFormattedAmount();
        
        assertEquals("Small amount should format correctly", 
                     "USD 5.50", formatted);
    }

    /**
     * Test 3: getFormattedAmount handles large amounts with commas
     */
    @Test
    public void testGetFormattedAmount_LargeAmount() {
        testExpense.setAmount(1234567.89);
        testExpense.setCurrency("USD");
        
        String formatted = testExpense.getFormattedAmount();
        
        // Should have commas for thousands
        assertTrue("Large amount should have comma separators", 
                   formatted.contains("1,234,567.89"));
    }

    /**
     * Test 4: getFormattedDate formats date correctly
     */
    @Test
    public void testGetFormattedDate_ValidDate() {
        testExpense.setDate("2024-10-15");
        
        String formatted = testExpense.getFormattedDate();
        
        // Should format as "Oct 15, 2024"
        assertTrue("Formatted date should contain month abbreviation", 
                   formatted.contains("Oct"));
        assertTrue("Formatted date should contain day", 
                   formatted.contains("15"));
        assertTrue("Formatted date should contain year", 
                   formatted.contains("2024"));
    }

    /**
     * Test 5: getFormattedDate handles invalid date gracefully
     */
    @Test
    public void testGetFormattedDate_InvalidDate() {
        testExpense.setDate("invalid-date");
        
        String formatted = testExpense.getFormattedDate();
        
        // Should return original date string if parsing fails
        assertEquals("Invalid date should return original string", 
                     "invalid-date", formatted);
    }

    /**
     * Test 6: getShortDescription truncates long descriptions
     */
    @Test
    public void testGetShortDescription_LongDescription() {
        String longDescription = "This is a very long description that exceeds " +
                                "fifty characters and should be truncated with ellipsis";
        testExpense.setDescription(longDescription);
        
        String shortDesc = testExpense.getShortDescription();
        
        // Should be truncated to 47 chars + "..."
        assertTrue("Short description should be truncated", 
                   shortDesc.length() <= 50);
        assertTrue("Short description should end with ellipsis", 
                   shortDesc.endsWith("..."));
    }

    /**
     * Test 7: getShortDescription returns full description if short
     */
    @Test
    public void testGetShortDescription_ShortDescription() {
        String shortDescription = "Short description";
        testExpense.setDescription(shortDescription);
        
        String result = testExpense.getShortDescription();
        
        assertEquals("Short description should not be truncated", 
                     shortDescription, result);
    }

    /**
     * Test 8: getShortDescription handles null description
     */
    @Test
    public void testGetShortDescription_NullDescription() {
        testExpense.setDescription(null);
        
        String result = testExpense.getShortDescription();
        
        assertNull("Null description should return null", result);
    }

    /**
     * Test 9: getAmountInCents converts correctly
     */
    @Test
    public void testGetAmountInCents_ConvertsCorrectly() {
        testExpense.setAmount(12.34);
        
        double cents = testExpense.getAmountInCents();
        
        assertEquals("Amount should convert to cents correctly", 
                     1234.0, cents, 0.01);
    }

    /**
     * Test 10: isHighPriority identifies high priority expenses
     */
    @Test
    public void testIsHighPriority_HighPriority() {
        testExpense.setPriority(4);
        assertTrue("Priority 4 should be high", testExpense.isHighPriority());
        
        testExpense.setPriority(5);
        assertTrue("Priority 5 should be high", testExpense.isHighPriority());
    }

    /**
     * Test 11: isHighPriority identifies non-high priority expenses
     */
    @Test
    public void testIsHighPriority_LowPriority() {
        testExpense.setPriority(3);
        assertFalse("Priority 3 should not be high", testExpense.isHighPriority());
        
        testExpense.setPriority(1);
        assertFalse("Priority 1 should not be high", testExpense.isHighPriority());
    }

    /**
     * Test 12: isLowPriority identifies low priority expenses
     */
    @Test
    public void testIsLowPriority_LowPriority() {
        testExpense.setPriority(1);
        assertTrue("Priority 1 should be low", testExpense.isLowPriority());
        
        testExpense.setPriority(2);
        assertTrue("Priority 2 should be low", testExpense.isLowPriority());
    }

    /**
     * Test 13: getPriorityString returns correct string
     */
    @Test
    public void testGetPriorityString_AllLevels() {
        testExpense.setPriority(1);
        assertEquals("Low", testExpense.getPriorityString());
        
        testExpense.setPriority(2);
        assertEquals("Medium-Low", testExpense.getPriorityString());
        
        testExpense.setPriority(3);
        assertEquals("Medium", testExpense.getPriorityString());
        
        testExpense.setPriority(4);
        assertEquals("High", testExpense.getPriorityString());
        
        testExpense.setPriority(5);
        assertEquals("Critical", testExpense.getPriorityString());
    }

    /**
     * Test 14: getPriorityString handles invalid priority
     */
    @Test
    public void testGetPriorityString_InvalidPriority() {
        testExpense.setPriority(99);
        
        String result = testExpense.getPriorityString();
        
        assertEquals("Invalid priority should return 'Unknown'", 
                     "Unknown", result);
    }

    /**
     * Test 15: getFormattedAmount handles null currency gracefully
     */
    @Test
    public void testGetFormattedAmount_NullCurrency() {
        testExpense.setAmount(99.99);
        testExpense.setCurrency(null);

        String formatted = testExpense.getFormattedAmount();

        assertTrue("Formatted amount should still include number even if currency is null",
                formatted.contains("99.99"));
        assertFalse("Formatted amount should not contain 'null' string",
                    formatted.toLowerCase().contains("null"));
    }


    /**
     * Test 16: getAmountInCents handles zero and rounding edge cases
     */
    @Test
    public void testGetAmountInCents_ZeroAndRounding() {
        testExpense.setAmount(0.0);
        assertEquals("Zero amount should convert to 0 cents", 
                    0.0, testExpense.getAmountInCents(), 0.01);

        testExpense.setAmount(12.345); // 12 dollars and 34.5 cents
        assertEquals("Should round correctly to nearest cent", 
                    1235.0, testExpense.getAmountInCents(), 0.01);
    }

    /**
     * Test 17: getFormattedAmount handles negative amounts correctly
     */
    @Test
    public void testGetFormattedAmount_NegativeAmount() {
        testExpense.setAmount(-25.00);
        testExpense.setCurrency("USD");

        String formatted = testExpense.getFormattedAmount();

        assertTrue("Formatted amount should include negative sign", formatted.contains("-"));
        assertTrue("Formatted amount should contain currency", formatted.contains("USD"));
        assertTrue("Formatted amount should contain formatted number", formatted.contains("25.00"));
    }

    @Test
    public void testPriorityBoundaries() {
        testExpense.setPriority(2);
        assertTrue("Priority 2 should still be low", testExpense.isLowPriority());
        assertFalse("Priority 2 should not be high", testExpense.isHighPriority());

        testExpense.setPriority(3);
        assertFalse("Priority 3 should not be low", testExpense.isLowPriority());
        assertFalse("Priority 3 should not be high", testExpense.isHighPriority());
    }

}

