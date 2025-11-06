package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Intent;
import android.os.Bundle;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.widget.Button;
import com.example.sprintproject.util.AppUtils;
import com.example.sprintproject.util.CategoryBudgetAdapter;
import com.example.sprintproject.util.DateManager;

import android.app.DatePickerDialog;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;



public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvCurrentDate;
    private TextView tvTotalSpent;
    private TextView tvRemaining;
    private TextView categoryCount;
    private TextView categoryEmptyText;
    private RecyclerView categoryRecyclerView;
    private CategoryBudgetAdapter categoryAdapter;
    private ImageView categoryDropdownIcon;
    private View categoryDivider;
    private SimpleDateFormat dateFormat;
    private BudgetRepository budgetRepository;
    private boolean isCategoryExpanded = false;
    private com.github.mikephil.charting.charts.PieChart pieChart;
    private com.github.mikephil.charting.charts.BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        setContentView(R.layout.activity_main);

        PieChart pieChart;
        BarChart barChart;

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        setupBottomNavigation();

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> AppUtils.logoutAndRestart(this));

        // Initialize SwipeRefreshLayout
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            Toast.makeText(this, "Refreshing budget data...", Toast.LENGTH_SHORT).show();
            // Refresh budget data when user swipes down - force fresh fetch
            forceRefreshBudgets();
        });

        ImageButton btnCalendar = findViewById(R.id.btnCalendar);
        tvCurrentDate = findViewById(R.id.tvCurrentDate);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvRemaining = findViewById(R.id.tvRemaining);
        
        // Initialize category breakdown UI components
        categoryCount = findViewById(R.id.categoryCount);
        categoryEmptyText = findViewById(R.id.categoryEmptyText);
        categoryRecyclerView = findViewById(R.id.categoryRecyclerView);
        LinearLayout categoryBreakdownHeader = findViewById(R.id.categoryBreakdownHeader);
        categoryDropdownIcon = findViewById(R.id.categoryDropdownIcon);
        categoryDivider = findViewById(R.id.categoryDivider);
        
        // Set up RecyclerView
        categoryAdapter = new CategoryBudgetAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        categoryRecyclerView.setLayoutManager(layoutManager);
        categoryRecyclerView.setAdapter(categoryAdapter);
        categoryRecyclerView.setHasFixedSize(false);
        
        // Set up collapsible category breakdown
        categoryBreakdownHeader.setOnClickListener(v -> toggleCategoryExpanded());
        
        dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

        // Get repository and DateManager instances
        budgetRepository = BudgetRepository.getInstance();
        DateManager dateManager = DateManager.getInstance(this);

        // Display current date (custom if set, otherwise system date)
        updateDateDisplay(tvCurrentDate, dateFormat, dateManager);

        // Calendar button click listener
        btnCalendar.setOnClickListener(v -> {
            Calendar currentDate = dateManager.getCurrentDate();
            new DatePickerDialog(
                    MainActivity.this,
                    (view, y, m, d) -> {
                        // Set custom date in DateManager
                        dateManager.setCustomDate(y, m, d);

                        // Update display
                        updateDateDisplay(tvCurrentDate, dateFormat, dateManager);

                        // Refresh budget totals since date changed
                        loadBudgetTotals();

                        String formatted = dateFormat.format(dateManager.getCurrentDate()
                                .getTime());
                        Toast.makeText(MainActivity.this,
                                "App-wide date set to " + formatted,
                                Toast.LENGTH_LONG).show();
                    },
                    currentDate.get(Calendar.YEAR),
                    currentDate.get(Calendar.MONTH),
                    currentDate.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // Long-press to reset to system date
        btnCalendar.setOnLongClickListener(v -> {
            dateManager.resetToSystemDate();
            updateDateDisplay(tvCurrentDate, dateFormat, dateManager);
            // Refresh budget totals since date changed
            loadBudgetTotals();
            Toast.makeText(MainActivity.this,
                    "Date reset to system date",
                    Toast.LENGTH_SHORT).show();
            return true;
        });

        // Load initial budget totals with a small delay to avoid blocking UI
        // Use background thread for better performance
        new Thread(() -> {
            try {
                Thread.sleep(150); // Small delay to let UI render
                runOnUiThread(this::loadBudgetTotals);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        
        // Update date display when returning to this activity
        if (tvCurrentDate != null && dateFormat != null) {
            DateManager dateManager = DateManager.getInstance(this);
            updateDateDisplay(tvCurrentDate, dateFormat, dateManager);
        }
        // Force refresh budget totals when returning to ensure new budgets show
        forceRefreshBudgets();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                // Already on this screen
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(MainActivity.this,
                        BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(MainActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(MainActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });

    }

    /**
     * Toggle the category breakdown expanded/collapsed state
     */
    private void toggleCategoryExpanded() {
        isCategoryExpanded = !isCategoryExpanded;
        
        if (isCategoryExpanded) {
            // Expand
            categoryRecyclerView.setVisibility(View.VISIBLE);
            categoryEmptyText.setVisibility(categoryAdapter.getItemCount() == 0 
                    ? View.VISIBLE : View.GONE);
            categoryDivider.setVisibility(View.VISIBLE);
            categoryDropdownIcon.setRotation(180);
        } else {
            // Collapse
            categoryRecyclerView.setVisibility(View.GONE);
            categoryEmptyText.setVisibility(View.GONE);
            categoryDivider.setVisibility(View.GONE);
            categoryDropdownIcon.setRotation(0);
        }
    }

    /**
     * Update the date display TextView
     * @param tvCurrentDate TextView to update
     * @param dateFormat formatter for the date
     * @param dateManager DateManager instance
     */
    private void updateDateDisplay(TextView tvCurrentDate, SimpleDateFormat dateFormat,
                                    DateManager dateManager) {
        Calendar currentDate = dateManager.getCurrentDate();
        String formatted = dateFormat.format(currentDate.getTime());
        if (dateManager.isCustomDateSet()) {
            tvCurrentDate.setText(formatted + " (Custom)");
        } else {
            tvCurrentDate.setText(formatted);
        }
    }

    /**
     * Load and display aggregate budget totals for the current period
     * Respects weekly/monthly rollovers based on DateManager's current date
     * Forces a fresh fetch from Firestore to ensure new budgets/categories are included
     */
    private void loadBudgetTotals() {
        // Show loading state
        tvTotalSpent.setText("Total Spent: Loading...");
        tvRemaining.setText("Remaining: Loading...");
        categoryCount.setText("...");
        
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                // Stop refresh animation
                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setRefreshing(false);
                }

                calculateAndDisplayTotals(budgets);
            }

            @Override
            public void onError(String error) {
                // Stop refresh animation
                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setRefreshing(false);
                }
                
                // Show error state
                tvTotalSpent.setText("Total Spent: Error loading");
                tvRemaining.setText("Remaining: Error loading");
                categoryCount.setText("0");
                
                // Clear category list and show empty state
                categoryAdapter.updateCategories(new ArrayList<>());
                if (isCategoryExpanded) {
                    categoryEmptyText.setVisibility(View.VISIBLE);
                    categoryEmptyText.setText("Unable to load budget data");
                }
                
                Toast.makeText(MainActivity.this, 
                        "Failed to load budgets: " + error, 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Force a complete refresh of budget data by clearing cache first
     * Use this when you need to ensure fresh data (e.g., after creating new budgets)
     */
    private void forceRefreshBudgets() {
        // Show loading state immediately
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }
        tvTotalSpent.setText("Total Spent: Refreshing...");
        tvRemaining.setText("Remaining: Refreshing...");
        categoryCount.setText("...");
        
        // Note: clearPersistence() can only be called when Firestore is not active
        // Instead, we'll use Source.SERVER which bypasses cache
        // and add a small delay to ensure Firestore has time to sync
        
        // Wait a moment for any pending Firestore operations to complete
        new Thread(() -> {
            try {
                Thread.sleep(300);
                runOnUiThread(this::loadBudgetTotals);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                runOnUiThread(this::loadBudgetTotals);
            }
        }).start();
    }

    /**
     * Calculate aggregate totals from budgets that are active in the current period
     * @param budgets list of all user budgets
     */
    private void calculateAndDisplayTotals(List<Budget> budgets) {
        DateManager dateManager = DateManager.getInstance(this);
        long currentTime = dateManager.getCurrentTimeMillis();

        double totalBudgeted = 0.0;
        double totalSpent = 0.0;
        Map<String, Double> spentByCategory = new HashMap<>();
        Map<String, Double> budgetByCategory = new HashMap<>();
        
        // Filter budgets that are active in the current period
        for (Budget budget : budgets) {
            boolean isActive = isInCurrentPeriod(budget, currentTime);
            
            if (isActive) {
                // Update budget status based on current time
                budget.updateStatus();

                totalBudgeted += budget.getTotalAmount();
                totalSpent += budget.getCurrentSpent();

                // Aggregate by category
                String category = budget.getCategory();
                spentByCategory.put(category,
                        spentByCategory.getOrDefault(category, 0.0)
                                + budget.getCurrentSpent());
                budgetByCategory.put(category,
                        budgetByCategory.getOrDefault(category, 0.0)
                                + budget.getTotalAmount());
            }
            renderCategoryPie(spentByCategory);
            renderBudgetBar(spentByCategory);
        }

        double totalRemaining = totalBudgeted - totalSpent;

        renderCategoryPie(spentByCategory);
        renderBudgetBar(spentByCategory);

        // Update summary UI
        tvTotalSpent.setText(String.format(Locale.getDefault(),
                "Total Spent: $%.2f", totalSpent));
        tvRemaining.setText(String.format(Locale.getDefault(),
                "Remaining: $%.2f", totalRemaining));

        // Update category breakdown
        updateCategoryBreakdown(spentByCategory, budgetByCategory);
    }

    /**
     * Update the category breakdown RecyclerView with current budget data
     * @param spentByCategory map of category names to spent amounts
     * @param budgetByCategory map of category names to budgeted amounts
     */
    private void updateCategoryBreakdown(Map<String, Double> spentByCategory,
                                         Map<String, Double> budgetByCategory) {
        List<CategoryBudgetAdapter.CategoryBudgetItem> categoryItems = new ArrayList<>();
        
        // Build category items from the maps
        for (Map.Entry<String, Double> entry : spentByCategory.entrySet()) {
            String category = entry.getKey();
            double spent = entry.getValue();
            double budgeted = budgetByCategory.getOrDefault(category, 0.0);
            
            categoryItems.add(new CategoryBudgetAdapter.CategoryBudgetItem(
                    category, spent, budgeted));
        }
        
        // Update the adapter
        categoryAdapter.updateCategories(categoryItems);
        
        // Fix RecyclerView height so all items render
        // This is needed because wrap_content inside ScrollView doesn't measure correctly
        categoryRecyclerView.post(() -> setRecyclerViewHeight(categoryRecyclerView));
        
        // Update category count
        categoryCount.setText(String.valueOf(categoryItems.size()));
        
        // Update empty state visibility
        if (isCategoryExpanded) {
            categoryEmptyText.setVisibility(categoryItems.isEmpty() 
                    ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Check if a budget is active in the current period based on DateManager's date
     * Respects weekly/monthly rollovers
     *
     * @param budget the budget to check
     * @param currentTime current time from DateManager
     * @return true if budget is active in current period
     */
    private boolean isInCurrentPeriod(Budget budget, long currentTime) {
        long startDate = budget.getStartDate();
        long endDate = budget.getEndDate();

        // Check if current time is within the budget's original period
        if (currentTime >= startDate && currentTime <= endDate) {
            return true;
        }

        // Check for rollovers if budget period has passed
        if (currentTime > endDate) {
            String frequency = budget.getFrequency();
            if ("weekly".equalsIgnoreCase(frequency)) {
                // Check if we're in a rolled-over weekly period
                return isInRolledOverPeriod(startDate, currentTime, 7);
            } else if ("monthly".equalsIgnoreCase(frequency)) {
                // Check if we're in a rolled-over monthly period
                return isInRolledOverPeriod(startDate, currentTime, 30);
            }
        }

        return false;
    }

    /**
     * Check if current time is in a rolled-over period
     *
     * @param originalStart original start date
     * @param currentTime current time
     * @param periodDays number of days in the period (7 for weekly, 30 for monthly)
     * @return true if in a rolled-over period
     */
    private boolean isInRolledOverPeriod(long originalStart, long currentTime, int periodDays) {
        long periodMillis = periodDays * 24L * 60L * 60L * 1000L;

        // Calculate how many periods have passed
        long timeSinceStart = currentTime - originalStart;
        long periodsElapsed = timeSinceStart / periodMillis;

        // Calculate the current period's boundaries
        long currentPeriodStart = originalStart + (periodsElapsed * periodMillis);
        long currentPeriodEnd = currentPeriodStart + periodMillis;

        return currentTime >= currentPeriodStart && currentTime <= currentPeriodEnd;
    }

    /**
     * Fix RecyclerView height when it's inside a ScrollView with wrap_content.
     * Sets a fixed height based on the number of items to avoid measurement issues.
     * 
     * @param recyclerView the RecyclerView to fix
     */
    private void setRecyclerViewHeight(androidx.recyclerview.widget.RecyclerView recyclerView) {
        androidx.recyclerview.widget.RecyclerView.Adapter adapter = recyclerView.getAdapter();
        if (adapter == null || adapter.getItemCount() == 0) {
            return;
        }

        // Each category item is approximately 160dp tall (CardView + padding + content + margins)
        // Calculate total height needed for all items
        int itemCount = adapter.getItemCount();
        float density = getResources().getDisplayMetrics().density;
        int itemHeightDp = 160; // Approximate height per item in dp (increased to prevent cutoff)
        int totalHeightPx = (int) (itemCount * itemHeightDp * density);
        
        // Add RecyclerView padding
        totalHeightPx += recyclerView.getPaddingTop() + recyclerView.getPaddingBottom();
        
        // Set the calculated height
        android.view.ViewGroup.LayoutParams params = recyclerView.getLayoutParams();
        params.height = totalHeightPx;
        recyclerView.setLayoutParams(params);
    }

    private void renderCategoryPie(Map<String, Double> spentByCategory) {
        if (pieChart == null) {
            return;
        }
        java.util.ArrayList<com.github.mikephil.charting.data.PieEntry> es =
                new java.util.ArrayList<>();
        for (Map.Entry<String, Double> e : spentByCategory.entrySet()) {
            float v = e.getValue() == null ? 0f : e.getValue().floatValue();
            if (v > 0f) {
                es.add(new com.github.mikephil.charting.data.PieEntry(v, e.getKey()));
            }
        }
        pieChart.setData(new com.github.mikephil.charting.data.PieData(
                new com.github.mikephil.charting.data.PieDataSet(es, "Spent by Category")));
        pieChart.getDescription().setEnabled(false);
        pieChart.invalidate();
    }

    private void renderBudgetBar(Map<String, Double> spentByCategory) {
        if (barChart == null) {
            return;
        }
        java.util.ArrayList<com.github.mikephil.charting.data.BarEntry> es =
                new java.util.ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Double> entry : spentByCategory.entrySet()) {
            Float v = entry.getValue() == null
                    ? 0f : entry.getValue().floatValue();
            if (v > 0f) {
                es.add(new com.github.mikephil.charting.data.BarEntry(i++, v));
            }
        }
        barChart.setData(new com.github.mikephil.charting.data.BarData(
                new com.github.mikephil.charting.data.BarDataSet(es, "Spent")));
        barChart.getDescription().setEnabled(false);
        barChart.invalidate();
    }
}
