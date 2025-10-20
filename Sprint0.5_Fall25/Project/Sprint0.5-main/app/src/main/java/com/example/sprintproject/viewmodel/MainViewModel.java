package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

/**
 * ViewModel for MainActivity
 * Handles aggregate total calculations:
 *  - Total spent across all categories
 *  - Remaining amount (budgets - spent)
 *  - Per-category spending totals
 */
public class MainViewModel extends ViewModel {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    // LiveData objects for UI
    private final MutableLiveData<Double> totalSpent = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> totalRemaining = new MutableLiveData<>(0.0);
    private final MutableLiveData<Map<String, Double>> categoryTotals =
            new MutableLiveData<>(new HashMap<>());

    /**
     * Get total spent across all categories
     * @return LiveData containing total spent amount
     */
    public LiveData<Double> getTotalSpent() {
        loadTotalsFromFirestore();
        return totalSpent;
    }

    public LiveData<Double> getTotalRemaining() {
        loadTotalsFromFirestore();
        return totalRemaining;
    }

    public LiveData<Map<String, Double>> getCategoryTotals() {
        loadTotalsFromFirestore();
        return categoryTotals;
    }

    /**
     * Loads user's expenses and budgets from Firestore,
     * then computes total spent and remaining.
     */
    private void loadTotalsFromFirestore() {
        if (auth.getCurrentUser() == null) {
            return;
        }
        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .collection("expenses")
                .get()
                .addOnSuccessListener(snapshot -> {
                    Map<String, Double> totalsByCategory = new HashMap<>();
                    double grandTotalSpent = 0.0;

                    for (QueryDocumentSnapshot doc : snapshot) {
                        String category = doc.getString("category");
                        Double amount = doc.getDouble("amount");

                        if (category != null && amount != null) {
                            totalsByCategory.put(category,
                                    totalsByCategory.getOrDefault(category, 0.0) + amount);
                            grandTotalSpent += amount;
                        }
                    }

                    // Post expense data
                    categoryTotals.postValue(totalsByCategory);
                    totalSpent.postValue(grandTotalSpent);

                    // After expenses are loaded, compute remaining budgets
                    calculateRemainingBudget(uid, grandTotalSpent);
                })
                .addOnFailureListener(e -> {
                    totalSpent.postValue(0.0);
                    totalRemaining.postValue(0.0);
                    categoryTotals.postValue(new HashMap<>());
                });
    }

    /**
     * Fetch budgets from Firestore and calculate total remaining.
     * @param uid the user ID to fetch budgets for
     * @param totalSpentAmount the total amount spent across all expenses
     */
    private void calculateRemainingBudget(String uid, double totalSpentAmount) {
        db.collection("users")
                .document(uid)
                .collection("budgets")
                .get()
                .addOnSuccessListener(snapshot -> {
                    double grandTotalBudget = 0.0;

                    for (QueryDocumentSnapshot doc : snapshot) {
                        Double budgetAmount = doc.getDouble("amount");
                        if (budgetAmount != null) {
                            grandTotalBudget += budgetAmount;
                        }
                    }

                    // Remaining = total budgets - total spent
                    double remaining = grandTotalBudget - totalSpentAmount;
                    if (remaining < 0) {
                        remaining = 0.0;
                    }

                    totalRemaining.postValue(remaining);
                })
                .addOnFailureListener(e -> totalRemaining.postValue(0.0));
    }
}
