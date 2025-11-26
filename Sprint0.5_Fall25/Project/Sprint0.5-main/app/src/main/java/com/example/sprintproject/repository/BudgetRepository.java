package com.example.sprintproject.repository;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton repository for managing Budget data access.
 * Mediates all Firestore operations for budgets.
 */
public class BudgetRepository {
    private static final String TAG = "BudgetRepository";
    private static final String ERROR_USER_NOT_AUTHENTICATED = "User not authenticated";
    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_BUDGETS = "budgets";
    private static final String ERROR_UPDATE_BUDGET = "Error updating budget: ";
    
    private static BudgetRepository instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    // Private constructor to prevent direct instantiation
    private BudgetRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        expenseRepository = ExpenseRepository.getInstance();
        userRepository = UserRepository.getInstance();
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
     * Clear Firestore cache to force fresh data fetch
     * Call this before refreshing to ensure new data is loaded
     *
     * @param callback callback to notify when operation completes
     */
    public void clearCache(OperationCallback callback) {
        android.util.Log.w(TAG, "Clearing Firestore cache...");
        db.clearPersistence()
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.i(TAG, "Cache cleared successfully");
                    if (callback != null) {
                        callback.onSuccess("Cache cleared");
                    }
                })
                .addOnFailureListener(e -> {
                    android.util.Log.w(TAG, 
                            "Failed to clear cache (might be active): " + e.getMessage());
                    // Not a critical error - continue anyway
                    if (callback != null) {
                        callback.onSuccess("Cache clear skipped");
                    }
                });
    }

    /**
     * Create a new budget
     * @param budget the budget to create
     * @param callback callback to handle success or error
     */
    public void createBudget(Budget budget, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        budget.setUserId(userId);

        // Generate a unique ID for the budget
        String budgetId = db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .document()
                .getId();

        budget.setBudgetId(budgetId);

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .document(budgetId)
                .set(budget)
                .addOnSuccessListener(aVoid -> {
                    // Increment user's total budgets created
                    userRepository.incrementBudgetsCreated(userId, 
                        new UserRepository.OperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                android.util.Log.d(TAG, "Budget count incremented");
                            }

                            @Override
                            public void onError(String error) {
                                android.util.Log.e(TAG,
                                        "Failed to increment budget count: " + error);
                            }
                        });
                    callback.onSuccess("Budget created successfully!");
                })
                .addOnFailureListener(e -> callback.onError("Error: " + e.getMessage()));
    }

    /**
     * Get all budgets for the current user, sorted by creation date
     * Tries to fetch from server first, falls back to cache if server fails
     * @param callback callback to handle budget list or error
     */
    public void getBudgetsSorted(BudgetCallback callback) {
        android.util.Log.w(TAG, "========================================");
        android.util.Log.w(TAG, "getBudgetsSorted() CALLED");
        android.util.Log.w(TAG, "========================================");
        
        if (auth.getCurrentUser() == null) {
            android.util.Log.e(TAG, "User not authenticated!");
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        android.util.Log.i(TAG, "Fetching budgets for user: " + userId);
        
        // Fetch from default source (cache then server) to avoid ANR
        // Firestore will automatically use cache and sync with server
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    android.util.Log.i(TAG, "Fetch SUCCESS");
                    processBudgetSnapshot(queryDocumentSnapshots, callback, "default");
                })
                .addOnFailureListener(error -> {
                    android.util.Log.e(TAG, "Fetch FAILED: " + error.getMessage());
                    callback.onError("Error fetching budgets: " + error.getMessage());
                });
    }

    /**
     * Helper method to process budget snapshots
     * @param queryDocumentSnapshots the snapshot from Firestore
     * @param callback the callback to invoke
     * @param source source description for logging
     */
    private void processBudgetSnapshot(
            com.google.firebase.firestore.QuerySnapshot queryDocumentSnapshots,
            BudgetCallback callback,
            String source) {
        android.util.Log.i(TAG, "Processing budgets from: " + source);
        android.util.Log.i(TAG, "Documents found: " 
                + queryDocumentSnapshots.size());
        
        List<Budget> budgets = new ArrayList<>();
        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
            try {
                Budget budget = doc.toObject(Budget.class);
                if (budget != null) {
                    budget.updateStatus();
                    budgets.add(budget);
                    android.util.Log.d(TAG, "  Parsed: " 
                            + budget.getBudgetTitle() + " [" + budget.getCategory() + "]");
                }
            } catch (Exception e) {
                android.util.Log.e(TAG, 
                        "Error parsing budget: " + e.getMessage());
            }
        }

        android.util.Log.d(TAG, 
                "Fetched " + budgets.size() + " budgets from " + source);
        android.util.Log.i(TAG, "Sorting budgets and invoking callback...");

        // Sort by createdAt in descending order (newest first)
        budgets.sort((b1, b2) -> Long.compare(b2.getCreatedAt(), b1.getCreatedAt()));

        callback.onSuccess(budgets);
    }

    /**
     * Get a specific budget by ID
     * @param budgetId the ID of the budget to retrieve
     * @param callback callback to handle budget or error
     */
    public void getBudgetById(String budgetId, SingleBudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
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
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .document(budget.getBudgetId())
                .set(budget)
                .addOnSuccessListener(aVoid -> callback.onSuccess("Budget updated successfully"))
                .addOnFailureListener(e -> callback.onError(ERROR_UPDATE_BUDGET
                        + e.getMessage()));
    }

    /**
     * Calculate budget utilization from linked expenses
     * @param budgetId the ID of the budget to calculate utilization for
     * @param callback callback to handle updated budget or error
     */
    public void calculateBudgetUtilization(String budgetId, SingleBudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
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
                                        // Check for budget warnings after successful update
                                        com.example.sprintproject.service.BudgetWarningService
                                            .getInstance().checkBudget(budget);
                                        callback.onSuccess(budget);
                                    }

                                    @Override
                                    public void onError(String error) {
                                        callback.onError(ERROR_UPDATE_BUDGET + error);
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
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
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
                        callback.onError(ERROR_UPDATE_BUDGET + error);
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
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .document(budgetId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess("Budget deleted successfully"))
                .addOnFailureListener(e -> callback.onError("Error deleting budget: "
                        + e.getMessage()));
    }

    /**
     * Add sample budgets for first-time users
     * @param callback callback to handle success or error
     */
    public void addSampleBudgets(OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        long currentTime = System.currentTimeMillis();

        // Sample Budget 1 - Food & Dining
        Budget budget1 = new Budget(
                "Monthly Food Budget",
                500.0,
                "Food & Dining",
                "monthly",
                currentTime,
                userId
        );
        budget1.setCurrentSpent(125.50);

        // Sample Budget 2 - Transportation
        Budget budget2 = new Budget(
                "Transportation Budget",
                200.0,
                "Transportation",
                "monthly",
                currentTime,
                userId
        );
        budget2.setCurrentSpent(45.00);

        // Sample Budget 3 - Entertainment
        Budget budget3 = new Budget(
                "Entertainment Budget",
                150.0,
                "Entertainment",
                "weekly",
                currentTime,
                userId
        );
        budget3.setCurrentSpent(30.00);

        // Generate IDs
        String id1 = db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BUDGETS).document().getId();
        String id2 = db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BUDGETS).document().getId();
        String id3 = db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BUDGETS).document().getId();

        budget1.setBudgetId(id1);
        budget2.setBudgetId(id2);
        budget3.setBudgetId(id3);

        // Add to Firestore
        db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BUDGETS).document(id1).set(budget1);
        db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BUDGETS).document(id2).set(budget2);
        db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BUDGETS).document(id3).set(budget3)
                .addOnSuccessListener(aVoid -> callback.onSuccess("Sample budgets added"))
                .addOnFailureListener(e -> callback.onError("Error adding sample budgets: "
                        + e.getMessage()));
    }

    /**
     * Check if user has any budgets
     * @param callback callback with result
     */
    public void hasBudgets(ExistenceCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onResult(false);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots ->
                        callback.onResult(!queryDocumentSnapshots.isEmpty()))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    /**
     * Add a real-time listener for budget changes
     * @param callback callback to handle budget updates or errors
     * @return ListenerRegistration to remove the listener when done
     */
    public ListenerRegistration addBudgetListener(BudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ERROR_USER_NOT_AUTHENTICATED);
            return null;
        }

        String userId = auth.getCurrentUser().getUid();
        android.util.Log.i(TAG, "Adding real-time listener for budgets: " + userId);

        return db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .addSnapshotListener((snapshot, error) -> 
                        handleBudgetSnapshot(snapshot, error, callback));
    }

    private void handleBudgetSnapshot(QuerySnapshot snapshot, FirebaseFirestoreException error, 
                                      BudgetCallback callback) {
        if (error != null) {
            android.util.Log.e(TAG, "Budget listener error: " + error.getMessage());
            callback.onError("Real-time update error: " + error.getMessage());
            return;
        }

        if (snapshot != null) {
            List<Budget> budgets = parseBudgetDocuments(snapshot);
            budgets.sort((b1, b2) -> Long.compare(b2.getCreatedAt(), b1.getCreatedAt()));
            android.util.Log.i(TAG, "Real-time update: " + budgets.size() + " budgets");
            callback.onSuccess(budgets);
        }
    }

    private List<Budget> parseBudgetDocuments(QuerySnapshot snapshot) {
        List<Budget> budgets = new ArrayList<>();
        for (QueryDocumentSnapshot doc : snapshot) {
            try {
                Budget budget = doc.toObject(Budget.class);
                if (budget != null) {
                    budget.setBudgetId(doc.getId());
                    budgets.add(budget);
                }
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error parsing budget: " + e.getMessage());
            }
        }
        return budgets;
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

    public interface ExistenceCallback {
        void onResult(boolean exists);
    }
}
