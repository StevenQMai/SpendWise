package com.example.sprintproject.view;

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
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEditExpense.setOnClickListener(v -> {
            // TODO: Navigate to Edit Expense screen
            Toast.makeText(this, "Edit expense coming soon!", Toast.LENGTH_SHORT).show();
        });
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
        String paymentMethod = expense.getPaymentMethod() != null ? expense.getPaymentMethod() : "Cash";
        paymentMethodText.setText("Paid via " + paymentMethod);

        // Set description/notes
        if (expense.getDescription() != null && !expense.getDescription().trim().isEmpty()) {
            descriptionCard.setVisibility(View.VISIBLE);
            descriptionText.setText(expense.getDescription());
        } else {
            descriptionCard.setVisibility(View.GONE);
        }
    }
}