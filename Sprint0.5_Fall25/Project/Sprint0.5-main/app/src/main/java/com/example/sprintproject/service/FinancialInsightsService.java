package com.example.sprintproject.service;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.repository.BudgetRepository;
import com.example.sprintproject.repository.ExpenseRepository;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Service for processing financial data and generating insights
 * Handles custom command execution and data formatting for AI
 */
public class FinancialInsightsService {
    private static FinancialInsightsService instance;
    
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final NumberFormat currencyFormat;

    private FinancialInsightsService() {
        budgetRepository = BudgetRepository.getInstance();
        expenseRepository = ExpenseRepository.getInstance();
        currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    }

    public static synchronized FinancialInsightsService getInstance() {
        if (instance == null) {
            instance = new FinancialInsightsService();
        }
        return instance;
    }

    /**
     * Summarize weekly spending
     * @param callback Callback for result
     */
    public void summarizeWeeklySpending(InsightCallback callback) {
        expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                long oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L);
                
                Map<String, Double> categoryTotals = new HashMap<>();
                double totalSpent = 0;
                int expenseCount = 0;

                for (Expense expense : expenses) {
                    if (expense.getTimestamp() >= oneWeekAgo) {
                        String category = expense.getCategory() != null
                                ? expense.getCategory() : "Uncategorized";
                        categoryTotals.put(category,
                                categoryTotals.getOrDefault(category, 0.0)
                                + expense.getAmount());
                        totalSpent += expense.getAmount();
                        expenseCount++;
                    }
                }

                if (expenseCount == 0) {
                    callback.onSuccess("You haven't recorded any expenses in the past week.");
                    return;
                }

                StringBuilder insight = new StringBuilder();
                insight.append("This week, you spent ")
                        .append(currencyFormat.format(totalSpent))
                        .append(" across ").append(expenseCount)
                        .append(" transactions.\n\n");
                insight.append("Breakdown by category:\n");
                
