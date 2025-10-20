package com.example.sprintproject.util;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.view.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.File;

public final class AppUtils {
    private AppUtils() {
    }

    /**
     * Logout user and restart the application
     *
     * @param activity the current activity context
     */
    public static void logoutAndRestart(Activity activity) {
        // 1) Firebase sign out (safe even if not logged in)
        try {
            FirebaseAuth.getInstance().signOut();
        } catch (Exception ignored) {
        }

        // 2) Clear caches
        deleteDir(activity.getCacheDir());
        File extCache = activity.getExternalCacheDir();
        if (extCache != null) {
            deleteDir(extCache);
        }

        // 3) Clear shared preferences by deleting xml files in shared_prefs
        try {
            File sharedPrefsDir = new File(activity.getApplicationInfo().dataDir, "shared_prefs");
            if (sharedPrefsDir.exists()) {
                File[] files = sharedPrefsDir.listFiles();
                if (files != null) {
                    for (File f : files) { // delete each preference file
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                }
            }
        } catch (Exception ignored) {
        }

        // 4) Relaunch LoginActivity with a cleared task
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            activity.finishAffinity();
        } else {
            activity.finish();
        }
    }

    private static boolean deleteDir(File dir) {
        if (dir == null) {
            return false;
        }
        if (dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteDir(child);
                }
            }
        }
        return dir.delete();
    }

    /**
     * Link an expense to budgets by category matching
     *
     * @param expense the expense to link to budgets
     */
    public static void linkExpenseToBudgets(Expense expense) {
        if (expense == null || expense.getCategory() == null) {
            return;
        }

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Find active budgets with matching category
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .whereEqualTo("category", expense.getCategory())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Budget budget = doc.toObject(Budget.class);
                        if (budget != null && budget.isActive()) {
                            // Update the budget's spent amount
                            budget.updateSpentAmount(expense.getAmount());
                            
                            // Save updated budget
                            db.collection("users")
                                    .document(userId)
                                    .collection("budgets")
                                    .document(budget.getBudgetId())
                                    .set(budget);

                            // Set budget reference in expense
                            expense.setBudgetRef(budget.getBudgetId());
                            
                            // Update expense with budget reference
                            if (expense.getId() != null) {
                                db.collection("users")
                                        .document(userId)
                                        .collection("expenses")
                                        .document(expense.getId())
                                        .set(expense);
                            }
                            
                            break; // Link to first matching active budget
                        }
                    }
                });
    }

    /**
     * Calculate budget utilization for a specific budget
     *
     * @param budgetId the ID of the budget to calculate utilization for
     * @param callback callback to handle utilization result
     */
    public static void calculateBudgetUtilization(String budgetId,
                                                   BudgetUtilizationCallback callback) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            callback.onResult(0.0, 0.0);
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Get budget details
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budgetId)
                .get()
                .addOnSuccessListener(budgetDoc -> {
                    if (budgetDoc.exists()) {
                        Budget budget = budgetDoc.toObject(Budget.class);
                        if (budget != null) {
                            double totalBudget = budget.getTotalAmount();
                            double currentSpent = budget.getCurrentSpent();
                            double utilization = totalBudget > 0
                                    ? (currentSpent / totalBudget) * 100 : 0;
                            callback.onResult(utilization, currentSpent);
                        } else {
                            callback.onResult(0.0, 0.0);
                        }
                    } else {
                        callback.onResult(0.0, 0.0);
                    }
                })
                .addOnFailureListener(e -> callback.onResult(0.0, 0.0));
    }

    /**
     * Recalculate all budget spent amounts based on existing expense budgetRef links.
     * This respects manual expense-budget links and recalculates totals from Firestore.
     *
     * @param callback callback to report progress and completion
     */
    public static void recalculateBudgetTotals(RelinkCallback callback) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // First, get all budgets and reset their spent amounts
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .get()
                .addOnSuccessListener(budgetSnapshots -> {
                    java.util.Map<String, Budget> budgetMap = new java.util.HashMap<>();
                    
                    // Reset all budget spent amounts to 0
                    for (QueryDocumentSnapshot budgetDoc : budgetSnapshots) {
                        Budget budget = budgetDoc.toObject(Budget.class);
                        if (budget != null) {
                            budget.setCurrentSpent(0.0);
                            budget.setRemainingAmount(budget.getTotalAmount());
                            budgetMap.put(budget.getBudgetId(), budget);
                        }
                    }

                    // Then get all expenses
                    db.collection("users")
                            .document(userId)
                            .collection("expenses")
                            .get()
                            .addOnSuccessListener(expenseSnapshots -> {
                                int totalExpenses = expenseSnapshots.size();
                                int[] linkedCount = {0};

                                // Process each expense and add to budget totals
                                for (QueryDocumentSnapshot expenseDoc : expenseSnapshots) {
                                    Expense expense = expenseDoc.toObject(Expense.class);
                                    if (expense != null && expense.getBudgetRef() != null 
                                            && !expense.getBudgetRef().isEmpty()) {
                                        String budgetRef = expense.getBudgetRef();
                                        Budget budget = budgetMap.get(budgetRef);
                                        
                                        if (budget != null) {
                                            // Add this expense amount to the budget
                                            double newSpent = budget.getCurrentSpent() 
                                                    + expense.getAmount();
                                            budget.setCurrentSpent(newSpent);
                                            budget.setRemainingAmount(budget.getTotalAmount() 
                                                    - newSpent);
                                            linkedCount[0]++;
                                        }
                                    }
                                }

                                // Save all updated budgets back to Firestore
                                int[] savedCount = {0};
                                int budgetsToSave = budgetMap.size();
                                
                                if (budgetsToSave == 0) {
                                    callback.onComplete(linkedCount[0], totalExpenses);
                                    return;
                                }

                                for (Budget budget : budgetMap.values()) {
                                    db.collection("users")
                                            .document(userId)
                                            .collection("budgets")
                                            .document(budget.getBudgetId())
                                            .set(budget)
                                            .addOnSuccessListener(aVoid -> {
                                                savedCount[0]++;
                                                callback.onProgress(savedCount[0], budgetsToSave);
                                                
                                                if (savedCount[0] == budgetsToSave) {
                                                    callback.onComplete(linkedCount[0], 
                                                            totalExpenses);
                                                }
                                            })
                                            .addOnFailureListener(e -> {
                                                savedCount[0]++;
                                                if (savedCount[0] == budgetsToSave) {
                                                    callback.onComplete(linkedCount[0], 
                                                            totalExpenses);
                                                }
                                            });
                                }
                            })
                            .addOnFailureListener(e ->
                                    callback.onError("Error fetching expenses: " 
                                            + e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError("Error fetching budgets: " 
                        + e.getMessage()));
    }

    /**
     * Re-link all expenses to budgets based on category matching.
     * This will reset all existing budget links and recalculate from scratch.
     *
     * @param callback callback to report progress and completion
     */
    public static void relinkAllExpensesToBudgets(RelinkCallback callback) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // First, get all budgets
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .get()
                .addOnSuccessListener(budgetSnapshots -> {
                    // Reset all budget spent amounts
                    for (QueryDocumentSnapshot budgetDoc : budgetSnapshots) {
                        Budget budget = budgetDoc.toObject(Budget.class);
                        if (budget != null) {
                            budget.setCurrentSpent(0.0);
                            budget.setRemainingAmount(budget.getTotalAmount());
                            db.collection("users")
                                    .document(userId)
                                    .collection("budgets")
                                    .document(budget.getBudgetId())
                                    .set(budget);
                        }
                    }

                    // Then get all expenses
                    db.collection("users")
                            .document(userId)
                            .collection("expenses")
                            .get()
                            .addOnSuccessListener(expenseSnapshots -> {
                                int totalExpenses = expenseSnapshots.size();
                                int[] processedCount = {0};
                                int[] linkedCount = {0};

                                if (totalExpenses == 0) {
                                    callback.onComplete(0, 0);
                                    return;
                                }

                                // Process each expense
                                for (QueryDocumentSnapshot expenseDoc : expenseSnapshots) {
                                    Expense expense = expenseDoc.toObject(Expense.class);
                                    if (expense != null) {
                                        String category = expense.getCategory();

                                        // Find active budgets with matching category
                                        db.collection("users")
                                                .document(userId)
                                                .collection("budgets")
                                                .whereEqualTo("category", category)
                                                .get()
                                                .addOnSuccessListener(matchingBudgets -> {
                                                    boolean linked = false;

                                                    for (QueryDocumentSnapshot budgetDoc
                                                            : matchingBudgets) {
                                                        Budget budget = budgetDoc.toObject(
                                                                Budget.class);
                                                        if (budget != null && budget.isActive()) {
                                                            // Link expense to this budget
                                                            expense.setBudgetRef(
                                                                    budget.getBudgetId());

                                                            // Update budget spent amount
                                                            double newSpent =
                                                                    budget.getCurrentSpent()
                                                                    + expense.getAmount();
                                                            budget.setCurrentSpent(newSpent);
                                                            budget.setRemainingAmount(
                                                                    budget.getTotalAmount()
                                                                    - newSpent);

                                                            // Save updated budget
                                                            db.collection("users")
                                                                    .document(userId)
                                                                    .collection("budgets")
                                                                    .document(
                                                                            budget.getBudgetId())
                                                                    .set(budget);

                                                            // Save updated expense
                                                            db.collection("users")
                                                                    .document(userId)
                                                                    .collection("expenses")
                                                                    .document(expense.getId())
                                                                    .set(expense);

                                                            linked = true;
                                                            linkedCount[0]++;
                                                            break;
                                                        }
                                                    }

                                                    processedCount[0]++;
                                                    callback.onProgress(processedCount[0],
                                                            totalExpenses);

                                                    if (processedCount[0] == totalExpenses) {
                                                        callback.onComplete(linkedCount[0],
                                                                totalExpenses);
                                                    }
                                                })
                                                .addOnFailureListener(e -> {
                                                    processedCount[0]++;
                                                    if (processedCount[0] == totalExpenses) {
                                                        callback.onComplete(linkedCount[0],
                                                                totalExpenses);
                                                    }
                                                });
                                    } else {
                                        processedCount[0]++;
                                        if (processedCount[0] == totalExpenses) {
                                            callback.onComplete(linkedCount[0], totalExpenses);
                                        }
                                    }
                                }
                            })
                            .addOnFailureListener(e ->
                                    callback.onError("Error fetching expenses: "
                                    + e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError("Error fetching budgets: "
                        + e.getMessage()));
    }

    public interface BudgetUtilizationCallback {
        void onResult(double utilizationPercentage, double spentAmount);
    }

    public interface RelinkCallback {
        void onProgress(int processed, int total);
        void onComplete(int linked, int total);
        void onError(String error);
    }
}
