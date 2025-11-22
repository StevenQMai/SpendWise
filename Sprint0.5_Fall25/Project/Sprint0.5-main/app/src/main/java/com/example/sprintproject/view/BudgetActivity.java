package com.example.sprintproject.view;

import android.app.ProgressDialog;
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
import com.example.sprintproject.util.AppUtils;
import com.example.sprintproject.util.BudgetAdapter;
import com.example.sprintproject.util.ViewUtils;
import com.example.sprintproject.viewmodel.BudgetViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import com.example.sprintproject.model.Budget;

public class BudgetActivity extends AppCompatActivity {

    private static final String TAG = "BudgetActivity";

    // UI components that must persist across Activity lifecycle
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private TextView emptyStateText;
    private RecyclerView budgetsRecyclerView;
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private FloatingActionButton fabCreateBudget;
    @SuppressWarnings("squid:S1450") // Required for Activity lifecycle management
    private ImageButton btnRefreshLinks;
    private BottomNavigationView bottomNavigation;

    private BudgetViewModel budgetViewModel;
    @SuppressWarnings("squid:S1450") // Required for RecyclerView updates
    private BudgetAdapter budgetAdapter;
    private boolean isFirstLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        try {
            setContentView(R.layout.activity_budget);
            Log.d(TAG, "Layout set successfully");

            if (!initializeViews()) {
                return;
            }

            initializeViewModel();
            setupRecyclerView();
            observeViewModelData();
            setupClickListeners();
            budgetViewModel.fetchBudgets();

            Log.d(TAG, "onCreate completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "FATAL ERROR in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private boolean initializeViews() {
        emptyStateText = findViewById(R.id.emptyStateText);
        budgetsRecyclerView = findViewById(R.id.budgetsRecyclerView);
        SwipeRefreshLayout swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fabCreateBudget = findViewById(R.id.fabCreateBudget);
        btnRefreshLinks = findViewById(R.id.btnRefreshLinks);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        if (budgetsRecyclerView == null) {
            Log.e(TAG, "ERROR: RecyclerView is NULL!");
            Toast.makeText(this, "Error: RecyclerView not found", Toast.LENGTH_LONG).show();
            finish();
            return false;
        }
        
        // Setup SwipeRefreshLayout
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                Toast.makeText(this, "Refreshing budgets...", Toast.LENGTH_SHORT).show();
                budgetViewModel.fetchBudgets();
                swipeRefreshLayout.setRefreshing(false);
            });
        }
        
