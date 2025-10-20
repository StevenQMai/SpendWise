package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.repository.BudgetRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.widget.Button;
import com.example.sprintproject.util.AppUtils;
import com.example.sprintproject.util.DateManager;

import android.app.DatePickerDialog;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;



public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private TextView tvCurrentDate;
    private TextView tvTotalSpent;
    private TextView tvRemaining;
    private TextView tvByCategory;
    private SimpleDateFormat dateFormat;
    private BudgetRepository budgetRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        setupBottomNavigation();

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            AppUtils.logoutAndRestart(this);
        });

        ImageButton btnCalendar = findViewById(R.id.btnCalendar);
        tvCurrentDate = findViewById(R.id.tvCurrentDate);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvRemaining = findViewById(R.id.tvRemaining);
        tvByCategory = findViewById(R.id.tvByCategory);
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

        // Load initial budget totals
        loadBudgetTotals();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update date display when returning to this activity
        if (tvCurrentDate != null && dateFormat != null) {
            DateManager dateManager = DateManager.getInstance(this);
            updateDateDisplay(tvCurrentDate, dateFormat, dateManager);
        }
        // Refresh budget totals when returning to this activity
        loadBudgetTotals();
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
     */
    private void loadBudgetTotals() {
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                calculateAndDisplayTotals(budgets);
            }

            @Override
            public void onError(String error) {
                // Show error state
                tvTotalSpent.setText("Total Spent: Error loading");
                tvRemaining.setText("Remaining: Error loading");
                tvByCategory.setText("Unable to load budget data");
            }
        });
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
            if (isInCurrentPeriod(budget, currentTime)) {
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
        }

        double totalRemaining = totalBudgeted - totalSpent;

        // Update UI
        tvTotalSpent.setText(String.format(Locale.getDefault(),
                "Total Spent: $%.2f", totalSpent));
        tvRemaining.setText(String.format(Locale.getDefault(),
                "Remaining: $%.2f", totalRemaining));

        // Build category breakdown
        StringBuilder categoryBreakdown = new StringBuilder("By Category:\n");
        if (spentByCategory.isEmpty()) {
            categoryBreakdown.append("No active budgets for this period");
        } else {
            for (Map.Entry<String, Double> entry : spentByCategory.entrySet()) {
                String category = entry.getKey();
                double spent = entry.getValue();
                double budgeted = budgetByCategory.getOrDefault(category, 0.0);
                double remaining = budgeted - spent;

                categoryBreakdown.append(String.format(Locale.getDefault(),
                        "\n%s: $%.2f / $%.2f (Remaining: $%.2f)",
                        category, spent, budgeted, remaining));
            }
        }

        tvByCategory.setText(categoryBreakdown.toString());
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
                return isInRolledOverPeriod(startDate, endDate, currentTime, 7);
            } else if ("monthly".equalsIgnoreCase(frequency)) {
                // Check if we're in a rolled-over monthly period
                return isInRolledOverPeriod(startDate, endDate, currentTime, 30);
            }
        }

        return false;
    }

    /**
     * Check if current time is in a rolled-over period
     *
     * @param originalStart original start date
     * @param originalEnd original end date
     * @param currentTime current time
     * @param periodDays number of days in the period (7 for weekly, 30 for monthly)
     * @return true if in a rolled-over period
     */
    private boolean isInRolledOverPeriod(long originalStart, long originalEnd,
                                         long currentTime, int periodDays) {
        long periodMillis = periodDays * 24L * 60L * 60L * 1000L;

        // Calculate how many periods have passed
        long timeSinceStart = currentTime - originalStart;
        long periodsElapsed = timeSinceStart / periodMillis;

        // Calculate the current period's boundaries
        long currentPeriodStart = originalStart + (periodsElapsed * periodMillis);
        long currentPeriodEnd = currentPeriodStart + periodMillis;

        return currentTime >= currentPeriodStart && currentTime <= currentPeriodEnd;
    }
}
