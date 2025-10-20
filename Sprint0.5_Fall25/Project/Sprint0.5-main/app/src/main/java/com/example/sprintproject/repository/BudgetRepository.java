package com.example.sprintproject.repository;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton repository for managing Budget data access.
 * Mediates all Firestore operations for budgets.
 */
public class BudgetRepository {
    private static BudgetRepository instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final ExpenseRepository expenseRepository;

    // Private constructor to prevent direct instantiation
    private BudgetRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        expenseRepository = ExpenseRepository.getInstance();
    }

    /**
     * Get the singleton instance of BudgetRepository
     *
     * @return the singleton instance of BudgetRepository
     */
    public static synchronized BudgetRepository getInstance() {
        if (instance == null) {
            instance = new BudgetRepository();
        }
        return instance;
    }

    /**
     * Create a new budget
     * @param budget the budget to create
     * @param callback callback to handle success or error
     */
    public void createBudget(Budget budget, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        budget.setUserId(userId);

        // Generate a unique ID for the budget
        String budgetId = db.collection("users")
                .document(userId)
                .collection("budgets")
                .document()
                .getId();

        budget.setBudgetId(budgetId);

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budgetId)
                .set(budget)
                .addOnSuccessListener(aVoid -> callback.onSuccess("Budget created successfully!"))
                .addOnFailureListener(e -> callback.onError("Error: " + e.getMessage()));
    }

    /**
     * Get all budgets for the current user, sorted by creation date
     * @param callback callback to handle budget list or error
     */
    public void getBudgetsSorted(BudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Budget> budgets = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            Budget budget = doc.toObject(Budget.class);
                            if (budget != null) {
                                budget.updateStatus();
                                budgets.add(budget);
                            }
                        } catch (Exception e) {
                            // Log error but continue processing other budgets
                        }
                    }

                    // Sort by createdAt in descending order (newest first)
                    budgets.sort((b1, b2) -> Long.compare(b2.getCreatedAt(), b1.getCreatedAt()));

                    callback.onSuccess(budgets);
                })
                .addOnFailureListener(e -> callback.onError("Error fetching budgets: "
                        + e.getMessage()));
    }

    /**
     * Get a specific budget by ID
     * @param budgetId the ID of the budget to retrieve
     * @param callback callback to handle budget or error
     */
    public void getBudgetById(String budgetId, SingleBudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budgetId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Budget budget = documentSnapshot.toObject(Budget.class);
                        if (budget != null) {
                            budget.updateStatus();
                            callback.onSuccess(budget);
                        } else {
                            callback.onError("Budget not found");
                        }
                    } else {
                        callback.onError("Budget not found");
                    }
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /**
     * Update budget with new values
     * @param budget the budget to update
     * @param callback callback to handle success or error
     */
    public void updateBudget(Budget budget, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budget.getBudgetId())
                .set(budget)
                .addOnSuccessListener(aVoid -> callback.onSuccess("Budget updated successfully"))
                .addOnFailureListener(e -> callback.onError("Error updating budget: "
                        + e.getMessage()));
    }

    /**
     * Calculate budget utilization from linked expenses
     * @param budgetId the ID of the budget to calculate utilization for
     * @param callback callback to handle updated budget or error
     */
    public void calculateBudgetUtilization(String budgetId, SingleBudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        getBudgetById(budgetId, new SingleBudgetCallback() {
            @Override
            public void onSuccess(Budget budget) {
                // Get all expenses linked to this budget
                expenseRepository.getExpensesByBudget(budgetId,
                        new ExpenseRepository.ExpenseCallback() {
                            @Override
                            public void onSuccess(List<Expense> expenses) {
                                // Calculate total spent from linked expenses
                                double totalSpent = 0;
                                for (Expense expense : expenses) {
                                    totalSpent += expense.getAmount();
                                }

                                // Update budget with calculated values
                                budget.setCurrentSpent(totalSpent);
                                budget.setRemainingAmount(budget.getTotalAmount() - totalSpent);
                                budget.updateStatus();

                                // Save updated budget
                                updateBudget(budget, new OperationCallback() {
                                    @Override
                                    public void onSuccess(String message) {
                                        callback.onSuccess(budget);
                                    }

                                    @Override
                                    public void onError(String error) {
                                        callback.onError("Error updating budget: " + error);
                                    }
                                });
                            }

                            @Override
                            public void onError(String error) {
                                callback.onError("Error fetching expenses: " + error);
                            }
                        });
            }

            @Override
            public void onError(String error) {
                callback.onError("Error fetching budget: " + error);
            }
        });
    }

    /**
     * Update budget window calculator values
     * @param budgetId the ID of the budget to update
     * @param totalBudget the new total budget amount (null to keep current value)
     * @param spentToDate the new spent amount (null to keep current value)
     * @param callback callback to handle updated budget list or error
     */
    public void updateBudgetWindowValues(String budgetId, Double totalBudget,
            Double spentToDate, BudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        getBudgetById(budgetId, new SingleBudgetCallback() {
            @Override
            public void onSuccess(Budget budget) {
                if (totalBudget != null) {
                    budget.setTotalAmount(totalBudget);
                }
                if (spentToDate != null) {
                    budget.setCurrentSpent(spentToDate);
                }
                budget.updateStatus();

                updateBudget(budget, new OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        callback.onSuccess(List.of(budget));
                    }

                    @Override
                    public void onError(String error) {
                        callback.onError("Error updating budget: " + error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                callback.onError("Error fetching budget: " + error);
            }
        });
    }

    /**
     * Delete a budget by ID
     * @param budgetId the ID of the budget to delete
     * @param callback callback to handle success or error
     */
    public void deleteBudget(String budgetId, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budgetId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess("Budget deleted successfully"))
                .addOnFailureListener(e -> callback.onError("Error deleting budget: "
                        + e.getMessage()));
    }

    // Callback interfaces
    public interface BudgetCallback {
        void onSuccess(List<Budget> budgets);
        void onError(String error);
    }

    public interface SingleBudgetCallback {
        void onSuccess(Budget budget);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess(String message);
        void onError(String error);
    }
}
