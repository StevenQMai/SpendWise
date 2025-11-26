package com.example.sprintproject.util;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.repository.UserRepository;
import com.example.sprintproject.view.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class AppUtils {
    
    private static final String TAG = "AppUtils";
    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_BUDGETS = "budgets";
    private static final String COLLECTION_EXPENSES = "expenses";
    
    private AppUtils() {
    }

    /**
     * Logout user and restart the application
     *
     * @param activity the current activity context
     */
    public static void logoutAndRestart(Activity activity) {
        // 1) Reset user's theme preference in Firestore to light mode before signing out
        try {
            com.google.firebase.auth.FirebaseUser currentUser = FirebaseAuth
                    .getInstance().getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                UserRepository.getInstance().updateUserThemePreference(userId,
                        ThemeManager.PREFERENCE_LIGHT,
                        new UserRepository.OperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            android.util.Log.d(TAG,
                                    "Theme preference reset to light mode in database");
                        }
                        
                        @Override
                        public void onError(String error) {
                            // Log error but don't block logout
                            android.util.Log.w(TAG,
                                    "Error resetting theme preference in database: " + error);
                        }
                    });
            }
        } catch (Exception e) {
            // Silently ignore theme preference reset errors
            android.util.Log.w(TAG, "Theme preference reset warning: " + e.getMessage());
        }

        // 2) Firebase sign out (safe even if not logged in)
        try {
            FirebaseAuth.getInstance().signOut();
        } catch (Exception e) {
            // Silently ignore signout errors as they're not critical
            android.util.Log.w(TAG, "Signout warning: " + e.getMessage());
        }

        // 3) Clear caches
        deleteDir(activity.getCacheDir());
        File extCache = activity.getExternalCacheDir();
        if (extCache != null) {
            deleteDir(extCache);
        }

        // 4) Clear shared preferences by deleting xml files in shared_prefs
        try {
            File sharedPrefsDir = new File(activity.getApplicationInfo().dataDir, "shared_prefs");
            if (sharedPrefsDir.exists()) {
                File[] files = sharedPrefsDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        deleteFile(f);
                    }
                }
            }
        } catch (Exception e) {
            // Silently ignore shared prefs deletion errors
            android.util.Log.w(TAG, "Error clearing preferences: " + e.getMessage());
        }

        // 5) Reset theme to Light Mode after clearing preferences
        // This ensures the light mode setting persists and is applied when LoginActivity starts
        try {
            ThemeManager themeManager = ThemeManager.getInstance(activity);
            themeManager.resetToDefault();
        } catch (Exception e) {
            // Silently ignore theme reset errors
            android.util.Log.w(TAG, "Theme reset warning: " + e.getMessage());
        }

        // 6) Relaunch LoginActivity with a cleared task
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            activity.finishAffinity();
        } else {
            activity.finish();
        }
    }

    private static void deleteFile(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Files.delete(file.toPath());
            } else {
                // Using File.delete() for Android < API 26 (backwards compatibility)
                if (!file.delete()) { // NOSONAR - NIO not available before API 26
                    android.util.Log.w(TAG, "Failed to delete file: " 
                            + file.getAbsolutePath());
                }
            }
        } catch (IOException e) {
            android.util.Log.w(TAG, "Error deleting file: " + e.getMessage());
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
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Files.delete(dir.toPath());
                return true;
            } else {
                // Using File.delete() for Android < API 26 (backwards compatibility)
                boolean result = dir.delete(); // NOSONAR - NIO not available before API 26
                if (!result) {
                    android.util.Log.w(TAG, "Failed to delete directory: " 
                            + dir.getAbsolutePath());
                }
                return result;
            }
        } catch (IOException e) {
            android.util.Log.w(TAG, "Error deleting directory: " + e.getMessage());
            return false;
        }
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
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .whereEqualTo("category", expense.getCategory())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Budget budget = doc.toObject(Budget.class);
                        if (budget != null && budget.isActive()) {
                            // Update the budget's spent amount
                            budget.updateSpentAmount(expense.getAmount());
                            
                            // Save updated budget
                            db.collection(COLLECTION_USERS)
                                    .document(userId)
                                    .collection(COLLECTION_BUDGETS)
                                    .document(budget.getBudgetId())
                                    .set(budget);

                            // Set budget reference in expense
                            expense.setBudgetRef(budget.getBudgetId());
                            
                            // Update expense with budget reference
                            if (expense.getId() != null) {
                                db.collection(COLLECTION_USERS)
                                        .document(userId)
                                        .collection(COLLECTION_EXPENSES)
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
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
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
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .get()
                .addOnSuccessListener(budgetSnapshots -> 
                        processBudgetsForRecalculation(budgetSnapshots, userId, db, callback))
                .addOnFailureListener(e -> callback.onError("Error fetching budgets: " 
                        + e.getMessage()));
    }

    private static void processBudgetsForRecalculation(
            com.google.firebase.firestore.QuerySnapshot budgetSnapshots,
            String userId,
            FirebaseFirestore db,
            RelinkCallback callback) {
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
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_EXPENSES)
                .get()
                .addOnSuccessListener(expenseSnapshots -> 
                        processExpensesForRecalculation(expenseSnapshots, budgetMap, 
                                userId, db, callback))
                .addOnFailureListener(e ->
                        callback.onError("Error fetching expenses: " + e.getMessage()));
    }

    private static void processExpensesForRecalculation(
            com.google.firebase.firestore.QuerySnapshot expenseSnapshots,
            java.util.Map<String, Budget> budgetMap,
            String userId,
            FirebaseFirestore db,
            RelinkCallback callback) {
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
                    double newSpent = budget.getCurrentSpent() + expense.getAmount();
                    budget.setCurrentSpent(newSpent);
                    budget.setRemainingAmount(budget.getTotalAmount() - newSpent);
                    linkedCount[0]++;
                }
            }
        }

        // Save all updated budgets back to Firestore
        saveBudgetsAfterRecalculation(budgetMap, userId, db, linkedCount[0], 
                totalExpenses, callback);
    }

    private static void saveBudgetsAfterRecalculation(
            java.util.Map<String, Budget> budgetMap,
            String userId,
            FirebaseFirestore db,
            int linkedCount,
            int totalExpenses,
            RelinkCallback callback) {
        int[] savedCount = {0};
        int budgetsToSave = budgetMap.size();
        
        if (budgetsToSave == 0) {
            callback.onComplete(linkedCount, totalExpenses);
            return;
        }

        for (Budget budget : budgetMap.values()) {
            db.collection(COLLECTION_USERS)
                    .document(userId)
                    .collection(COLLECTION_BUDGETS)
                    .document(budget.getBudgetId())
                    .set(budget)
                    .addOnSuccessListener(aVoid -> {
                        savedCount[0]++;
                        callback.onProgress(savedCount[0], budgetsToSave);
                        
                        if (savedCount[0] == budgetsToSave) {
                            callback.onComplete(linkedCount, totalExpenses);
                        }
                    })
                    .addOnFailureListener(e -> {
                        savedCount[0]++;
                        if (savedCount[0] == budgetsToSave) {
                            callback.onComplete(linkedCount, totalExpenses);
                        }
                    });
        }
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
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .get()
                .addOnSuccessListener(budgetSnapshots -> 
                        resetBudgetsAndProcessExpenses(budgetSnapshots, userId, db, callback))
                .addOnFailureListener(e -> callback.onError("Error fetching budgets: "
                        + e.getMessage()));
    }

    private static void resetBudgetsAndProcessExpenses(
            com.google.firebase.firestore.QuerySnapshot budgetSnapshots,
            String userId,
            FirebaseFirestore db,
            RelinkCallback callback) {
        // Reset all budget spent amounts
        for (QueryDocumentSnapshot budgetDoc : budgetSnapshots) {
            Budget budget = budgetDoc.toObject(Budget.class);
            if (budget != null) {
                budget.setCurrentSpent(0.0);
                budget.setRemainingAmount(budget.getTotalAmount());
                db.collection(COLLECTION_USERS)
                        .document(userId)
                        .collection(COLLECTION_BUDGETS)
                        .document(budget.getBudgetId())
                        .set(budget);
            }
        }

        // Then get all expenses
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_EXPENSES)
                .get()
                .addOnSuccessListener(expenseSnapshots -> 
                        processExpensesForRelinking(expenseSnapshots, userId, db, callback))
                .addOnFailureListener(e ->
                        callback.onError("Error fetching expenses: " + e.getMessage()));
    }

    private static void processExpensesForRelinking(
            com.google.firebase.firestore.QuerySnapshot expenseSnapshots,
            String userId,
            FirebaseFirestore db,
            RelinkCallback callback) {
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
                linkExpenseToBudgetByCategory(expense, userId, db, processedCount, 
                        linkedCount, totalExpenses, callback);
            } else {
                processedCount[0]++;
                if (processedCount[0] == totalExpenses) {
                    callback.onComplete(linkedCount[0], totalExpenses);
                }
            }
        }
    }

    private static void linkExpenseToBudgetByCategory(
            Expense expense,
            String userId,
            FirebaseFirestore db,
            int[] processedCount,
            int[] linkedCount,
            int totalExpenses,
            RelinkCallback callback) {
        String category = expense.getCategory();

        // Find active budgets with matching category
        db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BUDGETS)
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(matchingBudgets -> {
                    boolean linked = linkToFirstActiveBudget(matchingBudgets, expense, 
                            userId, db);
                    
                    if (linked) {
                        linkedCount[0]++;
                    }
                    
                    processedCount[0]++;
                    callback.onProgress(processedCount[0], totalExpenses);

                    if (processedCount[0] == totalExpenses) {
                        callback.onComplete(linkedCount[0], totalExpenses);
                    }
                })
                .addOnFailureListener(e -> {
                    processedCount[0]++;
                    if (processedCount[0] == totalExpenses) {
                        callback.onComplete(linkedCount[0], totalExpenses);
                    }
                });
    }

    private static boolean linkToFirstActiveBudget(
            com.google.firebase.firestore.QuerySnapshot matchingBudgets,
            Expense expense,
            String userId,
            FirebaseFirestore db) {
        for (QueryDocumentSnapshot budgetDoc : matchingBudgets) {
            Budget budget = budgetDoc.toObject(Budget.class);
            if (budget != null && budget.isActive()) {
                // Link expense to this budget
                expense.setBudgetRef(budget.getBudgetId());

                // Update budget spent amount
                double newSpent = budget.getCurrentSpent() + expense.getAmount();
                budget.setCurrentSpent(newSpent);
                budget.setRemainingAmount(budget.getTotalAmount() - newSpent);

                // Save updated budget
                db.collection(COLLECTION_USERS)
                        .document(userId)
                        .collection(COLLECTION_BUDGETS)
                        .document(budget.getBudgetId())
                        .set(budget);

                // Save updated expense
                db.collection(COLLECTION_USERS)
                        .document(userId)
                        .collection(COLLECTION_EXPENSES)
                        .document(expense.getId())
                        .set(expense);

                return true;
            }
        }
        return false;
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
