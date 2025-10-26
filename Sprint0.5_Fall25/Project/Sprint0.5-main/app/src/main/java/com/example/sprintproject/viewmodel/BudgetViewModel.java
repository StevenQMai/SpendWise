package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;

import java.util.ArrayList;
import java.util.List;

public class BudgetViewModel extends ViewModel {
    private static final String ERROR_PREFIX = "Error: ";

    private final BudgetRepository budgetRepository = BudgetRepository.getInstance();

    private final MutableLiveData<String> operationResult = new MutableLiveData<>();
    private final MutableLiveData<List<Budget>> budgetsList =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<String> getOperationResult() {
        return operationResult;
    }

    public LiveData<List<Budget>> getBudgetsList() {
        return budgetsList;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Helper methods to reduce duplication
    private void handleSuccess(String message) {
        isLoading.setValue(false);
        operationResult.setValue(message);
    }

    private void handleError(String error) {
        isLoading.setValue(false);
        operationResult.setValue(ERROR_PREFIX + error);
    }

    private void handleListSuccess(List<Budget> budgets, String successMessage) {
        isLoading.setValue(false);
        budgetsList.setValue(budgets);
        if (!budgets.isEmpty() && successMessage != null) {
            operationResult.setValue(successMessage);
        }
    }

    private void handleListError(String error) {
        isLoading.setValue(false);
        operationResult.setValue(ERROR_PREFIX + error);
        budgetsList.setValue(new ArrayList<>());
    }

    /**
     * Create a new budget in Firestore
     * @param budget the budget to create
     */
    public void createBudget(Budget budget) {
        isLoading.setValue(true);
        
        budgetRepository.createBudget(budget, new BudgetRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                handleSuccess(message);
                fetchBudgets(); // Refresh the list
            }

            @Override
            public void onError(String error) {
                handleError(error);
            }
        });
    }

    /**
     * Fetch all budgets for the current user, sorted by creation date (newest first)
     */
    public void fetchBudgets() {
        isLoading.setValue(true);
        
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                handleListSuccess(budgets, "Budgets loaded successfully");
            }

            @Override
            public void onError(String error) {
                handleListError(error);
            }
        });
    }

    /**
     * Update budget spent amount (for future use when expenses are linked)
     * @param budgetId the ID of the budget to update
     * @param amount the amount to add to current spending
     */
    public void updateBudgetSpending(String budgetId, double amount) {
        budgetRepository.getBudgetById(budgetId, new BudgetRepository.SingleBudgetCallback() {
            @Override
            public void onSuccess(Budget budget) {
                budget.updateSpentAmount(amount);
                
                budgetRepository.updateBudget(budget, new BudgetRepository.OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        // Updated successfully
                    }

                    @Override
                    public void onError(String error) {
                        operationResult.setValue(ERROR_PREFIX + error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                operationResult.setValue(ERROR_PREFIX + error);
            }
        });
    }

    /**
     * Budget Window Calculator (2-of-3): Calculate the third value from two known values
     * and update the budget
     * @param budgetId the ID of the budget to update
     * @param totalBudget the total budget amount (null if not provided)
     * @param spentToDate the spent amount (null if not provided)
     * @param remaining the remaining amount (null if not provided)
     */
    public void updateBudgetWindowValues(String budgetId, Double totalBudget,
                                          Double spentToDate, Double remaining) {
        budgetRepository.updateBudgetWindowValues(budgetId, totalBudget, spentToDate,
                new BudgetRepository.BudgetCallback() {
                    @Override
                    public void onSuccess(List<Budget> budgets) {
                        operationResult.setValue("Budget updated successfully!");
                        fetchBudgets(); // Refresh the list
                    }

                    @Override
                    public void onError(String error) {
                        operationResult.setValue(ERROR_PREFIX + error);
                    }
                });
    }

    /**
     * Link an expense to a budget by category matching
     * This enables budget utilization computation per budget
     * @param expenseCategory the category of the expense
     * @param expenseAmount the amount of the expense
     */
    public void linkExpenseByCategory(String expenseCategory, double expenseAmount) {
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                // Find budgets with matching category
                for (Budget budget : budgets) {
                    if (budget.getCategory().equals(expenseCategory) && budget.isActive()) {
                        // Update the budget's spent amount
                        budget.updateSpentAmount(expenseAmount);
                        
                        // Save updated budget
                        budgetRepository.updateBudget(budget,
                                new BudgetRepository.OperationCallback() {
                                    @Override
                                    public void onSuccess(String message) {
                                        operationResult.setValue("Budget utilization updated");
                                    }

                                    @Override
                                    public void onError(String error) {
                                        // Silent error for linking
                                    }
                                });
                    }
                }
            }

            @Override
            public void onError(String error) {
                // Silent error for linking
            }
        });
    }

    /**
     * Get a specific budget by ID (for budget details screen)
     * @param budgetId the ID of the budget to fetch
     * @param callback callback to handle success or failure
     */
    public void getBudgetById(String budgetId, BudgetCallback callback) {
        budgetRepository.getBudgetById(budgetId, new BudgetRepository.SingleBudgetCallback() {
            @Override
            public void onSuccess(Budget budget) {
                callback.onSuccess(budget);
            }

            @Override
            public void onError(String error) {
                callback.onFailure(error);
            }
        });
    }

    /**
     * Delete a budget by ID
     * @param budgetId the ID of the budget to delete
     */
    public void deleteBudget(String budgetId) {
        isLoading.setValue(true);
        
        budgetRepository.deleteBudget(budgetId, new BudgetRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                handleSuccess(message);
                fetchBudgets(); // Refresh the list
            }

            @Override
            public void onError(String error) {
                handleError(error);
            }
        });
    }

    /**
     * Callback interface for fetching individual budget
     */
    public interface BudgetCallback {
        void onSuccess(Budget budget);
        void onFailure(String error);
    }
}









