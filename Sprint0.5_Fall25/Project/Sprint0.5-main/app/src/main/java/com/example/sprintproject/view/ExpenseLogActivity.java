package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.sprintproject.R;
import com.example.sprintproject.util.ExpenseAdapter;
import com.example.sprintproject.util.ViewUtils;
import com.example.sprintproject.viewmodel.ExpenseViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import com.example.sprintproject.model.Expense;

public class ExpenseLogActivity extends AppCompatActivity {

    private static final String TAG = "ExpenseLogActivity";

    // UI components that must persist across Activity lifecycle
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private TextView emptyStateText;
    private RecyclerView expensesRecyclerView;
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private FloatingActionButton fabCreateExpense;
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private ImageButton btnRefreshExpenses;
    private BottomNavigationView bottomNavigation;

    private ExpenseViewModel expenseViewModel;
    @SuppressWarnings("squid:S1450") // Required for RecyclerView updates
    private ExpenseAdapter expenseAdapter;
    private boolean isFirstLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        try {
            setContentView(R.layout.activity_expense_log);
            Log.d(TAG, "Layout set successfully");

            if (!initializeViews()) {
                return;
            }

            initializeViewModel();
            setupRecyclerView();
            observeViewModelData();
            setupClickListeners();
            initializeExpensesData();

            Log.d(TAG, "onCreate completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "FATAL ERROR in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private boolean initializeViews() {
        emptyStateText = findViewById(R.id.emptyStateText);
        expensesRecyclerView = findViewById(R.id.expensesRecyclerView);
        SwipeRefreshLayout swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fabCreateExpense = findViewById(R.id.fabCreateExpense);
        btnRefreshExpenses = findViewById(R.id.btnRefreshExpenses);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        if (expensesRecyclerView == null) {
            Log.e(TAG, "ERROR: RecyclerView is NULL!");
            Toast.makeText(this, "Error: RecyclerView not found", Toast.LENGTH_LONG).show();
            finish();
            return false;
        }
        
        // Setup SwipeRefreshLayout
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                Toast.makeText(this, "Refreshing expenses...", Toast.LENGTH_SHORT).show();
                expenseViewModel.fetchExpenses();
                swipeRefreshLayout.setRefreshing(false);
            });
        }
        
