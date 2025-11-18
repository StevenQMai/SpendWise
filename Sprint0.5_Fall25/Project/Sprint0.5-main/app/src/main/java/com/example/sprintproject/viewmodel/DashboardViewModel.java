package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.BudgetRepository;
import com.example.sprintproject.repository.ExpenseRepository;
import com.example.sprintproject.repository.SavingsCircleRepository;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for Dashboard/MainActivity
 * Handles all data fetching, processing, and chart data preparation
 * Maintains MVVM separation by keeping all business logic here
 */
public class DashboardViewModel extends ViewModel {
    
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final SavingsCircleRepository circleRepository;
    
    // Real-time listeners
    private ListenerRegistration budgetListener;
    private ListenerRegistration expenseListener;
    private ListenerRegistration circleListener;
    
    // Current time for filtering
    private long currentTimeMillis = System.currentTimeMillis();
    
    // Category color mapping for consistent colors across charts
    private final Map<String, Integer> categoryColorMap = new HashMap<>();
    private final int[] availableColors = {
        0xFFE57373, // Red
        0xFF81C784, // Green  
        0xFF64B5F6, // Blue
        0xFFFFD54F, // Yellow
        0xFFBA68C8, // Purple
        0xFFFF8A65, // Orange
        0xFF4DB6AC, // Teal
        0xFFA1887F, // Brown
        0xFF90A4AE, // Blue Grey
        0xFFF06292  // Pink
    };
    private int nextColorIndex = 0;
    
    // LiveData for UI observation
    private final MutableLiveData<List<PieEntry>> pieChartData =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<BarEntry>> barChartData =
            new MutableLiveData<>(new ArrayList<>()); // Spent data
    private final MutableLiveData<List<BarEntry>> barChartBudgetData =
            new MutableLiveData<>(new ArrayList<>()); // Budget data
    private final MutableLiveData<List<String>> barChartLabels =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Integer>> chartColors =
            new MutableLiveData<>(new ArrayList<>()); // Pie chart colors
    private final MutableLiveData<List<Integer>> barChartColors =
            new MutableLiveData<>(new ArrayList<>()); // Bar chart colors (separate)
    private final MutableLiveData<Double> totalSpent = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> totalRemaining = new MutableLiveData<>(0.0);
    private final MutableLiveData<Map<String, CategoryBudgetData>> categoryBreakdown =
            new MutableLiveData<>(new HashMap<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<List<SavingsCircle>> savingsCircles =
            new MutableLiveData<>(new ArrayList<>());
    
    public DashboardViewModel() {
        budgetRepository = BudgetRepository.getInstance();
        expenseRepository = ExpenseRepository.getInstance();
        circleRepository = SavingsCircleRepository.getInstance();
    }
    
    // Getters for LiveData
    public LiveData<List<PieEntry>> getPieChartData() {
        return pieChartData;
    }
    
    public LiveData<List<BarEntry>> getBarChartData() {
        return barChartData;
    }
    
    public LiveData<List<BarEntry>> getBarChartBudgetData() {
        return barChartBudgetData;
    }
    
    public LiveData<List<String>> getBarChartLabels() {
        return barChartLabels;
    }
    
    public LiveData<List<Integer>> getChartColors() {
        return chartColors;
    }
    
    public LiveData<List<Integer>> getBarChartColors() {
        return barChartColors;
    }
    
    public LiveData<Double> getTotalSpent() {
        return totalSpent;
    }
    
    public LiveData<Double> getTotalRemaining() {
        return totalRemaining;
    }
    
    public LiveData<Map<String, CategoryBudgetData>> getCategoryBreakdown() {
        return categoryBreakdown;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<List<SavingsCircle>> getSavingsCircles() {
        return savingsCircles;
    }
    
    /**
     * Load dashboard data for the given time period
     * Sets up real-time listeners for automatic updates
     * @param currentTimeMillis current time from DateManager
     */
    public void loadDashboardData(long currentTimeMillis) {
        this.currentTimeMillis = currentTimeMillis;
        isLoading.setValue(true);
        errorMessage.setValue(null);
        
        // Check if user has any data, seed if empty
        checkAndSeedData();
        
        // Remove old listeners if they exist
        removeListeners();
        
        // Set up real-time listener for budgets
        budgetListener = budgetRepository.addBudgetListener(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                // Also fetch expenses to calculate real spending
                loadExpensesAndProcessData(budgets);
            }
            
            @Override
            public void onError(String error) {
                errorMessage.setValue("Failed to load budgets: " + error);
                isLoading.setValue(false);
                setEmptyData();
            }
        });
        
        // Listener for expenses that gets updated in real time
        expenseListener = expenseRepository.addExpenseListener(
                new ExpenseRepository.ExpenseCallback() {
                    @Override
                    public void onSuccess(List<Expense> expenses) {
                        budgetRepository.getBudgetsSorted(
                                new BudgetRepository.BudgetCallback() {
                                    @Override
                                    public void onSuccess(List<Budget> budgets) {
                                        processBudgetDataWithExpenses(budgets,
                                                expenses,
                                                DashboardViewModel.this.currentTimeMillis);
                                        isLoading.setValue(false);
                                    }
                                    
                                    @Override
                                    public void onError(String error) {
                                        processBudgetDataWithExpenses(new ArrayList<>(),
                                                expenses,
                                                DashboardViewModel.this.currentTimeMillis);
                                        isLoading.setValue(false);
                                    }
                                });
                    }
                    
                    @Override
                    public void onError(String error) {
                        // If expense listener fails, budget listener will handle updates
                    }
                });
    }
    
