package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.Budget;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused") // Methods will be used in Steps 2-5
public class BudgetViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private final MutableLiveData<String> operationResult = new MutableLiveData<>();
    private final MutableLiveData<List<Budget>> budgetsList = new MutableLiveData<>(new ArrayList<>());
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

    /**
     * Create a new budget in Firestore
     */
    public void createBudget(Budget budget) {
        if (auth.getCurrentUser() == null) {
            operationResult.setValue("Error: User not authenticated");
            return;
        }

        isLoading.setValue(true);
        String userId = auth.getCurrentUser().getUid();
        budget.setUserId(userId);

        // Generate a unique ID for the budget
        String budgetId = db.collection("users")
                .document(userId)
                .collection("budgets")
                .document()
                .getId();

        budget.setBudgetId(budgetId);

        // Save to Firestore
        db.collection("users")
                .document(userId)
                .collection("budgets")
                .document(budgetId)
                .set(budget)
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    operationResult.setValue("Budget created successfully!");
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    operationResult.setValue("Error: " + e.getMessage());
                });
    }

    /**
     * Fetch all budgets for the current user, sorted by creation date (newest first)
     */
    public void fetchBudgets() {
        if (auth.getCurrentUser() == null) {
            operationResult.setValue("Error: User not authenticated");
            return;
        }

        isLoading.setValue(true);
        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("budgets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    isLoading.setValue(false);

                    if (error != null) {
                        operationResult.setValue("Error fetching budgets: " + error.getMessage());
                        return;
                    }

                    if (value != null) {
                        List<Budget> budgets = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : value) {
                            Budget budget = doc.toObject(Budget.class);
                            budget.updateStatus(); // Update status based on current date
                            budgets.add(budget);
                        }
                        budgetsList.setValue(budgets);
                    }
                });
    }

    /**
     * Update budget spent amount (for future use when expenses are linked)
     */
    public void updateBudgetSpending(String budgetId, double amount) {
        if (auth.getCurrentUser() == null) {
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
                            budget.updateSpentAmount(amount);

                            // Update in Firestore
                            db.collection("users")
                                    .document(userId)
                                    .collection("budgets")
                                    .document(budgetId)
                                    .set(budget);
                        }
                    }
                });
    }

    /**
     * Get a specific budget by ID (for budget details screen)
     */
    public void getBudgetById(String budgetId, BudgetCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onFailure("User not authenticated");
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
                            callback.onFailure("Budget not found");
                        }
                    } else {
                        callback.onFailure("Budget not found");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    /**
     * Callback interface for fetching individual budget
     */
    public interface BudgetCallback {
        void onSuccess(Budget budget);
        void onFailure(String error);
    }
}
