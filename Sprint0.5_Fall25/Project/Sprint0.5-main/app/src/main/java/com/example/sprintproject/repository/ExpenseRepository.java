package com.example.sprintproject.repository;

import com.example.sprintproject.constants.ErrorMessages;
import com.example.sprintproject.constants.FieldNames;
import com.example.sprintproject.constants.SuccessMessages;
import com.example.sprintproject.model.Expense;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton repository for managing Expense data access.
 * Mediates all Firestore operations for expenses.
 */
public class ExpenseRepository {
    
    private static ExpenseRepository instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final UserRepository userRepository;

    // Private constructor to prevent direct instantiation
    private ExpenseRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        userRepository = UserRepository.getInstance();
    }

    /**
     * Get the singleton instance of ExpenseRepository
     *
     * @return the singleton instance of ExpenseRepository
     */
    public static synchronized ExpenseRepository getInstance() {
        if (instance == null) {
            instance = new ExpenseRepository();
        }
        return instance;
    }

    /**
     * Fetch all expenses for the current user, sorted by date descending
     * @param callback callback to handle expense list or error
     */
    public void getExpensesSorted(ExpenseCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Expense> expenses = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            // Filter out the initialization placeholder document
                            if (FieldNames.PLACEHOLDER_DOCUMENT_ID.equals(doc.getId())) {
                                continue;
                            }
                            Expense expense = doc.toObject(Expense.class);
                            if (expense != null) {
                                expense.setId(doc.getId());
                                expenses.add(expense);
                            }
                        } catch (Exception e) {
                            // Log error but continue processing other expenses
                        }
                    }

                    // Sort by timestamp descending (newest first)
                    expenses.sort((e1, e2) -> Long.compare(e2.getTimestamp(), e1.getTimestamp()));

                    callback.onSuccess(expenses);
                })
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_FETCHING_EXPENSES + e.getMessage()));
    }

    /**
     * Get expenses linked to a specific budget
     * @param budgetId the ID of the budget to get expenses for
     * @param callback callback to handle expense list or error
     */
    public void getExpensesByBudget(String budgetId, ExpenseCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Expense> expenses = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            // Filter out the initialization placeholder document
                            if (FieldNames.PLACEHOLDER_DOCUMENT_ID.equals(doc.getId())) {
                                continue;
                            }
                            Expense expense = doc.toObject(Expense.class);
                            if (expense != null && budgetId.equals(expense.getBudgetRef())) {
                                expense.setId(doc.getId());
                                expenses.add(expense);
                            }
                        } catch (Exception e) {
                            // Log error but continue
                        }
                    }

                    // Sort by timestamp descending
                    expenses.sort((e1, e2) -> Long.compare(e2.getTimestamp(), e1.getTimestamp()));

                    callback.onSuccess(expenses);
                })
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_FETCHING_BUDGET_EXPENSES
                                + e.getMessage()));
    }

    /**
     * Get a specific expense by ID
     * @param expenseId the ID of the expense to retrieve
     * @param callback callback to handle expense or error
     */
    public void getExpenseById(String expenseId, SingleExpenseCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(expenseId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Expense expense = documentSnapshot.toObject(Expense.class);
                        if (expense != null) {
                            expense.setId(documentSnapshot.getId());
                            callback.onSuccess(expense);
                        } else {
                            callback.onError(ErrorMessages.ERROR_EXPENSE_NOT_FOUND);
                        }
                    } else {
                        callback.onError(ErrorMessages.ERROR_EXPENSE_NOT_FOUND);
                    }
                })
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_FETCHING_EXPENSE + e.getMessage()));
    }

    /**
     * Create a new expense
     * @param expense the expense to create
     * @param callback callback to handle success or error
     */
    public void createExpense(Expense expense, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        expense.setUserId(userId);

        // Generate unique ID
        String expenseId = db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document()
                .getId();

        expense.setId(expenseId);

        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(expenseId)
                .set(expense)
                .addOnSuccessListener(aVoid -> {
                    // Increment user's total expenses logged
                    userRepository.incrementExpensesLogged(userId, 
                        new UserRepository.OperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                // Expense count incremented successfully
                            }

                            @Override
                            public void onError(String error) {
                                // Failed to increment, but expense was created
                            }
                        });
                    recalculateAffectedBudgets(expense, userId);
                    callback.onSuccess(SuccessMessages.SUCCESS_EXPENSE_CREATED);
                })
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_CREATING_EXPENSE + e.getMessage()));
    }

    /**
     * Update an existing expense
     * @param expense the expense to update
     * @param callback callback to handle success or error
     */
    public void updateExpense(Expense expense, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // Use set with merge to ensure all fields including budgetRef are saved
        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(expense.getId())
                .get()
                .addOnSuccessListener(oldExpenseDoc -> {
                    String oldBudgetRef = null;
                    if (oldExpenseDoc.exists()) {
                        Expense oldExpense = oldExpenseDoc.toObject(Expense.class);
                        if (oldExpense != null) {
                            oldBudgetRef = oldExpense.getBudgetRef();
                        }
                    }
                    final String finalOldBudgetRef = oldBudgetRef;
                    
                    db.collection(FieldNames.COLLECTION_USERS)
                            .document(userId)
                            .collection(FieldNames.COLLECTION_EXPENSES)
                            .document(expense.getId())
                            .set(expense, SetOptions.merge())
                            .addOnSuccessListener(aVoid -> {
                                recalculateAffectedBudgets(expense, userId);
                                if (finalOldBudgetRef != null
                                    && !finalOldBudgetRef.equals(expense.getBudgetRef())) {
                                    recalculateBudget(finalOldBudgetRef);
                                }
                                callback.onSuccess(SuccessMessages.SUCCESS_EXPENSE_UPDATED);
                            })
                            .addOnFailureListener(e ->
                                    callback.onError(ErrorMessages.ERROR_UPDATING_EXPENSE
                                            + e.getMessage()));
                })
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_FETCHING_EXPENSE
                                + e.getMessage()));
    }

    /**
     * Delete an expense by ID
     * @param expenseId the ID of the expense to delete
     * @param callback callback to handle success or error
     */
    public void deleteExpense(String expenseId, OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(expenseId)
                .get()
                .addOnSuccessListener(expenseDoc -> {
                    String budgetRef = null;
                    if (expenseDoc.exists()) {
                        Expense expense = expenseDoc.toObject(Expense.class);
                        if (expense != null) {
                            budgetRef = expense.getBudgetRef();
                        }
                    }
                    final String finalBudgetRef = budgetRef;
                    
                    db.collection(FieldNames.COLLECTION_USERS)
                            .document(userId)
                            .collection(FieldNames.COLLECTION_EXPENSES)
                            .document(expenseId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                if (finalBudgetRef != null) {
                                    recalculateBudget(finalBudgetRef);
                                }
                                callback.onSuccess(SuccessMessages.SUCCESS_EXPENSE_DELETED);
                            })
                            .addOnFailureListener(e ->
                                    callback.onError(ErrorMessages.ERROR_DELETING_EXPENSE
                                            + e.getMessage()));
                })
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_FETCHING_EXPENSE
                                + e.getMessage()));
    }

    /**
     * Check if expenses exist for the current user
     * @param callback callback to handle existence result
     */
    public void checkExpensesExist(ExistenceCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onResult(false);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .whereNotEqualTo("name", FieldNames.PLACEHOLDER_NAME)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> 
                    callback.onResult(!queryDocumentSnapshots.isEmpty()))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    /**
     * Add sample expenses (for seeding)
     * @param callback callback to handle success or error
     */
    public void addSampleExpenses(OperationCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        // Sample Expense 1
        Expense expense1 = new Expense();
        expense1.setId(db.collection(FieldNames.COLLECTION_USERS).document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES).document().getId());
        expense1.setName("Grocery Shopping");
        expense1.setAmount(85.50);
        expense1.setCategory("Food & Dining");
        expense1.setDate("2024-10-15");
        expense1.setDescription("Weekly groceries from Walmart");
        expense1.setCurrency("USD");
        expense1.setPaymentMethod("Credit Card");
        expense1.setUserId(userId);
        expense1.setTimestamp(System.currentTimeMillis() - 172800000); // 2 days ago

        // Sample Expense 2
        Expense expense2 = new Expense();
        expense2.setId(db.collection(FieldNames.COLLECTION_USERS).document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES).document().getId());
        expense2.setName("Gas Station");
        expense2.setAmount(45.00);
        expense2.setCategory("Transportation");
        expense2.setDate("2024-10-16");
        expense2.setDescription("Fill up at Shell");
        expense2.setCurrency("USD");
        expense2.setPaymentMethod("Debit Card");
        expense2.setUserId(userId);
        expense2.setTimestamp(System.currentTimeMillis() - 86400000); // 1 day ago

        // Add to Firestore
        db.collection(FieldNames.COLLECTION_USERS).document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(expense1.getId()).set(expense1);
        db.collection(FieldNames.COLLECTION_USERS).document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(expense2.getId()).set(expense2)
                .addOnSuccessListener(aVoid ->
                        callback.onSuccess(SuccessMessages.SUCCESS_SAMPLES_ADDED))
                .addOnFailureListener(e ->
                        callback.onError(ErrorMessages.ERROR_ADDING_SAMPLES
                                + e.getMessage()));
    }

    /**
     * Add a real-time listener for expense changes
     * @param callback callback to handle expense updates or errors
     * @return ListenerRegistration to remove the listener when done
     */
    public ListenerRegistration addExpenseListener(ExpenseCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError(ErrorMessages.ERROR_USER_NOT_AUTHENTICATED);
            return null;
        }

        String userId = auth.getCurrentUser().getUid();

        return db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .whereNotEqualTo("name", FieldNames.PLACEHOLDER_NAME)
                .addSnapshotListener((snapshot, error) -> 
                        handleExpenseSnapshot(snapshot, error, callback));
    }

    private void handleExpenseSnapshot(QuerySnapshot snapshot, FirebaseFirestoreException error,
                                       ExpenseCallback callback) {
        if (error != null) {
            callback.onError(ErrorMessages.ERROR_REALTIME_UPDATE + error.getMessage());
            return;
        }

        if (snapshot != null) {
            List<Expense> expenses = parseExpenseDocuments(snapshot);
            expenses.sort((e1, e2) -> Long.compare(e2.getTimestamp(), e1.getTimestamp()));
            callback.onSuccess(expenses);
        }
    }

    private List<Expense> parseExpenseDocuments(QuerySnapshot snapshot) {
        List<Expense> expenses = new ArrayList<>();
        for (QueryDocumentSnapshot doc : snapshot) {
            try {
                // Filter out the initialization placeholder document
                if (FieldNames.PLACEHOLDER_DOCUMENT_ID.equals(doc.getId())) {
                    continue;
                }
                Expense expense = doc.toObject(Expense.class);
                if (expense != null) {
                    expense.setId(doc.getId());
                    expenses.add(expense);
                }
            } catch (Exception e) {
                // Log error but continue processing other expenses
            }
        }
        return expenses;
    }

    private void recalculateAffectedBudgets(Expense expense, String userId) {
        if (expense.getBudgetRef() != null && !expense.getBudgetRef().isEmpty()) {
            recalculateBudget(expense.getBudgetRef());
        } else if (expense.getCategory() != null) {
            linkExpenseToBudgetAndRecalculate(expense, userId);
        }
    }
    
    private void linkExpenseToBudgetAndRecalculate(Expense expense, String userId) {
        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_BUDGETS)
                .whereEqualTo("category", expense.getCategory())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        com.example.sprintproject.model.Budget budget =
                            doc.toObject(com.example.sprintproject.model.Budget.class);
                        if (budget != null && budget.isActive()) {
                            String budgetId = doc.getId();
                            expense.setBudgetRef(budgetId);
                            
                            db.collection(FieldNames.COLLECTION_USERS)
                                    .document(userId)
                                    .collection(FieldNames.COLLECTION_EXPENSES)
                                    .document(expense.getId())
                                    .update("budgetRef", budgetId)
                                    .addOnSuccessListener(aVoid -> 
                                        recalculateBudget(budgetId));
                            
                            break;
                        }
                    }
                });
    }
    
    private void recalculateBudget(String budgetId) {
        BudgetRepository budgetRepo = BudgetRepository.getInstance();
        budgetRepo.calculateBudgetUtilization(budgetId,
            new BudgetRepository.SingleBudgetCallback() {
                @Override
                public void onSuccess(com.example.sprintproject.model.Budget budget) {
                    // Budget recalculated successfully - check for warnings
                    com.example.sprintproject.service.BudgetWarningService.getInstance()
                            .checkBudget(budget);
                }
                
                @Override
                public void onError(String error) {
                    // Silently fail - not critical for expense operations
                }
            });
    }
    
    /**
     * Initialize the expenses collection for a new user by creating a placeholder document
     * This ensures the collection exists in Firestore and is visible in the Firebase console
     * @param userId the user ID to initialize expenses collection for
     * @param callback callback to handle success or error
     */
    public void initializeExpensesCollection(String userId, OperationCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError(ErrorMessages.ERROR_USER_ID_NULL_OR_EMPTY);
            return;
        }

        // Create a minimal placeholder expense document
        // Using a special document ID that can be easily identified
        String placeholderId = FieldNames.PLACEHOLDER_DOCUMENT_ID;
        
        // Create a minimal expense object as placeholder
        Expense placeholder = new Expense();
        placeholder.setId(placeholderId);
        placeholder.setName(FieldNames.PLACEHOLDER_NAME);
        placeholder.setAmount(0.0);
        placeholder.setCategory("_system");
        placeholder.setDate("1970-01-01");
        placeholder.setDescription("Collection initialization placeholder");
        placeholder.setUserId(userId);
        placeholder.setTimestamp(0L); // Use epoch time as marker

        // Set the placeholder document
        db.collection(FieldNames.COLLECTION_USERS)
                .document(userId)
                .collection(FieldNames.COLLECTION_EXPENSES)
                .document(placeholderId)
                .set(placeholder)
                .addOnSuccessListener(aVoid ->
                    callback.onSuccess(SuccessMessages.SUCCESS_COLLECTION_INITIALIZED))
                .addOnFailureListener(e ->
                        callback.onError(
                                ErrorMessages.ERROR_INITIALIZING_COLLECTION + e.getMessage()));
    }

    public interface ExpenseCallback {
        void onSuccess(List<Expense> expenses);
        void onError(String error);
    }

    public interface SingleExpenseCallback {
        void onSuccess(Expense expense);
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
