package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.util.ExpenseAdapter;
import com.example.sprintproject.viewmodel.ExpenseViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ExpenseLogActivity extends AppCompatActivity {

    private static final String TAG = "ExpenseLogActivity";

    // UI components that must persist across Activity lifecycle
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private TextView emptyStateText;
    private RecyclerView expensesRecyclerView;
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private FloatingActionButton fabCreateExpense;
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

            // Initialize views
            emptyStateText = findViewById(R.id.emptyStateText);
            expensesRecyclerView = findViewById(R.id.expensesRecyclerView);
            fabCreateExpense = findViewById(R.id.fabCreateExpense);
            bottomNavigation = findViewById(R.id.bottomNavigation);

            // Check for null views
            if (expensesRecyclerView == null) {
                Log.e(TAG, "ERROR: RecyclerView is NULL!");
                Toast.makeText(this, "Error: RecyclerView not found", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Initialize ViewModel
            expenseViewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

            // Setup RecyclerView
            setupRecyclerView();

            // Observe expenses list
            expenseViewModel.getExpensesList().observe(this, expenses -> {
                try {
                    Log.d(TAG, "Expense list observer triggered with "
                            + (expenses != null ? expenses.size() : "null") + " items");
                    if (expenses == null || expenses.isEmpty()) {
                        if (emptyStateText != null) {
                            emptyStateText.setVisibility(View.VISIBLE);
                        }
                        if (expensesRecyclerView != null) {
                            expensesRecyclerView.setVisibility(View.GONE);
                        }
                    } else {
                        if (emptyStateText != null) {
                            emptyStateText.setVisibility(View.GONE);
                        }
                        if (expensesRecyclerView != null) {
                            expensesRecyclerView.setVisibility(View.VISIBLE);
                        }
                        if (expenseAdapter != null) {
                            expenseAdapter.setExpenses(expenses);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error in expense list observer: " + e.getMessage(), e);
                }
            });

            // Observe operation results (errors)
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

            // Fetch expenses from Firestore - ONLY in onCreate
            Log.d(TAG, "Fetching expenses for the first time...");
            expenseViewModel.addSampleExpensesIfNeeded();
            expenseViewModel.fetchExpenses();

            // Setup FAB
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

            // Setup bottom navigation
            setupBottomNavigation();

            Log.d(TAG, "onCreate completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "FATAL ERROR in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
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
