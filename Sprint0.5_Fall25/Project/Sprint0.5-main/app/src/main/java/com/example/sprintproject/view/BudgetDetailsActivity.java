package com.example.sprintproject.view;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.repository.ExpenseRepository;
import com.example.sprintproject.util.ExpenseAdapter;
import com.example.sprintproject.viewmodel.BudgetViewModel;

import android.content.Intent;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetDetailsActivity extends AppCompatActivity {

    private static final String TAG = "BudgetDetailsActivity";

    // UI Components
    private ImageButton btnBack;
    private TextView budgetTitleText;
    private TextView statusBadge;
    private TextView categoryText;
    private TextView frequencyText;
    private TextView startDateText;
    private TextView endDateText;
    private TextView totalAmountText;
    private TextView spentAmountText;
    private TextView remainingAmountText;
    private ProgressBar progressBar;
    private TextView progressPercentageText;
    private CardView surplusCard;
    private TextView surplusAmountText;
    private Button btnEditBudget;
    private Button btnDeleteBudget;

    // Linked Expenses Components
    private CardView linkedExpensesCard;
    private View linkedExpensesHeader;
    private TextView linkedExpensesCount;
    private android.widget.ImageView linkedExpensesDropdownIcon;
    private View linkedExpensesDivider;
    private RecyclerView linkedExpensesRecyclerView;
    private TextView linkedExpensesEmptyText;
    private ExpenseAdapter linkedExpensesAdapter;
    private boolean isExpensesExpanded = false;

    // ViewModels
    private BudgetViewModel budgetViewModel;
    private ExpenseRepository expenseRepository;

    // Budgets datas
    private String budgetId;
    private Budget currentBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_details);

        // Gets budget ID from intent
        budgetId = getIntent().getStringExtra("BUDGET_ID");
        if (budgetId == null) {
            Toast.makeText(this, "Error: Budget not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initializes viewsin
        initializeViews();

        // Initializes ViewModels
        budgetViewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

        // Setup clicks listeners
        setupClickListeners();

        // Load budgets data
        loadBudgetDetails();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        budgetTitleText = findViewById(R.id.budgetTitleText);
        statusBadge = findViewById(R.id.statusBadge);
        categoryText = findViewById(R.id.categoryText);
        frequencyText = findViewById(R.id.frequencyText);
        startDateText = findViewById(R.id.startDateText);
        endDateText = findViewById(R.id.endDateText);
        totalAmountText = findViewById(R.id.totalAmountText);
        spentAmountText = findViewById(R.id.spentAmountText);
        remainingAmountText = findViewById(R.id.remainingAmountText);
        progressBar = findViewById(R.id.progressBar);
        progressPercentageText = findViewById(R.id.progressPercentageText);
        surplusCard = findViewById(R.id.surplusCard);
        surplusAmountText = findViewById(R.id.surplusAmountText);
        btnEditBudget = findViewById(R.id.btnEditBudget);
        btnDeleteBudget = findViewById(R.id.btnDeleteBudget);

        // Initialize linked expenses components
        linkedExpensesCard = findViewById(R.id.linkedExpensesCard);
        linkedExpensesHeader = findViewById(R.id.linkedExpensesHeader);
        linkedExpensesCount = findViewById(R.id.linkedExpensesCount);
        linkedExpensesDropdownIcon = findViewById(R.id.linkedExpensesDropdownIcon);
        linkedExpensesDivider = findViewById(R.id.linkedExpensesDivider);
        linkedExpensesRecyclerView = findViewById(R.id.linkedExpensesRecyclerView);
        linkedExpensesEmptyText = findViewById(R.id.linkedExpensesEmptyText);

        // Initialize expense repository using singleton instance
        expenseRepository = ExpenseRepository.getInstance();

        // Setup RecyclerView for linked expenses
        linkedExpensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        linkedExpensesAdapter = new ExpenseAdapter(expense -> {
            // Navigate to expense details
            Intent intent = new Intent(BudgetDetailsActivity.this, ExpenseDetailsActivity.class);
            intent.putExtra("EXPENSE_ID", expense.getId());
            startActivity(intent);
        });
        linkedExpensesRecyclerView.setAdapter(linkedExpensesAdapter);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEditBudget.setOnClickListener(v -> showBudgetCalculatorDialog());

        btnDeleteBudget.setOnClickListener(v -> showDeleteConfirmationDialog());

        // Setup dropdown click listener for linked expenses
        linkedExpensesHeader.setOnClickListener(v -> toggleLinkedExpensesDropdown());
    }

    private void toggleLinkedExpensesDropdown() {
        isExpensesExpanded = !isExpensesExpanded;

        if (isExpensesExpanded) {
            linkedExpensesRecyclerView.setVisibility(View.VISIBLE);
            linkedExpensesDivider.setVisibility(View.VISIBLE);
            linkedExpensesEmptyText.setVisibility(View.GONE);
            linkedExpensesDropdownIcon.setRotation(180);
        } else {
            linkedExpensesRecyclerView.setVisibility(View.GONE);
            linkedExpensesDivider.setVisibility(View.GONE);
            linkedExpensesEmptyText.setVisibility(View.GONE);
            linkedExpensesDropdownIcon.setRotation(0);
        }
    }

    private void showBudgetCalculatorDialog() {
        if (currentBudget == null) {
            Toast.makeText(this, "Budget data not loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_budget_calculator, null);

        EditText etTotalBudget = dialogView.findViewById(R.id.etTotalBudget);
        EditText etSpentToDate = dialogView.findViewById(R.id.etSpentToDate);
        EditText etRemaining = dialogView.findViewById(R.id.etRemaining);
        Button btnCalculate = dialogView.findViewById(R.id.btnCalculate);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        // Pre-populate with current budget values
        etTotalBudget.setText(String.valueOf(currentBudget.getTotalAmount()));
        etSpentToDate.setText(String.valueOf(currentBudget.getCurrentSpent()));
        etRemaining.setText(String.valueOf(currentBudget.getRemainingAmount()));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Budget Window Calculator")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .create();

        // Add text watchers to enable calculate button when 2 fields are filled
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int filledFields = 0;
                if (!etTotalBudget.getText().toString().trim().isEmpty()) {
                    filledFields++;
                }
                if (!etSpentToDate.getText().toString().trim().isEmpty()) {
                    filledFields++;
                }
                if (!etRemaining.getText().toString().trim().isEmpty()) {
                    filledFields++;
                }
                
                btnCalculate.setEnabled(filledFields >= 2);
            }
        };

        etTotalBudget.addTextChangedListener(textWatcher);
        etSpentToDate.addTextChangedListener(textWatcher);
        etRemaining.addTextChangedListener(textWatcher);

        btnCalculate.setOnClickListener(v -> {
            try {
                String totalStr = etTotalBudget.getText().toString().trim();
                String spentStr = etSpentToDate.getText().toString().trim();
                String remainingStr = etRemaining.getText().toString().trim();

                Double total = totalStr.isEmpty() ? null
                        : Double.parseDouble(totalStr);
                Double spent = spentStr.isEmpty() ? null
                        : Double.parseDouble(spentStr);
                Double remaining = remainingStr.isEmpty() ? null
                        : Double.parseDouble(remainingStr);

                // Calculate the missing value
                if (total == null) {
                    Double calculated = Budget.BudgetCalculator.calculateTotal(spent, remaining);
                    if (calculated != null) {
                        etTotalBudget.setText(String.valueOf(calculated));
                    }
                } else if (spent == null) {
                    Double calculated = Budget.BudgetCalculator.calculateSpent(total, remaining);
                    if (calculated != null) {
                        etSpentToDate.setText(String.valueOf(calculated));
                    }
                } else if (remaining == null) {
                    Double calculated = Budget.BudgetCalculator.calculateRemaining(total, spent);
                    if (calculated != null) {
                        etRemaining.setText(String.valueOf(calculated));
                    }
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> {
            try {
                String totalStr = etTotalBudget.getText().toString().trim();
                String spentStr = etSpentToDate.getText().toString().trim();
                String remainingStr = etRemaining.getText().toString().trim();

                Double total = totalStr.isEmpty() ? null
                        : Double.parseDouble(totalStr);
                Double spent = spentStr.isEmpty() ? null
                        : Double.parseDouble(spentStr);
                Double remaining = remainingStr.isEmpty() ? null
                        : Double.parseDouble(remainingStr);

                // Save the calculated values to the budget
                budgetViewModel.updateBudgetWindowValues(budgetId, total, spent, remaining);
                
                // Observe the operation result
                budgetViewModel.getOperationResult().observe(this, result -> {
                    if (result != null && result.contains("successfully")) {
                        Toast.makeText(this, "Budget updated successfully!",
                                Toast.LENGTH_SHORT).show();
                        loadBudgetDetails(); // Reload to show updated values
                    }
                });

                dialog.dismiss();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    //Loading budget details
    private void loadBudgetDetails() {
        budgetViewModel.getBudgetById(budgetId, new BudgetViewModel.BudgetCallback() {
            @Override
            public void onSuccess(Budget budget) {
                currentBudget = budget;
                displayBudgetDetails(budget);
                loadLinkedExpenses();
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "Error loading budget: " + error);
                Toast.makeText(BudgetDetailsActivity.this,
                        "Error loading budget: " + error,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadLinkedExpenses() {
        if (budgetId == null) {
            return;
        }

        expenseRepository.getExpensesByBudget(budgetId,
                new ExpenseRepository.ExpenseCallback() {
                    @Override
                    public void onSuccess(List<Expense> expenses) {
                        linkedExpensesCount.setText(String.valueOf(expenses.size()));

                        if (expenses.isEmpty()) {
                            linkedExpensesEmptyText.setVisibility(View.VISIBLE);
                            linkedExpensesRecyclerView.setVisibility(View.GONE);
                        } else {
                            linkedExpensesAdapter.setExpenses(expenses);
                            if (isExpensesExpanded) {
                                linkedExpensesRecyclerView.setVisibility(View.VISIBLE);
                                linkedExpensesEmptyText.setVisibility(View.GONE);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Error loading linked expenses: " + error);
                        linkedExpensesCount.setText("0");
                        linkedExpensesEmptyText.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void displayBudgetDetails(Budget budget) {
        // Set title
        budgetTitleText.setText(budget.getBudgetTitle());

        // Set status badge
        updateStatusBadge(budget.getStatus());

        // Set category and frequency
        categoryText.setText(budget.getCategory());
        frequencyText.setText(capitalize(budget.getFrequency()));

        // Format dates
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.US);
        startDateText.setText(dateFormat.format(new Date(budget.getStartDate())));
        endDateText.setText(dateFormat.format(new Date(budget.getEndDate())));

        // Format currency
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

        // Set amounts
        totalAmountText.setText("Total Budget: " + currencyFormat.format(budget.getTotalAmount()));
        spentAmountText.setText("Spent: " + currencyFormat.format(budget.getCurrentSpent()));

        double remaining = budget.getTotalAmount() - budget.getCurrentSpent();
        remainingAmountText.setText("Remaining: " + currencyFormat.format(remaining));

        // Set progress bar
        double progress = budget.calculateProgress();
        progressBar.setProgress((int) Math.min(progress, 100));
        progressPercentageText.setText(String.format(Locale.US, "%.1f%% used", progress));

        // Update progress bar color
        updateProgressBarColor(progress);

        // Show surplus if budget is completed with savings
        if ("completed".equals(budget.getStatus()) && budget.getExtraSavings() > 0) {
            surplusCard.setVisibility(View.VISIBLE);
            surplusAmountText.setText("Extra Savings: "
                    + currencyFormat.format(budget.getExtraSavings()));
        } else {
            surplusCard.setVisibility(View.GONE);
        }
    }

    //Updating status badge
    private void updateStatusBadge(String status) {
        int color;
        String statusLabel;

        switch (status != null ? status.toLowerCase() : "in_progress") {
        case "completed":
            color = Color.parseColor("#4CAF50"); // Green
            statusLabel = "Completed";
            break;
        case "in_progress":
            color = Color.parseColor("#FFC107"); // Yellow
            statusLabel = "In Progress";
            break;
        case "incomplete":
            color = Color.parseColor("#F44336"); // Red
            statusLabel = "Incomplete";
            break;
        default:
            color = Color.parseColor("#9E9E9E"); // Gray
            statusLabel = "Unknown";
            break;
        }

        statusBadge.setText(statusLabel);
        statusBadge.setTextColor(color);

        // Update badge background
        GradientDrawable drawable = (GradientDrawable) statusBadge.getBackground();
        if (drawable != null) {
            int backgroundColor = Color.argb(51,
                    Color.red(color),
                    Color.green(color),
                    Color.blue(color));
            drawable.setColor(backgroundColor);
        }
    }

    //Updating progress bar color
    private void updateProgressBarColor(double progress) {
        int color;
        if (progress >= 100) {
            color = Color.parseColor("#F44336"); // Red
        } else if (progress >= 75) {
            color = Color.parseColor("#FFC107"); // Yellow
        } else {
            color = Color.parseColor("#4CAF50"); // Green
        }
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
    }

    //Capitalizing
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Budget")
                .setMessage("Are you sure you want to delete this budget? "
                        + "This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteBudget();
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    //Delete Budget
    private void deleteBudget() {
        if (budgetId == null) {
            Toast.makeText(this, "Error: Budget ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        budgetViewModel.deleteBudget(budgetId);

        // Observe the operation result
        budgetViewModel.getOperationResult().observe(this, result -> {
            if (result != null) {
                if (result.contains("successfully")) {
                    Toast.makeText(this, "Budget deleted successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close the activity and return to budget list
                } else if (result.contains("Error")) {
                    Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
