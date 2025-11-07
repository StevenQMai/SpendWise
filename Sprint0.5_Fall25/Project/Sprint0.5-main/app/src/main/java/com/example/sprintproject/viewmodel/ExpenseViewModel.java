package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.Expense;
import com.example.sprintproject.repository.ExpenseRepository;

import java.util.ArrayList;
import java.util.List;

public class ExpenseViewModel extends ViewModel {
    private static final String ERROR_PREFIX = "Error: ";

    private final ExpenseRepository repository;

    private final MutableLiveData<String> operationResult = new MutableLiveData<>();
    private final MutableLiveData<List<Expense>> expensesList =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public ExpenseViewModel() {
        // Use Singleton repository for data access
        repository = ExpenseRepository.getInstance();
    }

    public LiveData<String> getOperationResult() {
        return operationResult;
    }

    public LiveData<List<Expense>> getExpensesList() {
        return expensesList;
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

    private void handleListSuccess(List<Expense> expenses) {
        isLoading.setValue(false);
        expensesList.setValue(expenses);
    }

    private void handleListError(String error) {
        isLoading.setValue(false);
        operationResult.setValue(ERROR_PREFIX + error);
        expensesList.setValue(new ArrayList<>());
    }

    /**
     * Create a new expense in Firestore
     * @param expense the expense to create
     */
    public void createExpense(Expense expense) {
        isLoading.setValue(true);

        repository.createExpense(expense, new ExpenseRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                handleSuccess(message);
            }

            @Override
            public void onError(String error) {
                handleError(error);
            }
        });
    }

    /**
     * Fetch all expenses for the current user, sorted by date (descending)
     */
    public void fetchExpenses() {
        isLoading.setValue(true);

        repository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                handleListSuccess(expenses);
            }

            @Override
            public void onError(String error) {
                handleListError(error);
            }
        });
    }

    /**
     * Fetch expenses linked to a specific budget
     * @param budgetId the ID of the budget to fetch expenses for
     */
    public void fetchExpensesByBudget(String budgetId) {
        isLoading.setValue(true);

        repository.getExpensesByBudget(budgetId, new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                handleListSuccess(expenses);
            }

            @Override
            public void onError(String error) {
                handleListError(error);
            }
        });
    }

    /**
     * Get a specific expense by ID (for expense details screen)
     * @param expenseId the ID of the expense to retrieve
     * @param callback the callback to handle the result
     */
    public void getExpenseById(String expenseId, ExpenseCallback callback) {
        repository.getExpenseById(expenseId, new ExpenseRepository.SingleExpenseCallback() {
            @Override
            public void onSuccess(Expense expense) {
                callback.onSuccess(expense);
            }

            @Override
            public void onError(String error) {
                callback.onFailure(error);
            }
        });
    }

    /**
     * Pre-populate sample expenses for new users (first time only)
     */
    public void addSampleExpensesIfNeeded() {
        repository.checkExpensesExist(exists -> {
            if (!exists) {
                repository.addSampleExpenses(new ExpenseRepository.OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        // Refresh the list after adding samples
                        fetchExpenses();
                    }

                    @Override
                    public void onError(String error) {
                        operationResult.setValue("Error adding samples: " + error);
                    }
                });
            }
        });
    }

    /**
     * Delete an expense by ID
     * @param expenseId the ID of the expense to delete
     */
    public void deleteExpense(String expenseId) {
        isLoading.setValue(true);

        repository.deleteExpense(expenseId, new ExpenseRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                handleSuccess("Expense deleted successfully!");
                fetchExpenses(); // Refresh the list
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                operationResult.setValue("Error deleting expense: " + error);
            }
        });
    }

    /**
     * Update an existing expense in Firestore
     * @param expense the expense to update
     * @param callback the callback to handle the result
     */
    public void updateExpense(Expense expense, OperationCallback callback) {
        repository.updateExpense(expense, new ExpenseRepository.OperationCallback() {
            @Override
            public void onSuccess(String message) {
                callback.onSuccess();
            }

            @Override
            public void onError(String error) {
                callback.onFailure(error);
            }
        });
    }

    /**
     * Callback interface for fetching individual expense
     */
    public interface ExpenseCallback {
        void onSuccess(Expense expense);
        void onFailure(String error);
    }

    /**
     * Callback interface for update operations
     */
    public interface OperationCallback {
        void onSuccess();
        void onFailure(String error);
    }
}

