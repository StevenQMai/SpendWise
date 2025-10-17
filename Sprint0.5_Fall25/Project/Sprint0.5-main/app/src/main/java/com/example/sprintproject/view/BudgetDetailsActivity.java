package com.example.sprintproject.view;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.viewmodel.BudgetViewModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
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

    // ViewModel
    private BudgetViewModel budgetViewModel;

    // Budget data
    private String budgetId;
    private Budget currentBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_details);

        // Get budget ID from intent
        budgetId = getIntent().getStringExtra("BUDGET_ID");
        if (budgetId == null) {
            Toast.makeText(this, "Error: Budget not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initializeViews();

        // Initialize ViewModel
        budgetViewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

        // Setup click listeners
        setupClickListeners();

        // Load budget data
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
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnEditBudget.setOnClickListener(v -> {
            // TODO: Navigate to Budget Calculator screen (Step 2)
            Toast.makeText(this, "Budget Calculator coming in Step 2!", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadBudgetDetails() {
        budgetViewModel.getBudgetById(budgetId, new BudgetViewModel.BudgetCallback() {
            @Override
            public void onSuccess(Budget budget) {
                currentBudget = budget;
                displayBudgetDetails(budget);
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
            surplusAmountText.setText("Extra Savings: " +
                    currencyFormat.format(budget.getExtraSavings()));
        } else {
            surplusCard.setVisibility(View.GONE);
        }
    }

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

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}