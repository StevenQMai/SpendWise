package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.Expense;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ExpenseViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private final MutableLiveData<String> operationResult = new MutableLiveData<>();
    private final MutableLiveData<List<Expense>> expensesList = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<String> getOperationResult() {
        return operationResult;
    }

    public LiveData<List<Expense>> getExpensesList() {
        return expensesList;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Create a new expense in Firestore
     */
    public void createExpense(Expense expense) {
        if (auth.getCurrentUser() == null) {
            operationResult.setValue("Error: User not authenticated");
            return;
        }

        isLoading.setValue(true);
        String userId = auth.getCurrentUser().getUid();
        expense.setUserId(userId);

        // Generate a unique ID for the expense
        String expenseId = db.collection("users")
                .document(userId)
                .collection("expenses")
                .document()
                .getId();

        expense.setId(expenseId);

        // Save to Firestore
        db.collection("users")
                .document(userId)
                .collection("expenses")
                .document(expenseId)
                .set(expense)
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    operationResult.setValue("Expense created successfully!");
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    operationResult.setValue("Error: " + e.getMessage());
                });
    }

    /**
     * Fetch all expenses for the current user, sorted by creation date (newest first)
     */
    public void fetchExpenses() {
        if (auth.getCurrentUser() == null) {
            operationResult.setValue("Error: User not authenticated");
            expensesList.setValue(new ArrayList<>());
            return;
        }

        isLoading.setValue(true);
        String userId = auth.getCurrentUser().getUid();

        // Fetch expenses without orderBy to avoid index requirement
        // We'll sort in memory instead
        db.collection("users")
                .document(userId)
                .collection("expenses")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    isLoading.setValue(false);

                    List<Expense> expenses = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            Expense expense = doc.toObject(Expense.class);
                            if (expense != null) {
                                expenses.add(expense);
                            }
                        } catch (Exception e) {
                            operationResult.setValue("Error parsing expense: " + e.getMessage());
                        }
                    }

                    // Sort by timestamp in descending order (newest first)
                    expenses.sort((e1, e2) -> Long.compare(e2.getTimestamp(), e1.getTimestamp()));

                    expensesList.setValue(expenses);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    operationResult.setValue("Error fetching expenses: " + e.getMessage());
                    expensesList.setValue(new ArrayList<>());
                });
    }

    /**
     * Get a specific expense by ID (for expense details screen if needed)
     */
    public void getExpenseById(String expenseId, ExpenseCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onFailure("User not authenticated");
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("expenses")
                .document(expenseId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Expense expense = documentSnapshot.toObject(Expense.class);
                        if (expense != null) {
                            callback.onSuccess(expense);
                        } else {
                            callback.onFailure("Expense not found");
                        }
                    } else {
                        callback.onFailure("Expense not found");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    /**
     * Callback interface for fetching individual expense
     */
    public interface ExpenseCallback {
        void onSuccess(Expense expense);
        void onFailure(String error);
    }
}