    /**
     * Load expenses and combine with budget data for accurate calculations
     * @param budgets List of Budget objects
     */
    private void loadExpensesAndProcessData(List<Budget> budgets) {
        expenseRepository.getExpensesSorted(new ExpenseRepository.ExpenseCallback() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                processBudgetDataWithExpenses(budgets, expenses,
                        DashboardViewModel.this.currentTimeMillis);
                isLoading.setValue(false);
            }
            
            @Override
            public void onError(String error) {
                // If expenses fail to load, use budget currentSpent values as fallback
                processBudgetData(budgets, DashboardViewModel.this.currentTimeMillis);
                isLoading.setValue(false);
            }
        });
    }
    
    /**
     * Load savings circles for the current user
     * Fetches user circles and updates LiveData
     */
    private void loadSavingsCircles() {
        circleRepository.getUserCircles(new SavingsCircleRepository.CircleCallback() {
            @Override
            public void onSuccess(List<SavingsCircle> circles) {
                savingsCircles.setValue(circles);
            }
            
            @Override
            public void onError(String error) {
                // Circles are optional, don't block dashboard loading
                savingsCircles.setValue(new ArrayList<>());
            }
        });
    }
    
    /**
     * Check if user has data, if not seed with sample data
     */
    private void checkAndSeedData() {
        budgetRepository.hasBudgets(hasBudgets -> {
            if (!hasBudgets) {
                // No budgets exist, add sample data
                budgetRepository.addSampleBudgets(new BudgetRepository.OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        // Sample budgets added
                    }
                    
                    @Override
                    public void onError(String error) {
                        // Failed to add samples, not critical
                    }
                });
                
                expenseRepository.addSampleExpenses(new ExpenseRepository.OperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        // Sample expenses added
                    }
                    
                    @Override
                    public void onError(String error) {
                        // Failed to add samples, not critical
                    }
                });
            }
        });
    }
    
    /**
     * Remove real-time listeners
     */
    private void removeListeners() {
        if (budgetListener != null) {
            budgetListener.remove();
            budgetListener = null;
        }
        if (expenseListener != null) {
            expenseListener.remove();
            expenseListener = null;
        }
        if (circleListener != null) {
            circleListener.remove();
            circleListener = null;
        }
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        // Clean up listeners when ViewModel is destroyed
        removeListeners();
    }
    
    /**
     * Process budget data and compute all dashboard metrics
     * @param budgets List of Budget objects
     * @param currentTimeMillis Current timestamp in milliseconds
     */
    private void processBudgetData(List<Budget> budgets, long currentTimeMillis) {
        double totalBudgeted = 0.0;
        double totalSpentAmount = 0.0;
        Map<String, Double> spentByCategory = new HashMap<>();
        Map<String, Double> budgetByCategory = new HashMap<>();
        
        // Filter budgets that are active in the current period
        for (Budget budget : budgets) {
            boolean isActive = isInCurrentPeriod(budget, currentTimeMillis);
            
            if (isActive) {
                budget.updateStatus();
                
                totalBudgeted += budget.getTotalAmount();
                totalSpentAmount += budget.getCurrentSpent();
                
                String category = budget.getCategory();
                double spent = budget.getCurrentSpent();
                double budgeted = budget.getTotalAmount();
                
                // Aggregate by category (multiple budgets can have same category)
                spentByCategory.put(category, 
                    spentByCategory.getOrDefault(category, 0.0) + spent);
                budgetByCategory.put(category,
                    budgetByCategory.getOrDefault(category, 0.0) + budgeted);
            }
        }
        
        // Build category data map from aggregated values
        Map<String, CategoryBudgetData> categoryData = new HashMap<>();
        for (String category : spentByCategory.keySet()) {
            double spent = spentByCategory.getOrDefault(category, 0.0);
            double budgeted = budgetByCategory.getOrDefault(category, 0.0);
            categoryData.put(category, new CategoryBudgetData(category, spent, budgeted));
        }
        
        double totalRemainingAmount = totalBudgeted - totalSpentAmount;
        
        // Update LiveData
        totalSpent.postValue(totalSpentAmount);
        totalRemaining.postValue(totalRemainingAmount);
        categoryBreakdown.postValue(categoryData);
        
        // Prepare chart data
        preparePieChartData(spentByCategory);
        prepareBarChartData(spentByCategory, budgetByCategory);
    }
    
    /**
     * Process budget data WITH actual expense calculations
     * - Pie chart: Shows expenses from current month only
     * - Bar chart: Shows budget.currentSpent (spending linked to active budgets) vs budget amount
     * @param budgets List of Budget objects
     * @param expenses List of Expense objects
     * @param currentTimeMillis Current timestamp in milliseconds
     */
    private void processBudgetDataWithExpenses(List<Budget> budgets, List<Expense> expenses,
                                               long currentTimeMillis) {
        double totalBudgeted = 0.0;
        double totalBudgetedForRemaining = 0.0; // Only budgets that haven't ended
        Map<String, Double> spentByCategory = new HashMap<>(); // Current month spending
        Map<String, Double> totalSpentByCategory = new HashMap<>(); // Budget's currentSpent
        Map<String, Double> budgetByCategory = new HashMap<>();
        
        // Track individual budgets for bar chart (not aggregated by category)
        List<Budget> activeBudgets = new ArrayList<>();
        
        // Get current month's start and end timestamps for expense filtering
        long[] currentMonthRange = getCurrentMonthRange(currentTimeMillis);
        long monthStart = currentMonthRange[0];
        long monthEnd = currentMonthRange[1];
        
        android.util.Log.d("DashboardViewModel", "=== PROCESSING BUDGETS ===");
        android.util.Log.d("DashboardViewModel", "Current time: " + currentTimeMillis);
        android.util.Log.d("DashboardViewModel", "Month range: " + monthStart + " to " + monthEnd);
        
        // Process ALL budgets that haven't ended yet (for bar chart and remaining calculation)
        for (Budget budget : budgets) {
            // Include budget if it hasn't ended yet
            if (currentTimeMillis <= budget.getEndDate()) {
                budget.updateStatus();
                
                String category = budget.getCategory();
                double budgeted = budget.getTotalAmount();
                double currentSpent = budget.getCurrentSpent();
                
                android.util.Log.d("DashboardViewModel", "Active Budget - Category: "
                        + category + ", Amount: " + budgeted + ", CurrentSpent: "
                        + currentSpent + ", EndDate: " + budget.getEndDate());
                
                totalBudgeted += budgeted;
                totalBudgetedForRemaining += budgeted;
                
                // Store individual budget for bar chart
                activeBudgets.add(budget);
                
                // Aggregate budgets by category (for pie chart and category breakdown)
                budgetByCategory.put(category,
                    budgetByCategory.getOrDefault(category, 0.0) + budgeted);
                
                // Aggregate budget's currentSpent by category (for category breakdown)
                totalSpentByCategory.put(category,
                    totalSpentByCategory.getOrDefault(category, 0.0) + currentSpent);
                
                // Initialize current month spent to 0 for all budget categories
                if (!spentByCategory.containsKey(category)) {
                    spentByCategory.put(category, 0.0);
                }
            }
        }
        
        android.util.Log.d("DashboardViewModel", "=== PROCESSING EXPENSES ===");
        
        // Calculate spending from expenses (for pie chart - current month only)
        for (Expense expense : expenses) {
            long expenseTime = expense.getTimestamp();
            String expenseCategory = expense.getCategory();
            double amount = expense.getAmount();
            
            android.util.Log.d("DashboardViewModel", "Expense - Category: " + expenseCategory
                    + ", Amount: " + amount + ", Time: " + expenseTime
                    + ", InCurrentMonth: " + (expenseTime >= monthStart
                    && expenseTime <= monthEnd) + ", HasActiveBudget: "
                    + budgetByCategory.containsKey(expenseCategory));
            
            // For pie chart: current month only
            if (expenseTime >= monthStart && expenseTime <= monthEnd) {
                spentByCategory.put(expenseCategory,
                    spentByCategory.getOrDefault(expenseCategory, 0.0) + amount);
            }
        }
        
        android.util.Log.d("DashboardViewModel", "=== FINAL TOTALS ===");
        for (String category : budgetByCategory.keySet()) {
            android.util.Log.d("DashboardViewModel", "Category: " + category
                    + " | Budget: " + budgetByCategory.get(category)
                    + " | Budget CurrentSpent: "
                    + totalSpentByCategory.getOrDefault(category, 0.0)
                    + " | Current Month Spent: "
                    + spentByCategory.getOrDefault(category, 0.0));
        }
        
        // Calculate total spent (from current month expenses only)
        double totalSpentAmount = 0.0;
        for (double spent : spentByCategory.values()) {
            totalSpentAmount += spent;
        }
        
        // Build category data map from aggregated values
        // Use TOTAL (all-time) spending for category breakdown display
        Map<String, CategoryBudgetData> categoryData = new HashMap<>();
        
        // Include all budget categories with their total (all-time) spending
        for (String category : budgetByCategory.keySet()) {
            double totalSpent = totalSpentByCategory.getOrDefault(category, 0.0);
            double budgeted = budgetByCategory.getOrDefault(category, 0.0);
            categoryData.put(category, new CategoryBudgetData(category, totalSpent, budgeted));
        }
        
        // Also include any spending categories that don't have active budgets
        for (String category : totalSpentByCategory.keySet()) {
            if (!categoryData.containsKey(category)) {
                double totalSpent = totalSpentByCategory.get(category);
                categoryData.put(category, new CategoryBudgetData(category, totalSpent, 0.0));
            }
        }
        
        double totalRemainingAmount = totalBudgetedForRemaining - totalSpentAmount;
        
        // Update LiveData
        totalSpent.postValue(totalSpentAmount);
        totalRemaining.postValue(totalRemainingAmount);
        categoryBreakdown.postValue(categoryData);
        
        // Prepare chart data
        preparePieChartData(spentByCategory); // Current month for pie
        prepareBarChartDataIndividual(activeBudgets);
        // Show individual budgets in bar chart (not aggregated)
    }
    
    /**
     * Get the start and end timestamps for the current month
     * @param currentTime the current time in milliseconds
     * @return array with [startOfMonth, endOfMonth] in milliseconds
     */
    private long[] getCurrentMonthRange(long currentTime) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(currentTime);
        
        // Set to first day of month at 00:00:00
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long monthStart = cal.getTimeInMillis();
        
        // Set to last day of month at 23:59:59
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long monthEnd = cal.getTimeInMillis();
        
        return new long[]{monthStart, monthEnd};
    }
    
    /**
     * Check if an expense falls within a budget's active period
     * @param expense Expense to check
     * @param budget Budget to check against
     * @param currentTime Current timestamp
     * @return true if expense is in budget period
     */
    private boolean isExpenseInBudgetPeriod(Expense expense, Budget budget, long currentTime) {
        long expenseTime = expense.getTimestamp();
        long startDate = budget.getStartDate();
        long endDate = budget.getEndDate();
        
        // Check if expense is in the original budget period
        if (expenseTime >= startDate && expenseTime <= endDate) {
            return true;
        }
        
        // Check if expense is in a rolled-over period
        String frequency = budget.getFrequency();
        if ("weekly".equalsIgnoreCase(frequency)) {
            return isTimeInRolledOverPeriod(expenseTime, startDate, currentTime, 7);
        } else if ("monthly".equalsIgnoreCase(frequency)) {
            return isTimeInRolledOverPeriod(expenseTime, startDate, currentTime, 30);
        }
        
        return false;
    }
    
    /**
     * Check if a timestamp is in any rolled-over period up to currentTime
     * @param timestamp Timestamp to check
     * @param originalStart Original start timestamp
     * @param currentTime Current timestamp
     * @param periodDays Period length in days
     * @return true if timestamp is in rolled-over period
     */
    private boolean isTimeInRolledOverPeriod(long timestamp, long originalStart,
                                             long currentTime, int periodDays) {
        long periodMillis = periodDays * 24L * 60L * 60L * 1000L;
        
        // Find which period the timestamp falls into
        if (timestamp < originalStart) {
            return false;
        }
        
        long timeSinceStart = timestamp - originalStart;
        long periodIndex = timeSinceStart / periodMillis;
        
        // Calculate the boundaries of that period
        long periodStart = originalStart + (periodIndex * periodMillis);
        long periodEnd = periodStart + periodMillis;
        
        // Check if timestamp is within that period
        return timestamp >= periodStart && timestamp <= periodEnd;
    }
    
    /**
     * Prepare pie chart data from spending by category
     * @param spentByCategory Map of category to spent amount
     */
    private void preparePieChartData(Map<String, Double> spentByCategory) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        
        for (Map.Entry<String, Double> entry : spentByCategory.entrySet()) {
            float value = entry.getValue().floatValue();
            if (value > 0f) {
                String category = entry.getKey();
                entries.add(new PieEntry(value, category));
                
                // Assign consistent color for this category
                if (!categoryColorMap.containsKey(category)) {
                    categoryColorMap.put(category,
                            availableColors[nextColorIndex % availableColors.length]);
                    nextColorIndex++;
                }
                colors.add(categoryColorMap.get(category));
            }
        }
        
        pieChartData.postValue(entries);
        chartColors.postValue(colors);
    }
    
    /**
     * Prepare overlaid bar chart data - shows TOTAL SPENT (solid) overlaid on
     * TOTAL BUDGET (opaque). Creates two separate bar datasets that will be
     * rendered on top of each other
     * @param totalSpentByCategory Map of category to total spent
     * @param budgetByCategory Map of category to budget
     */
    private void prepareBarChartData(Map<String, Double> totalSpentByCategory,
                                     Map<String, Double> budgetByCategory) {
        List<BarEntry> spentEntries = new ArrayList<>();
        List<BarEntry> budgetEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        
        int index = 0;
        
        // Process all budget categories that haven't ended yet
        for (Map.Entry<String, Double> budgetEntry : budgetByCategory.entrySet()) {
            String category = budgetEntry.getKey();
            float budgeted = budgetEntry.getValue().floatValue();
            float totalSpent = totalSpentByCategory.getOrDefault(category, 0.0).floatValue();
            
            if (budgeted > 0f) {
                // Create separate entries for budget (background) and spent (foreground)
                budgetEntries.add(new BarEntry(index, budgeted));
                spentEntries.add(new BarEntry(index, totalSpent));
                labels.add(category);
                
                // Assign color if not already assigned
                if (!categoryColorMap.containsKey(category)) {
                    categoryColorMap.put(category,
                            availableColors[nextColorIndex % availableColors.length]);
                    nextColorIndex++;
                }
                colors.add(categoryColorMap.get(category));
                
                index++;
            }
        }
        
        barChartBudgetData.postValue(budgetEntries); // Background bars (opaque)
        barChartData.postValue(spentEntries); // Foreground bars (solid)
        barChartLabels.postValue(labels);
        // Update colors for bar chart
        if (!colors.isEmpty()) {
            barChartColors.postValue(colors);
        }
    }
    
    /**
     * Prepare bar chart data showing individual budgets (not aggregated by category)
     * This allows multiple budgets per category to be displayed separately
     * @param budgets List of active Budget objects
     */
    private void prepareBarChartDataIndividual(List<Budget> budgets) {
        List<BarEntry> spentEntries = new ArrayList<>();
        List<BarEntry> budgetEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        
        int index = 0;
        
        // Process each budget individually
        for (Budget budget : budgets) {
            String category = budget.getCategory();
            String budgetTitle = budget.getBudgetTitle();
            float budgeted = (float) budget.getTotalAmount();
            float spent = (float) budget.getCurrentSpent();
            
            if (budgeted > 0f) {
                // Create separate entries for budget (background) and spent (foreground)
                budgetEntries.add(new BarEntry(index, budgeted));
                spentEntries.add(new BarEntry(index, spent));
                
                // Use budget title as label (truncate if too long)
                String label = budgetTitle.length() > 12 
                    ? budgetTitle.substring(0, 12) + "..." 
                    : budgetTitle;
                labels.add(label);
                
                // Assign color based on category (consistent colors for same category)
                if (!categoryColorMap.containsKey(category)) {
                    categoryColorMap.put(category,
                            availableColors[nextColorIndex % availableColors.length]);
                    nextColorIndex++;
                }
                colors.add(categoryColorMap.get(category));
                
                index++;
            }
        }
        
        barChartBudgetData.postValue(budgetEntries); // Background bars (opaque)
        barChartData.postValue(spentEntries); // Foreground bars (solid)
        barChartLabels.postValue(labels);
        // Update colors for bar chart
        if (!colors.isEmpty()) {
            barChartColors.postValue(colors);
        }
    }
    
    /**
     * Check if a budget is active in the current period
     * @param budget Budget to check
     * @param currentTime Current timestamp
     * @return true if budget is in current period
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
                return isInRolledOverPeriod(startDate, currentTime, 7);
            } else if ("monthly".equalsIgnoreCase(frequency)) {
                return isInRolledOverPeriod(startDate, currentTime, 30);
            }
        }
        
        return false;
    }
    
    /**
     * Check if current time is in a rolled-over period
     * @param originalStart Original start timestamp
     * @param currentTime Current timestamp
     * @param periodDays Period length in days
     * @return true if in rolled-over period
     */
    private boolean isInRolledOverPeriod(long originalStart, long currentTime, int periodDays) {
        long periodMillis = periodDays * 24L * 60L * 60L * 1000L;
        long timeSinceStart = currentTime - originalStart;
        long periodsElapsed = timeSinceStart / periodMillis;
        long currentPeriodStart = originalStart + (periodsElapsed * periodMillis);
        long currentPeriodEnd = currentPeriodStart + periodMillis;
        
        return currentTime >= currentPeriodStart && currentTime <= currentPeriodEnd;
    }
    
    /**
     * Set empty data when loading fails
     */
    private void setEmptyData() {
        pieChartData.postValue(new ArrayList<>());
        barChartData.postValue(new ArrayList<>());
        barChartLabels.postValue(new ArrayList<>());
        totalSpent.postValue(0.0);
        totalRemaining.postValue(0.0);
        categoryBreakdown.postValue(new HashMap<>());
    }
    
    /**
     * Data class for category budget information
     */
    public static class CategoryBudgetData {
        private final String category;
        private final double spent;
        private final double budgeted;
        
        public CategoryBudgetData(String category, double spent, double budgeted) {
            this.category = category;
            this.spent = spent;
            this.budgeted = budgeted;
        }
        
        public String getCategory() {
            return category;
        }
        
        public double getSpent() {
            return spent;
        }
        
        public double getBudgeted() {
            return budgeted;
        }
        
        public double getRemaining() {
            return budgeted - spent;
        }
    }
}