        return true;
    }

    private void initializeViewModel() {
        expenseViewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);
    }

    private void observeViewModelData() {
        observeExpensesList();
        observeOperationResults();
    }

    private void observeExpensesList() {
        expenseViewModel.getExpensesList().observe(this, expenses -> {
            try {
                Log.d(TAG, "Expense list observer triggered with "
                        + (expenses != null ? expenses.size() : "null") + " items");
                updateExpensesVisibility(expenses);
            } catch (Exception e) {
                Log.e(TAG, "Error in expense list observer: " + e.getMessage(), e);
            }
        });
    }

    private void updateExpensesVisibility(List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) {
            ViewUtils.showEmptyState(emptyStateText, expensesRecyclerView);
        } else {
            showExpensesList(expenses);
        }
    }

    private void showExpensesList(List<Expense> expenses) {
        ViewUtils.showListView(emptyStateText, expensesRecyclerView);
        if (expenseAdapter != null) {
            expenseAdapter.setExpenses(expenses);
        }
    }

    private void observeOperationResults() {
        expenseViewModel.getOperationResult().observe(this, result -> {
            try {
                if (result != null && result.startsWith("Error")) {
                    Log.e(TAG, "Operation error: " + result);
                    Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in operation result observer: " + e.getMessage(), e);
            }
        });
    }

    private void initializeExpensesData() {
        Log.d(TAG, "Fetching expenses for the first time...");
        expenseViewModel.addSampleExpensesIfNeeded();
        expenseViewModel.fetchExpenses();
    }

    private void setupClickListeners() {
        setupFabClickListener();
        setupRefreshButtonClickListener();
        setupBottomNavigation();
    }
    
    private void setupRefreshButtonClickListener() {
        if (btnRefreshExpenses != null) {
            btnRefreshExpenses.setOnClickListener(v -> {
                Toast.makeText(this, "Refreshing expenses...", Toast.LENGTH_SHORT).show();
                expenseViewModel.fetchExpenses();
            });
        }
    }

    private void setupFabClickListener() {
        if (fabCreateExpense != null) {
            fabCreateExpense.setOnClickListener(v -> {
                Log.d(TAG, "FAB clicked - navigating to ExpenseCreationActivity");
                try {
                    Intent intent = new Intent(ExpenseLogActivity.this,
                            ExpenseCreationActivity.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error launching ExpenseCreationActivity: "
                            + e.getMessage(), e);
                    Toast.makeText(this, "Error opening creation screen",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Set this activity as current for showing budget warnings
        com.example.sprintproject.service.BudgetWarningService.getInstance()
            .setCurrentActivity(this);
        // Set this activity as current for showing savings circle warnings
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .setCurrentActivity(this);
        Log.d(TAG, "onResume called, isFirstLoad: " + isFirstLoad);

        // Only fetch on resume if this is NOT the first load
        // First load happens in onCreate
        if (!isFirstLoad && expenseViewModel != null) {
            Log.d(TAG, "Refreshing expenses on resume...");
            expenseViewModel.fetchExpenses();
        }
        isFirstLoad = false;
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Clear activity reference when paused
        com.example.sprintproject.service.BudgetWarningService.getInstance()
            .clearCurrentActivity();
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .clearCurrentActivity();
        Log.d(TAG, "onPause called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy called");
    }

    private void setupRecyclerView() {
        try {
            Log.d(TAG, "Setting up RecyclerView...");
            expenseAdapter = new ExpenseAdapter(expense -> {
                try {
                    Log.d(TAG, "Expense clicked: "
                            + (expense != null ? expense.getName() : "null"));
                    if (expense == null || expense.getId() == null) {
                        Toast.makeText(this, "Error: Invalid expense data",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Navigate to Expense Details Activity
                    Intent intent = new Intent(ExpenseLogActivity.this,
                            ExpenseDetailsActivity.class);
                    intent.putExtra("EXPENSE_ID", expense.getId());
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error handling expense click: " + e.getMessage(), e);
                    Toast.makeText(this, "Error opening expense details",
                            Toast.LENGTH_SHORT).show();
                }
            });

            expensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            expensesRecyclerView.setAdapter(expenseAdapter);
            Log.d(TAG, "RecyclerView setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error in setupRecyclerView: " + e.getMessage(), e);
            Toast.makeText(this, "Error setting up expense list", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        try {
            if (bottomNavigation == null) {
                Log.w(TAG, "Bottom navigation is null");
                return;
            }

            Log.d(TAG, "Setting up bottom navigation...");
            bottomNavigation.setSelectedItemId(R.id.nav_log);

            bottomNavigation.setOnItemSelectedListener(item -> {
                try {
                    int itemId = item.getItemId();
                    Log.d(TAG, "Navigation item selected: " + itemId);

                    if (itemId == R.id.nav_home) {
                        Log.d(TAG, "Navigating to MainActivity");
                        startActivity(new Intent(ExpenseLogActivity.this, MainActivity.class));
                        finish();
                        return true;
                    } else if (itemId == R.id.nav_budget) {
                        Log.d(TAG, "Navigating to BudgetActivity");
                        startActivity(new Intent(ExpenseLogActivity.this, BudgetActivity.class));
                        finish();
                        return true;
                    } else if (itemId == R.id.nav_log) {
                        Log.d(TAG, "Already on ExpenseLog screen");
                        return true;
                    } else if (itemId == R.id.nav_chat) {
                        Log.d(TAG, "Navigating to ChatbotActivity");
                        startActivity(new Intent(ExpenseLogActivity.this, ChatbotActivity.class));
                        finish();
                        return true;
                    } else if (itemId == R.id.nav_profile) {
                        Log.d(TAG, "Navigating to SavingsCircleActivity");
                        startActivity(new Intent(ExpenseLogActivity.this,
                                SavingsCircleActivity.class));
                        finish();
                        return true;
                    }
                    return false;
                } catch (Exception e) {
                    Log.e(TAG, "Error handling navigation: " + e.getMessage(), e);
                    Toast.makeText(ExpenseLogActivity.this, "Navigation error",
                            Toast.LENGTH_SHORT).show();
                    return false;
                }
            });
            Log.d(TAG, "Bottom navigation setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error in setupBottomNavigation: " + e.getMessage(), e);
        }
    }
}