        return true;
    }

    private void initializeViewModel() {
        budgetViewModel = new ViewModelProvider(this).get(BudgetViewModel.class);
    }

    private void observeViewModelData() {
        observeBudgetsList();
        observeOperationResults();
    }

    private void observeBudgetsList() {
        budgetViewModel.getBudgetsList().observe(this, budgets -> {
            try {
                Log.d(TAG, "Budget list observer triggered with "
                        + (budgets != null ? budgets.size() : "null") + " items");
                updateBudgetsVisibility(budgets);
            } catch (Exception e) {
                Log.e(TAG, "Error in budget list observer: " + e.getMessage(), e);
            }
        });
    }

    private void updateBudgetsVisibility(List<Budget> budgets) {
        if (budgets == null || budgets.isEmpty()) {
            ViewUtils.showEmptyState(emptyStateText, budgetsRecyclerView);
        } else {
            showBudgetsList(budgets);
        }
    }

    private void showBudgetsList(List<Budget> budgets) {
        ViewUtils.showListView(emptyStateText, budgetsRecyclerView);
        if (budgetAdapter != null) {
            budgetAdapter.setBudgets(budgets);
        }
    }

    private void observeOperationResults() {
        budgetViewModel.getOperationResult().observe(this, result -> {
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

    private void setupClickListeners() {
        setupFabClickListener();
        setupRefreshButtonClickListener();
        setupBottomNavigation();
    }

    private void setupFabClickListener() {
        if (fabCreateBudget != null) {
            fabCreateBudget.setOnClickListener(v -> {
                Log.d(TAG, "FAB clicked - navigating to BudgetCreationActivity");
                try {
                    Intent intent = new Intent(BudgetActivity.this,
                            BudgetCreationActivity.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error launching BudgetCreationActivity: "
                            + e.getMessage(), e);
                    Toast.makeText(this, "Error opening creation screen",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupRefreshButtonClickListener() {
        if (btnRefreshLinks != null) {
            btnRefreshLinks.setOnClickListener(v -> relinkExpensesToBudgets());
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
        if (!isFirstLoad && budgetViewModel != null) {
            Log.d(TAG, "Refreshing budgets on resume...");
            budgetViewModel.fetchBudgets();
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
            budgetAdapter = new BudgetAdapter(budget -> {
                try {
                    Log.d(TAG, "Budget clicked: "
                            + (budget != null ? budget.getBudgetTitle() : "null"));
                    if (budget == null || budget.getBudgetId() == null) {
                        Toast.makeText(this, "Error: Invalid budget data",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent(BudgetActivity.this, BudgetDetailsActivity.class);
                    intent.putExtra("BUDGET_ID", budget.getBudgetId());
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error handling budget click: " + e.getMessage(), e);
                    Toast.makeText(this, "Error opening budget details",
                            Toast.LENGTH_SHORT).show();
                }
            });

            budgetsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            budgetsRecyclerView.setAdapter(budgetAdapter);
            Log.d(TAG, "RecyclerView setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error in setupRecyclerView: " + e.getMessage(), e);
            Toast.makeText(this, "Error setting up budget list", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        try {
            if (bottomNavigation == null) {
                Log.w(TAG, "Bottom navigation is null");
                return;
            }

            Log.d(TAG, "Setting up bottom navigation...");
            bottomNavigation.setSelectedItemId(R.id.nav_budget);

            bottomNavigation.setOnItemSelectedListener(item -> {
                try {
                    int itemId = item.getItemId();
                    Log.d(TAG, "Navigation item selected: " + itemId);

                    if (itemId == R.id.nav_home) {
                        Log.d(TAG, "Navigating to MainActivity");
                        startActivity(new Intent(BudgetActivity.this, MainActivity.class));
                        finish();
                        return true;
                    } else if (itemId == R.id.nav_budget) {
                        Log.d(TAG, "Already on Budget screen");
                        return true;
                    } else if (itemId == R.id.nav_log) {
                        Log.d(TAG, "Navigating to ExpenseLogActivity");
                        startActivity(new Intent(BudgetActivity.this, ExpenseLogActivity.class));
                        finish();
                        return true;
                    } else if (itemId == R.id.nav_chat) {
                        Log.d(TAG, "Navigating to ChatbotActivity");
                        startActivity(new Intent(BudgetActivity.this, ChatbotActivity.class));
                        finish();
                        return true;
                    } else if (itemId == R.id.nav_profile) {
                        Log.d(TAG, "Navigating to SavingsCircleActivity");
                        startActivity(new Intent(BudgetActivity.this,
                                SavingsCircleActivity.class));
                        finish();
                        return true;
                    }
                    return false;
                } catch (Exception e) {
                    Log.e(TAG, "Error handling navigation: " + e.getMessage(), e);
                    Toast.makeText(BudgetActivity.this, "Navigation error",
                            Toast.LENGTH_SHORT).show();
                    return false;
                }
            });
            Log.d(TAG, "Bottom navigation setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error in setupBottomNavigation: " + e.getMessage(), e);
        }
    }

    private void relinkExpensesToBudgets() {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Refresh Budget Totals")
                .setMessage("This will recalculate all budget spent amounts based on "
                        + "linked expenses. Continue?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Show progress dialog
                    ProgressDialog progressDialog = new ProgressDialog(this);
                    progressDialog.setMessage("Recalculating budgets...");
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.setCancelable(false);
                    progressDialog.show();

                    // Run the recalculation
                    AppUtils.recalculateBudgetTotals(new AppUtils.RelinkCallback() {
                        @Override
                        public void onProgress(int processed, int total) {
                            runOnUiThread(() -> {
                                progressDialog.setMax(total);
                                progressDialog.setProgress(processed);
                                progressDialog.setMessage("Processing: " + processed
                                        + " of " + total);
                            });
                        }

                        @Override
                        public void onComplete(int linked, int total) {
                            runOnUiThread(() -> {
                                progressDialog.dismiss();
                                Toast.makeText(BudgetActivity.this,
                                        "Successfully recalculated totals for " + linked 
                                                + " linked expenses!",
                                        Toast.LENGTH_LONG).show();
                                // Refresh the budget list to show updated amounts
                                if (budgetViewModel != null) {
                                    budgetViewModel.fetchBudgets();
                                }
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                progressDialog.dismiss();
                                Toast.makeText(BudgetActivity.this,
                                        "Error: " + error,
                                        Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

