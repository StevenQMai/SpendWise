package com.example.sprintproject.view;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.ExpenseViewModel;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExpenseDetailsActivity extends AppCompatActivity {

    private static final String TAG = "ExpenseDetailsActivity";

    // UI Components
    private ImageButton btnBack;
    private TextView expenseTitleText;
    private TextView categoryText;
    private TextView dateText;
    private TextView totalAmountText;
    private TextView paymentMethodText;
    private TextView descriptionText;
    private CardView descriptionCard;
    private Button btnEditExpense;
    private Button btnDeleteExpense;

    // Linked Budget Components
    @SuppressWarnings("squid:S1450") // Used in multiple budget-related methods
    private CardView linkedBudgetCard;
    private LinearLayout currentBudgetLayout;
    private TextView linkedBudgetText;
    private TextView linkedBudgetDetailsText;
    private TextView noBudgetText;
    @SuppressWarnings("squid:S1450") // Used in budget linking UI updates
    private TextInputLayout budgetDropdownLayout;
    private AutoCompleteTextView budgetDropdown;
    private Button btnSaveBudgetLink;

    // ViewModel
    private ExpenseViewModel expenseViewModel;
    private BudgetRepository budgetRepository;

    // Expense data
    private String expenseId;
    private Expense currentExpense;
    private List<Budget> availableBudgets;
    private Budget selectedBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Apply theme before setting content view
        ThemeManager themeManager = ThemeManager.getInstance(this);
        themeManager.applyTheme(this);
        
        setContentView(R.layout.activity_expense_details);

        // Get expense ID from intent
        expenseId = getIntent().getStringExtra("EXPENSE_ID");
        if (expenseId == null) {
            Toast.makeText(this, "Error: Expense not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initializeViews();

        // Initialize ViewModel
        expenseViewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        // Setup click listeners
        setupClickListeners();

        // Load expense data
        loadExpenseDetails();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        expenseTitleText = findViewById(R.id.expenseTitleText);
        categoryText = findViewById(R.id.categoryText);
        dateText = findViewById(R.id.dateText);
        totalAmountText = findViewById(R.id.totalAmountText);
        paymentMethodText = findViewById(R.id.paymentMethodText);
        descriptionText = findViewById(R.id.descriptionText);
        descriptionCard = findViewById(R.id.descriptionCard);
        btnEditExpense = findViewById(R.id.btnEditExpense);
        btnDeleteExpense = findViewById(R.id.btnDeleteExpense);

        // Initialize linked budget components
        linkedBudgetCard = findViewById(R.id.linkedBudgetCard);
        currentBudgetLayout = findViewById(R.id.currentBudgetLayout);
        linkedBudgetText = findViewById(R.id.linkedBudgetText);
        linkedBudgetDetailsText = findViewById(R.id.linkedBudgetDetailsText);
        noBudgetText = findViewById(R.id.noBudgetText);
        budgetDropdownLayout = findViewById(R.id.budgetDropdownLayout);
        budgetDropdown = findViewById(R.id.budgetDropdown);
        btnSaveBudgetLink = findViewById(R.id.btnSaveBudgetLink);

        // Initialize budget repository using singleton instance
        budgetRepository = BudgetRepository.getInstance();
        availableBudgets = new ArrayList<>();
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEditExpense.setOnClickListener(v ->
            Toast.makeText(this, "Edit expense coming soon!", Toast.LENGTH_SHORT).show());

        btnDeleteExpense.setOnClickListener(v -> showDeleteConfirmationDialog());

        // Budget dropdown selection listener
        budgetDropdown.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                // "None" selected - unlink budget
                selectedBudget = null;
            } else {
                // Budget selected
                selectedBudget = availableBudgets.get(position - 1);
            }
            btnSaveBudgetLink.setEnabled(true);
        });

        // Save budget link button
        btnSaveBudgetLink.setOnClickListener(v -> saveBudgetLink());
    }

    private void loadExpenseDetails() {
        expenseViewModel.getExpenseById(expenseId, new ExpenseViewModel.ExpenseCallback() {
            @Override
            public void onSuccess(Expense expense) {
                currentExpense = expense;
                displayExpenseDetails(expense);
                loadAvailableBudgets();
                loadLinkedBudget(expense);
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "Error loading expense: " + error);
                Toast.makeText(ExpenseDetailsActivity.this,
                        "Error loading expense: " + error,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadAvailableBudgets() {
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                availableBudgets = budgets;
                setupBudgetDropdown();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading budgets: " + error);
                Toast.makeText(ExpenseDetailsActivity.this,
                        "Error loading budgets",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBudgetDropdown() {
        List<String> budgetNames = new ArrayList<>();
        budgetNames.add("None"); // Option to unlink

        for (Budget budget : availableBudgets) {
            budgetNames.add(budget.getBudgetTitle() + " - " + budget.getCategory());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                budgetNames
        );
        budgetDropdown.setAdapter(adapter);
    }

    private void loadLinkedBudget(Expense expense) {
        String budgetRef = expense.getBudgetRef();
        if (budgetRef == null || budgetRef.isEmpty()) {
            // No budget linked
            currentBudgetLayout.setVisibility(View.GONE);
            noBudgetText.setVisibility(View.VISIBLE);
            return;
        }

        budgetRepository.getBudgetById(budgetRef,
                new BudgetRepository.SingleBudgetCallback() {
                    @Override
                    public void onSuccess(Budget budget) {
                        currentBudgetLayout.setVisibility(View.VISIBLE);
                        noBudgetText.setVisibility(View.GONE);
                        linkedBudgetText.setText(budget.getBudgetTitle());
                        String details = budget.getCategory() + " • "
                                + capitalize(budget.getFrequency());
                        linkedBudgetDetailsText.setText(details);
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Error loading linked budget: " + error);
                        currentBudgetLayout.setVisibility(View.GONE);
                        noBudgetText.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void saveBudgetLink() {
        if (currentExpense == null) {
            Toast.makeText(this, "Error: Expense data not loaded",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveBudgetLink.setEnabled(false);
        String oldBudgetRef = currentExpense.getBudgetRef();
        String newBudgetRef = selectedBudget != null ? selectedBudget.getBudgetId() : null;

        Log.d(TAG, "Saving budget link - Old: " + oldBudgetRef + ", New: " + newBudgetRef);

        // Update expense's budget reference
        currentExpense.setBudgetRef(newBudgetRef);

        // Save to Firestore
        expenseViewModel.updateExpense(currentExpense, new ExpenseViewModel.OperationCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Budget link saved successfully to Firestore");
                
                runOnUiThread(() -> {
                    Toast.makeText(ExpenseDetailsActivity.this,
                            "Budget link updated successfully! "
                                    + "Please refresh budgets to see updated totals.",
                            Toast.LENGTH_LONG).show();
                    btnSaveBudgetLink.setEnabled(false); // Keep disabled after save
                    // Reload the linked budget display
                    loadLinkedBudget(currentExpense);
                });
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "Failed to save budget link: " + error);
                runOnUiThread(() -> {
                    Toast.makeText(ExpenseDetailsActivity.this,
                            "Error updating budget link: " + error,
                            Toast.LENGTH_SHORT).show();
                    btnSaveBudgetLink.setEnabled(true);
                    // Revert the change
                    currentExpense.setBudgetRef(oldBudgetRef);
                });
            }
        });
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void displayExpenseDetails(Expense expense) {
        // Set title
        expenseTitleText.setText(expense.getName());

        // Set category
        categoryText.setText(expense.getCategory());

        // Set date
        dateText.setText(expense.getFormattedDate());

        // Format currency
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

        // Set amount
        totalAmountText.setText(currencyFormat.format(expense.getAmount()));

        // Set payment method
        String paymentMethod = expense.getPaymentMethod() != null
                ? expense.getPaymentMethod() : "Cash";
        paymentMethodText.setText("Paid via " + paymentMethod);

        // Set description/notes
        if (expense.getDescription() != null && !expense.getDescription().trim().isEmpty()) {
            descriptionCard.setVisibility(View.VISIBLE);
            descriptionText.setText(expense.getDescription());
        } else {
            descriptionCard.setVisibility(View.GONE);
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense? "
                        + "This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteExpense())
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteExpense() {
        if (expenseId == null) {
            Toast.makeText(this, "Error: Expense ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        expenseViewModel.deleteExpense(expenseId);

        // Observe the operation result
        expenseViewModel.getOperationResult().observe(this, result -> {
            if (result != null) {
                if (result.contains("successfully")) {
                    Toast.makeText(this, "Expense deleted successfully!",
                            Toast.LENGTH_SHORT).show();
                    finish(); // Close the activity and return to expense list
                } else if (result.contains("Error")) {
                    Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
