package com.example.sprintproject.view;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.viewmodel.ExpenseViewModel;

import java.text.NumberFormat;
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

    // ViewModel
    private ExpenseViewModel expenseViewModel;

    // Expense data
    private String expenseId;
    private Expense currentExpense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEditExpense.setOnClickListener(v -> {
            // Edit expense feature will be implemented in future sprint
            Toast.makeText(this, "Edit expense coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnDeleteExpense.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void loadExpenseDetails() {
        expenseViewModel.getExpenseById(expenseId, new ExpenseViewModel.ExpenseCallback() {
            @Override
            public void onSuccess(Expense expense) {
                currentExpense = expense;
                displayExpenseDetails(expense);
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
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteExpense();
                })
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