                for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                    double percentage = (entry.getValue() / totalSpent) * 100;
                    insight.append("- ").append(entry.getKey()).append(": ")
                            .append(currencyFormat.format(entry.getValue()))
                            .append(" (").append(String.format("%.1f", percentage))
                            .append("%\n");
                }

                callback.onSuccess(insight.toString());
            }

            @Override
            public void onError(String error) {
                callback.onError("Failed to fetch spending data: " + error);
            }
        });
    }

    /**
     * Suggest cost-cutting opportunities
     * @param callback Callback for result
     */
    public void suggestCostCutting(InsightCallback callback) {
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
                    @Override
                    public void onSuccess(List<Expense> expenses) {
                        analyzeCostCutting(budgets, expenses, callback);
                    }

                    @Override
                    public void onError(String error) {
                        callback.onError("Failed to fetch expenses: " + error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                callback.onError("Failed to fetch budgets: " + error);
            }
        });
    }

    private void analyzeCostCutting(List<Budget> budgets, List<Expense> expenses, 
                                    InsightCallback callback) {
        StringBuilder analysis = new StringBuilder();
        analysis.append("Financial Analysis:\n\n");

        // Find budgets with high utilization
        boolean foundHighUtilization = false;
        for (Budget budget : budgets) {
            if (budget.getTotalAmount() > 0) {
                double utilization = (budget.getCurrentSpent() / budget.getTotalAmount()) * 100;
                if (utilization > 80) {
                    foundHighUtilization = true;
                    analysis.append("⚠️ ").append(budget.getBudgetTitle())
                            .append(" is at ")
                            .append(String.format("%.1f", utilization))
                            .append("% utilization (")
                            .append(currencyFormat.format(budget.getCurrentSpent()))
                            .append(" of ")
                            .append(currencyFormat.format(budget.getTotalAmount()))
                            .append(")\n");
                }
            }
        }

        if (!foundHighUtilization) {
            analysis.append("Your budgets are in good shape! ");
        }

        // Analyze recurring expenses
        Map<String, Double> categorySpending = new HashMap<>();
        for (Expense expense : expenses) {
            String category = expense.getCategory() != null
                    ? expense.getCategory() : "Uncategorized";
            categorySpending.put(category,
                    categorySpending.getOrDefault(category, 0.0) + expense.getAmount());
        }

        // Find top spending categories
        analysis.append("\n\nTop spending categories:\n");
        categorySpending.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(3)
                .forEach(entry -> analysis.append("- ").append(entry.getKey())
                        .append(": ").append(currencyFormat.format(entry.getValue()))
                        .append("\n"));

        callback.onSuccess(analysis.toString());
    }

    /**
     * Compare current month to last month
     * @param callback Callback for result
     */
    public void compareToLastMonth(InsightCallback callback) {
        expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                Calendar cal = Calendar.getInstance();
                int currentMonth = cal.get(Calendar.MONTH);
                int currentYear = cal.get(Calendar.YEAR);

                double currentMonthTotal = 0;
                double lastMonthTotal = 0;
                int currentMonthCount = 0;
                int lastMonthCount = 0;

                for (Expense expense : expenses) {
                    cal.setTimeInMillis(expense.getTimestamp());
                    int expenseMonth = cal.get(Calendar.MONTH);
                    int expenseYear = cal.get(Calendar.YEAR);

                    if (expenseYear == currentYear && expenseMonth == currentMonth) {
                        currentMonthTotal += expense.getAmount();
                        currentMonthCount++;
                    } else if ((expenseYear == currentYear && expenseMonth == currentMonth - 1)
                            || (expenseYear == currentYear - 1 && currentMonth == 0
                            && expenseMonth == 11)) {
                        lastMonthTotal += expense.getAmount();
                        lastMonthCount++;
                    }
                }

                StringBuilder comparison = new StringBuilder();
                comparison.append("Monthly Comparison:\n\n");
                comparison.append("Current Month: ")
                        .append(currencyFormat.format(currentMonthTotal))
                        .append(" (").append(currentMonthCount)
                        .append(" transactions)\n");
                comparison.append("Last Month: ")
                        .append(currencyFormat.format(lastMonthTotal))
                        .append(" (").append(lastMonthCount)
                        .append(" transactions)\n\n");

                if (lastMonthTotal > 0) {
                    double difference = currentMonthTotal - lastMonthTotal;
                    double percentChange = (difference / lastMonthTotal) * 100;
                    
                    if (difference > 0) {
                        comparison.append("You spent ")
                                .append(currencyFormat.format(difference))
                                .append(" MORE this month (")
                                .append(String.format("%.1f", percentChange))
                                .append("% increase)");
                    } else if (difference < 0) {
                        comparison.append("You spent ")
                                .append(currencyFormat.format(Math.abs(difference)))
                                .append(" LESS this month (")
                                .append(String.format("%.1f", Math.abs(percentChange)))
                                .append("% decrease) - Great job!");
                    } else {
                        comparison.append("Your spending is consistent with last month.");
                    }
                } else {
                    comparison.append("No data available for last month to compare.");
                }

                callback.onSuccess(comparison.toString());
            }

            @Override
            public void onError(String error) {
                callback.onError("Failed to fetch expense data: " + error);
            }
        });
    }

    /**
     * Get budget status overview
     * @param callback Callback for result
     */
    public void getBudgetStatus(InsightCallback callback) {
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                if (budgets.isEmpty()) {
                    callback.onSuccess("You haven't created any budgets yet. "
                            + "Set up a budget to start tracking your spending!");
                    return;
                }

                StringBuilder status = new StringBuilder();
                status.append("Budget Status Overview:\n\n");

                int onTrack = 0;
                int overBudget = 0;
                int nearLimit = 0;

                for (Budget budget : budgets) {
                    if (budget.getTotalAmount() > 0) {
                        double utilization = (budget.getCurrentSpent()
                                / budget.getTotalAmount()) * 100;
                        String emoji;
                        
                        if (utilization >= 100) {
                            emoji = "🔴";
                            overBudget++;
                        } else if (utilization >= 80) {
                            emoji = "🟡";
                            nearLimit++;
                        } else {
                            emoji = "🟢";
                            onTrack++;
                        }

                        status.append(emoji).append(" ").append(budget.getBudgetTitle())
                                .append(": ")
                                .append(currencyFormat.format(budget.getCurrentSpent()))
                                .append(" / ")
                                .append(currencyFormat.format(budget.getTotalAmount()))
                                .append(" (")
                                .append(String.format("%.1f", utilization))
                                .append("%\n");
                    }
                }

                status.append("\n").append(onTrack).append(" on track, ")
                      .append(nearLimit).append(" near limit, ")
                      .append(overBudget).append(" over budget");

                callback.onSuccess(status.toString());
            }

            @Override
            public void onError(String error) {
                callback.onError("Failed to fetch budget data: " + error);
            }
        });
    }

    // Callback interface
    public interface InsightCallback {
        void onSuccess(String insight);
        void onError(String error);
    }
}
