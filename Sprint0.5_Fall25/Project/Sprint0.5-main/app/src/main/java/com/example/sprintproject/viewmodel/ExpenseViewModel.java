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
                                expense.setId(doc.getId());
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
     * Pre-populate sample expenses for new users (first time only)
     */
    public void addSampleExpensesIfNeeded() {
        if (auth.getCurrentUser() == null) {
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // Check if expenses already exist
        db.collection("users")
                .document(userId)
                .collection("expenses")
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Only add samples if no expenses exist
                    if (queryDocumentSnapshots.isEmpty()) {
                        addSampleExpenses(userId);
                    }
                });
    }

    private void addSampleExpenses(String userId) {
        // Sample Expense 1
        Expense expense1 = new Expense();
        expense1.setId(db.collection("users").document(userId).collection("expenses").document().getId());
        expense1.setName("Grocery Shopping");
        expense1.setAmount(85.50);
        expense1.setCategory("Food & Dining");
        expense1.setDate("2024-10-15");
        expense1.setDescription("Weekly groceries from Walmart");  // Changed from setNotes
        expense1.setCurrency("USD");
        expense1.setPaymentMethod("Credit Card");
        expense1.setUserId(userId);
        expense1.setTimestamp(System.currentTimeMillis() - 172800000); // 2 days ago

        // Sample Expense 2
        Expense expense2 = new Expense();
        expense2.setId(db.collection("users").document(userId).collection("expenses").document().getId());
        expense2.setName("Gas Station");
        expense2.setAmount(45.00);
        expense2.setCategory("Transportation");
        expense2.setDate("2024-10-16");
        expense2.setDescription("Fill up at Shell");  // Changed from setNotes
        expense2.setCurrency("USD");
        expense2.setPaymentMethod("Debit Card");
        expense2.setUserId(userId);
        expense2.setTimestamp(System.currentTimeMillis() - 86400000); // 1 day ago

        // Sample Expense 3
        Expense expense3 = new Expense();
        expense3.setId(db.collection("users").document(userId).collection("expenses").document().getId());
        expense3.setName("Coffee Shop");
        expense3.setAmount(12.75);
        expense3.setCategory("Food & Dining");
        expense3.setDate("2024-10-17");
        expense3.setDescription("Morning coffee and bagel");  // Changed from setNotes
        expense3.setCurrency("USD");
        expense3.setPaymentMethod("Cash");
        expense3.setUserId(userId);
        expense3.setTimestamp(System.currentTimeMillis()); // Today

        // Add all samples to Firestore
        db.collection("users").document(userId).collection("expenses").document(expense1.getId()).set(expense1);
        db.collection("users").document(userId).collection("expenses").document(expense2.getId()).set(expense2);
        db.collection("users").document(userId).collection("expenses").document(expense3.getId()).set(expense3)
                .addOnSuccessListener(aVoid -> {
                    // Refresh the list after adding samples
                    fetchExpenses();
                });
    }

    /**
     * Callback interface for fetching individual expense
     */
    public interface ExpenseCallback {
        void onSuccess(Expense expense);
        void onFailure(String error);
    }
}