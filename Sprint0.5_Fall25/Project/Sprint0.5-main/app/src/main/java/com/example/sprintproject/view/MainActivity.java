package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Intent;
import android.os.Bundle;

import com.example.sprintproject.R;
import com.example.sprintproject.repository.UserRepository;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.DashboardViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;

import com.example.sprintproject.util.CategoryBudgetAdapter;
import com.example.sprintproject.util.DashboardCircleAdapter;
import com.example.sprintproject.util.DateManager;

import android.app.DatePickerDialog;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;



public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private TextView tvCurrentDate;
    private TextView categoryCount;
    private TextView categoryEmptyText;
    private RecyclerView categoryRecyclerView;
    private CategoryBudgetAdapter categoryAdapter;
    private ImageView categoryDropdownIcon;
    private View categoryDivider;
    private SimpleDateFormat dateFormat;
    private DashboardViewModel viewModel;
    private boolean isCategoryExpanded = false;
    private PieChart pieChart;
    private BarChart barChart;
    private RecyclerView savingsCirclesRecyclerView;
    private DashboardCircleAdapter savingsCircleAdapter;
    private TextView emptyCirclesText;
    private boolean isSavingsCirclesExpanded = false;
    private ImageView savingsCirclesDropdownIcon;
    private View savingsCirclesDivider;
    private TextView savingsCirclesCount;
    private ImageView ivProfileIcon;
    private boolean isRecreating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Reset recreation flag only on fresh start (not from saved state)
        if (savedInstanceState == null) {
            isRecreating = false;
        }
        
        // Apply theme before setting content view
        ThemeManager themeManager = ThemeManager.getInstance(this);
        themeManager.applyTheme(this);
        
        setContentView(R.layout.activity_main);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        // Initialize charts
        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        setupBottomNavigation();

        // Profile icon click listener
        ivProfileIcon = findViewById(R.id.ivProfileIcon);
        ivProfileIcon.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
        
        // Set up dark mode toggle
        setupDarkModeToggle();

        // Initialize SwipeRefreshLayout
        SwipeRefreshLayout swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            Toast.makeText(this, "Refreshing dashboard...", Toast.LENGTH_SHORT).show();
            loadDashboardData();
        });

        MaterialCardView dateSelectorCard = findViewById(R.id.dateSelectorCard);
        tvCurrentDate = findViewById(R.id.tvCurrentDate);
        findViewById(R.id.tvTotalSpent);
        findViewById(R.id.tvRemaining);
        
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
        
        // Set up savings circles RecyclerView
        savingsCirclesRecyclerView = findViewById(R.id.savingsCirclesRecyclerView);
        emptyCirclesText = findViewById(R.id.emptyCirclesText);
        LinearLayout savingsCirclesHeader = findViewById(R.id.savingsCirclesHeader);
        savingsCirclesDropdownIcon = findViewById(R.id.savingsCirclesDropdownIcon);
        savingsCirclesDivider = findViewById(R.id.savingsCirclesDivider);
        savingsCirclesCount = findViewById(R.id.savingsCirclesCount);
        savingsCircleAdapter = new DashboardCircleAdapter(this);
        LinearLayoutManager savingsLayoutManager = new LinearLayoutManager(this);
        savingsCirclesRecyclerView.setLayoutManager(savingsLayoutManager);
        savingsCirclesRecyclerView.setAdapter(savingsCircleAdapter);
        savingsCirclesRecyclerView.setHasFixedSize(false);
        
        // Set up collapsible savings circles
        savingsCirclesHeader.setOnClickListener(v -> toggleSavingsCirclesExpanded());
        
        dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

        // Get DateManager instance
        DateManager dateManager = DateManager.getInstance(this);

        // Display current date (custom if set, otherwise system date)
        updateDateDisplay(tvCurrentDate, dateFormat, dateManager);

        // Set up LiveData observers
        setupObservers();

        // Date selector card click listener
        dateSelectorCard.setOnClickListener(v -> {
            Calendar currentDate = dateManager.getCurrentDate();
            new DatePickerDialog(
                    MainActivity.this,
                    (view, y, m, d) -> {
                        // Set custom date in DateManager
                        dateManager.setCustomDate(y, m, d);

                        // Update display
                        updateDateDisplay(tvCurrentDate, dateFormat, dateManager);

                        // Reload dashboard data with new date
                        loadDashboardData();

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
        dateSelectorCard.setOnLongClickListener(v -> {
            dateManager.resetToSystemDate();
            updateDateDisplay(tvCurrentDate, dateFormat, dateManager);
            // Reload dashboard data with system date
            loadDashboardData();
            Toast.makeText(MainActivity.this,
                    "Date reset to system date",
                    Toast.LENGTH_SHORT).show();
            return true;
        });

        // Initial load
        loadDashboardData();
    }

    /**
     * Set up LiveData observers for ViewModel
     */
    private void setupObservers() {
        setupPieChartObservers();
        setupBarChartObservers();
        setupAdditionalObservers();
    }
    
    private void setupAdditionalObservers() {
        setupTotalSpentObserver();
        setupTotalRemainingObserver();
        setupCategoryBreakdownObserver();
        setupSavingsCirclesObserver();
        setupLoadingStateObserver();
        setupErrorObserver();
    }

    /**
     * Setup observer for total spent
     */
    private void setupTotalSpentObserver() {
        TextView tvTotalSpent = findViewById(R.id.tvTotalSpent);
        viewModel.getTotalSpent().observe(this, spent -> {
            if (spent != null) {
                tvTotalSpent.setText(String.format(Locale.getDefault(),
                        "Total Spent: $%.2f", spent));
            }
        });
    }

    /**
     * Setup observer for total remaining
     */
    private void setupTotalRemainingObserver() {
        TextView tvRemaining = findViewById(R.id.tvRemaining);
        viewModel.getTotalRemaining().observe(this, remaining -> {
            if (remaining != null) {
                tvRemaining.setText(String.format(Locale.getDefault(),
                        "Remaining: $%.2f", remaining));
            }
        });
    }

    /**
     * Setup observer for category breakdown
     */
    private void setupCategoryBreakdownObserver() {
        viewModel.getCategoryBreakdown().observe(this, categoryData -> {
            if (categoryData != null) {
                updateCategoryBreakdown(categoryData);
            }
        });
    }

    /**
     * Setup observer for savings circles
     */
    private void setupSavingsCirclesObserver() {
        viewModel.getSavingsCircles().observe(this, circles -> {
            if (circles != null) {
                savingsCircleAdapter.setCircles(circles);
                updateSavingsCirclesVisibility(circles);
            }
        });
    }

    /**
     * Update visibility of savings circles based on state
     * @param circles list of savings circles
     */
    private void updateSavingsCirclesVisibility(List<?> circles) {
        boolean isEmpty = circles.isEmpty();
        savingsCirclesCount.setText(String.valueOf(circles.size()));
        
        if (isSavingsCirclesExpanded) {
            savingsCirclesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            emptyCirclesText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        } else {
            savingsCirclesRecyclerView.setVisibility(View.GONE);
            emptyCirclesText.setVisibility(View.GONE);
        }
    }

    /**
     * Setup observer for loading state
     */
    private void setupLoadingStateObserver() {
        SwipeRefreshLayout swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (swipeRefreshLayout != null) {
                swipeRefreshLayout.setRefreshing(isLoading != null && isLoading);
            }
        });
    }

    /**
     * Setup observer for error messages
     */
    private void setupErrorObserver() {
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupPieChartObservers() {
        viewModel.getPieChartData().observe(this, pieEntries -> 
            tryRenderPieChart(pieEntries, viewModel.getChartColors().getValue()));
        
        viewModel.getChartColors().observe(this, colors -> 
            tryRenderPieChart(viewModel.getPieChartData().getValue(), colors));
    }
    
    private void setupBarChartObservers() {
        viewModel.getBarChartData().observe(this, spentEntries -> tryRenderBarChart());
        viewModel.getBarChartBudgetData().observe(this, budgetEntries -> tryRenderBarChart());
        viewModel.getBarChartLabels().observe(this, labels -> tryRenderBarChart());
        viewModel.getBarChartColors().observe(this, colors -> tryRenderBarChart());
    }
    
    private void tryRenderPieChart(List<PieEntry> pieEntries, List<Integer> colors) {
        if (isPieChartDataValid(pieEntries, colors)) {
            renderCategoryPie(pieEntries, colors);
        } else {
            clearPieChart();
        }
    }
    
    private boolean isPieChartDataValid(List<PieEntry> pieEntries, List<Integer> colors) {
        return pieEntries != null && !pieEntries.isEmpty()
            && colors != null && !colors.isEmpty()
            && colors.size() == pieEntries.size();
    }
    
    private void tryRenderBarChart() {
        List<BarEntry> spentEntries = viewModel.getBarChartData().getValue();
        List<BarEntry> budgetEntries = viewModel.getBarChartBudgetData().getValue();
        List<String> labels = viewModel.getBarChartLabels().getValue();
        List<Integer> colors = viewModel.getBarChartColors().getValue();
        
        if (isBarChartDataValid(spentEntries, budgetEntries, labels, colors)) {
            renderBudgetBar(spentEntries, budgetEntries, labels, colors);
        } else {
            clearBarChart();
        }
    }
    
    private boolean isBarChartDataValid(List<BarEntry> spentEntries, 
                                        List<BarEntry> budgetEntries,
                                        List<String> labels, 
                                        List<Integer> colors) {
        return spentEntries != null && !spentEntries.isEmpty()
            && budgetEntries != null && !budgetEntries.isEmpty()
            && labels != null && !labels.isEmpty()
            && colors != null && !colors.isEmpty()
            && colors.size() == spentEntries.size();
    }

    /**
     * Load dashboard data from ViewModel
     */
    private void loadDashboardData() {
        DateManager dateManager = DateManager.getInstance(this);
        long currentTime = dateManager.getCurrentTimeMillis();
        viewModel.loadDashboardData(currentTime);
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
        
        // Update date display when returning to this activity
        if (tvCurrentDate != null && dateFormat != null) {
            DateManager dateManager = DateManager.getInstance(this);
            updateDateDisplay(tvCurrentDate, dateFormat, dateManager);
        }
        // Reload dashboard data when returning
        loadDashboardData();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Clear activity reference when paused
        com.example.sprintproject.service.BudgetWarningService.getInstance()
            .clearCurrentActivity();
        com.example.sprintproject.service.SavingsCircleWarningService.getInstance()
            .clearCurrentActivity();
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
     * Set up dark mode toggle switch
     */
    private void setupDarkModeToggle() {
        // Don't set up during recreation
        if (isRecreating) {
            return;
        }
        
        ThemeManager themeManager = ThemeManager.getInstance(this);
        SwitchMaterial darkModeSwitch = findViewById(R.id.darkModeSwitch);
        
        // Set initial state based on current theme (before setting listener to prevent trigger)
        boolean isDarkMode = themeManager.getCurrentTheme() == ThemeManager.MODE_DARK;
        
        // Temporarily remove any existing listener to prevent firing during initialization
        darkModeSwitch.setOnCheckedChangeListener(null);
        darkModeSwitch.setChecked(isDarkMode);
        
        // Handle toggle - set listener after initial state is set
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Prevent firing during recreation
            if (isRecreating) {
                return;
            }
            
            int newMode = isChecked ? ThemeManager.MODE_DARK : ThemeManager.MODE_LIGHT;
            themeManager.setTheme(newMode);
            
            // Save to database if user is logged in
            com.google.firebase.auth.FirebaseUser currentUser =
                    FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                String userId = currentUser.getUid();
                String themePreference = isChecked
                        ? ThemeManager.PREFERENCE_DARK : ThemeManager.PREFERENCE_LIGHT;
                
                UserRepository.getInstance().updateUserThemePreference(
                        userId, themePreference,
                    new UserRepository.OperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            // Theme preference saved successfully
                        }
                        
                        @Override
                        public void onError(String error) {
                            // Log error but don't block UI
                            android.util.Log.e("MainActivity",
                                    "Error saving theme preference: " + error);
                        }
                    });
            }
            
            // Remove listener and set flag before recreating to prevent infinite loop
            darkModeSwitch.setOnCheckedChangeListener(null);
            isRecreating = true;
            
            // Apply theme immediately by recreating activity
            // Note: themeManager.setTheme() already calls
            // AppCompatDelegate.setDefaultNightMode() internally
            recreate();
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
     * Toggle the savings circles expanded/collapsed state
     */
    private void toggleSavingsCirclesExpanded() {
        isSavingsCirclesExpanded = !isSavingsCirclesExpanded;
        
        if (isSavingsCirclesExpanded) {
            // Expand
            savingsCirclesRecyclerView.setVisibility(View.VISIBLE);
            emptyCirclesText.setVisibility(savingsCircleAdapter.getItemCount() == 0 
                    ? View.VISIBLE : View.GONE);
            savingsCirclesDivider.setVisibility(View.VISIBLE);
            savingsCirclesDropdownIcon.setRotation(180);
        } else {
            // Collapse
            savingsCirclesRecyclerView.setVisibility(View.GONE);
            emptyCirclesText.setVisibility(View.GONE);
            savingsCirclesDivider.setVisibility(View.GONE);
            savingsCirclesDropdownIcon.setRotation(0);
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
     * Update the category breakdown RecyclerView with current budget data
     * @param categoryData Map of category name to CategoryBudgetData
     */
    private void updateCategoryBreakdown(Map<String,
            DashboardViewModel.CategoryBudgetData> categoryData) {
        List<CategoryBudgetAdapter.CategoryBudgetItem> categoryItems = new ArrayList<>();
        
        // Build category items from the data
        for (DashboardViewModel.CategoryBudgetData data : categoryData.values()) {
            categoryItems.add(new CategoryBudgetAdapter.CategoryBudgetItem(
                    data.getCategory(), data.getSpent(), data.getBudgeted()));
        }
        
        // Update the adapter
        categoryAdapter.updateCategories(categoryItems);
        
        // Fix RecyclerView height so all items render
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
     * Fix RecyclerView height when it's inside a ScrollView with wrap_content.
     * Sets a fixed height based on the number of items to avoid measurement issues.
     * 
     * @param recyclerView the RecyclerView to fix
     */
    private void setRecyclerViewHeight(RecyclerView recyclerView) {
        RecyclerView.Adapter adapter = recyclerView.getAdapter();
        if (adapter == null || adapter.getItemCount() == 0) {
            return;
        }

        int itemCount = adapter.getItemCount();
        float density = getResources().getDisplayMetrics().density;
        int itemHeightDp = 160;
        int totalHeightPx = (int) (itemCount * itemHeightDp * density);
        
        totalHeightPx += recyclerView.getPaddingTop() + recyclerView.getPaddingBottom();
        
        android.view.ViewGroup.LayoutParams params = recyclerView.getLayoutParams();
        params.height = totalHeightPx;
        recyclerView.setLayoutParams(params);
    }

    /**
     * Render pie chart with enhanced styling
     * @param entries List of PieEntry objects
     * @param colors List of colors for pie slices
     */
    private void renderCategoryPie(List<PieEntry> entries, List<Integer> colors) {
        if (pieChart == null || entries == null || entries.isEmpty()
            || colors == null || colors.isEmpty() || colors.size() != entries.size()) {
            return;
        }

        ThemeManager themeManager = ThemeManager.getInstance(this);
        
        PieDataSet dataSet = new PieDataSet(entries, "");
        
        // Set consistent colors from ViewModel
        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(android.graphics.Color.WHITE);
        
        // Create data
        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        
        // Configure chart
        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.setCenterText("Spending");
        pieChart.setCenterTextSize(12f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(45f);
        pieChart.setTransparentCircleRadius(50f);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawEntryLabels(true);
        pieChart.setEntryLabelTextSize(10f);
        pieChart.setEntryLabelColor(themeManager.getChartEntryLabelColor(this));
        
        // Configure legend to show only entry labels (category names), not dataset label
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setWordWrapEnabled(true);
        pieChart.getLegend().setVerticalAlignment(
            com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        pieChart.getLegend().setHorizontalAlignment(
            com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        pieChart.getLegend().setOrientation(
            com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        pieChart.getLegend().setDrawInside(false);
        pieChart.getLegend().setYOffset(10f);
        pieChart.getLegend().setXOffset(0f);
        pieChart.getLegend().setTextSize(12f);
        pieChart.getLegend().setTextColor(themeManager.getChartTextColor(this));
        
        // Animate
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    /**
     * Render stacked bar chart showing spent (bottom) and total budget (top)
     * for each category
     * @param spentEntries List of spent amounts
     * @param budgetEntries List of budget amounts
     * @param labels List of category labels
     * @param colors List of colors for bars
     */
    private void renderBudgetBar(List<BarEntry> spentEntries, List<BarEntry> budgetEntries,
                                 List<String> labels, List<Integer> colors) {
        if (barChart == null || spentEntries == null || spentEntries.isEmpty()
            || budgetEntries == null || budgetEntries.isEmpty()
            || colors == null || colors.isEmpty() || colors.size() != spentEntries.size()) {
            return;
        }

        ThemeManager themeManager = ThemeManager.getInstance(this);
        
        // Create dataset for spent (bottom of stack - solid color)
        BarDataSet spentDataSet = new BarDataSet(spentEntries, "Spent");
        spentDataSet.setColors(colors);
        spentDataSet.setValueTextSize(10f);
        spentDataSet.setValueTextColor(themeManager.getChartTextColor(this));
        spentDataSet.setDrawValues(true);
        
        // Create dataset for budget (top of stack - lighter color)
        BarDataSet budgetDataSet = new BarDataSet(budgetEntries, "Budget");
        List<Integer> budgetColors = new ArrayList<>();
        for (Integer color : colors) {
            budgetColors.add(adjustColorAlpha(color, 0.4f)); // 40% opacity
        }
        budgetDataSet.setColors(budgetColors);
        budgetDataSet.setValueTextSize(10f);
        budgetDataSet.setValueTextColor(themeManager.getChartSecondaryTextColor(this));
        budgetDataSet.setDrawValues(true);
        
        // Create stacked bar data
        BarData data = new BarData(spentDataSet, budgetDataSet);
        data.setBarWidth(0.6f);
        
        // Configure chart
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        
        // Configure X axis
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setPosition(
                com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setGranularity(1f);
        barChart.getXAxis().setGranularityEnabled(true);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getXAxis().setCenterAxisLabels(false);
        barChart.getXAxis().setAxisMinimum(-0.5f);
        barChart.getXAxis().setAxisMaximum(labels.size() - 0.5f);
        barChart.getXAxis().setLabelCount(labels.size(), false);
        barChart.getXAxis().setTextColor(themeManager.getChartTextColor(this));
        
        // Configure Y axis
        barChart.getAxisLeft().setDrawGridLines(true);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setTextColor(themeManager.getChartTextColor(this));
        barChart.getAxisRight().setEnabled(false);
        
        // Configure legend
        barChart.getLegend().setEnabled(true);
        barChart.getLegend().setVerticalAlignment(
            com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        barChart.getLegend().setHorizontalAlignment(
            com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        barChart.getLegend().setOrientation(
            com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        barChart.getLegend().setDrawInside(false);
        barChart.getLegend().setYOffset(10f);
        barChart.getLegend().setTextColor(themeManager.getChartTextColor(this));
        
        // Animate
        barChart.animateY(1000);
        barChart.invalidate();
    }
    
    /**
     * Adjust color alpha (transparency) for opaque effect
     * @param color Original color
     * @param factor Alpha factor (0.0 to 1.0)
     * @return Color with adjusted alpha
     */
    private int adjustColorAlpha(int color, float factor) {
        int alpha = Math.round(255 * factor); // Use fixed alpha based on factor
        int red = android.graphics.Color.red(color);
        int green = android.graphics.Color.green(color);
        int blue = android.graphics.Color.blue(color);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }

    /**
     * Clear pie chart when no data available
     */
    private void clearPieChart() {
        if (pieChart != null) {
            pieChart.clear();
            pieChart.setCenterText("No Data");
            pieChart.invalidate();
        }
    }

    /**
     * Clear bar chart when no data available
     */
    private void clearBarChart() {
        if (barChart != null) {
            barChart.clear();
            barChart.invalidate();
        }
    }
}
