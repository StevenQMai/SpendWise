package com.example.sprintproject.util;

import com.example.sprintproject.model.Budget;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class BudgetAdapterTest {

    private BudgetAdapter adapter;
    private BudgetAdapter.OnBudgetClickListener mockListener;

    @Before
    public void setUp() {
        mockListener = budget -> {};
        adapter = new BudgetAdapter(mockListener);
    }

    @Test
    public void testConstructorInitialization() {
        BudgetAdapter.OnBudgetClickListener testListener = budget -> {};
        BudgetAdapter testAdapter = new BudgetAdapter(testListener);
        
        assertNotNull("Adapter should be initialized", testAdapter);
        assertEquals("Initial item count should be 0", 0, testAdapter.getItemCount());
    }

    @Test
    public void testSetBudgets() {
        List<Budget> budgets = createMockBudgets(3);
        adapter.setBudgets(budgets);
        assertEquals("Item count should match budgets list size", 3, adapter.getItemCount());
    }

    @Test
    public void testGetItemCountEmptyList() {
        adapter.setBudgets(new ArrayList<>());
        assertEquals("Item count should be 0 for empty list", 0, adapter.getItemCount());
    }

    @Test
    public void testGetItemCountSingleBudget() {
        adapter.setBudgets(createMockBudgets(1));
        assertEquals("Item count should be 1 for single budget", 1, adapter.getItemCount());
    }

    @Test
    public void testGetItemCountMultipleBudgets() {
        adapter.setBudgets(createMockBudgets(5));
        assertEquals("Item count should be 5 for 5 budgets", 5, adapter.getItemCount());
    }

    @Test
    public void testSetBudgetsUpdatesCount() {
        adapter.setBudgets(createMockBudgets(2));
        assertEquals("First set should have 2 items", 2, adapter.getItemCount());
        
        adapter.setBudgets(createMockBudgets(4));
        assertEquals("Second set should have 4 items", 4, adapter.getItemCount());
        
        adapter.setBudgets(createMockBudgets(1));
        assertEquals("Third set should have 1 item", 1, adapter.getItemCount());
    }

    private List<Budget> createMockBudgets(int count) {
        List<Budget> budgets = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        
        for (int i = 0; i < count; i++) {
            Budget budget = new Budget();
            budget.setBudgetId("budget_" + i);
            budget.setBudgetTitle("Test Budget " + i);
            budget.setTotalAmount(1000.0 + (i * 100));
            budget.setCurrentSpent(100.0 + (i * 50));
            budget.setCategory("Test Category");
            budget.setFrequency("monthly");
            budget.setStartDate(currentTime);
            budget.setEndDate(currentTime + 2592000000L);
            budget.setStatus("in_progress");
            budgets.add(budget);
        }
        
        return budgets;
    }
}

