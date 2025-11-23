package com.example.sprintproject.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sprintproject.R;
import com.example.sprintproject.model.Expense;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.model.SavingsCircle;
import com.example.sprintproject.repository.BudgetRepository;
import com.example.sprintproject.repository.SavingsCircleRepository;
import com.example.sprintproject.util.AppUtils;
import com.example.sprintproject.util.DateManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import androidx.lifecycle.ViewModelProvider;
import com.example.sprintproject.viewmodel.ExpenseViewModel;

public class ExpenseCreationActivity extends AppCompatActivity {

    private static final String TAG = "ExpenseCreation";

    private BottomNavigationView bottomNavigation;
    private TextInputEditText etExpenseName;
    private TextInputEditText etAmount;
    private TextInputEditText etDate;
    private TextInputEditText etNotes;
    private AutoCompleteTextView etCategory;
    private AutoCompleteTextView etBudget;
    private AutoCompleteTextView etSavingsCircle;
    private Button btnSave;
    private Button btnCancel;
    @SuppressWarnings("squid:S1450") // Used in setupCategoryDropdown
    private List<String> expenseCategories;
    private List<Budget> availableBudgets;
    private List<SavingsCircle> availableCircles;
    private Budget selectedBudget;
    private SavingsCircle selectedCircle;
    private Calendar selectedDate;
    private ExpenseViewModel expenseViewModel;
    private BudgetRepository budgetRepository;
    private SavingsCircleRepository circleRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_creation);

        expenseViewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);
        budgetRepository = BudgetRepository.getInstance();
        circleRepository = SavingsCircleRepository.getInstance();
        availableBudgets = new ArrayList<>();
        availableCircles = new ArrayList<>();

        expenseViewModel.getOperationResult().observe(this, result -> {
            if (result != null) {
                Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
                if (result.contains("successfully")) {
                    // Navigate back to Expense Log screen
                    Intent intent = new Intent(ExpenseCreationActivity.this,
                            ExpenseLogActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_log);

        initializeViews();
        setupCategories();
        setupBudgets();
        setupSavingsCircles();
        setupClickListeners();
        setupBottomNavigation();

        // Set default date to today
        setDefaultDate();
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

    private void initializeViews() {
        etExpenseName = findViewById(R.id.etExpenseName);
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etDate = findViewById(R.id.etDate);
        etNotes = findViewById(R.id.etNotes);
        etBudget = findViewById(R.id.etBudget);
        etSavingsCircle = findViewById(R.id.etSavingsCircle);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Use DateManager to get current date (custom or system)
        selectedDate = DateManager.getInstance(this).getCurrentDate();
    }

    //Setup categories
    private void setupCategories() {
        // Define expense categories (similar to Budget Goals)
        expenseCategories = new ArrayList<>();
        expenseCategories.add("Food & Dining");
        expenseCategories.add("Transportation");
        expenseCategories.add("Shopping");
        expenseCategories.add("Entertainment");
        expenseCategories.add("Bills & Utilities");
        expenseCategories.add("Healthcare");
        expenseCategories.add("Education");
        expenseCategories.add("Travel");
        expenseCategories.add("Groceries");
        expenseCategories.add("Gas");
        expenseCategories.add("Other");

        // Setup dropdown adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, expenseCategories);
        etCategory.setAdapter(adapter);
    }

    private void setupBudgets() {
        // Fetch all active budgets for the user
        budgetRepository.getBudgetsSorted(new BudgetRepository.BudgetCallback() {
            @Override
            public void onSuccess(List<Budget> budgets) {
                availableBudgets.clear();
                availableBudgets.addAll(budgets);

                // Create budget display names (Budget Title - Category)
                List<String> budgetNames = new ArrayList<>();
                budgetNames.add("None"); // Option to not link to any budget
                for (Budget budget : budgets) {
                    String displayName = budget.getBudgetTitle() + " - " + budget.getCategory();
                    budgetNames.add(displayName);
                }

                // Setup dropdown adapter
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        ExpenseCreationActivity.this,
                        android.R.layout.simple_dropdown_item_1line,
                        budgetNames);
                etBudget.setAdapter(adapter);

                // Set default to "None"
                etBudget.setText("None", false);

                // Handle budget selection
                etBudget.setOnItemClickListener((parent, view, position, id) -> {
                    if (position == 0) {
                        selectedBudget = null; // "None" selected
                    } else {
                        selectedBudget = availableBudgets.get(position - 1);
                    }
                });
            }

            @Override
            public void onError(String error) {
                // If budgets can't be loaded, just disable the field
                etBudget.setEnabled(false);
                etBudget.setText("No budgets available", false);
            }
        });
    }

    private void setupSavingsCircles() {
        // Fetch all active savings circles for the user
        circleRepository.getUserCircles(new SavingsCircleRepository.CircleCallback() {
            @Override
            public void onSuccess(List<SavingsCircle> circles) {
                availableCircles.clear();
                availableCircles.addAll(circles);

                // Create circle display names (Group Name - Challenge Title)
                List<String> circleNames = new ArrayList<>();
                circleNames.add("None"); // Option to not link to any circle
                for (SavingsCircle circle : circles) {
                    String displayName = circle.getGroupName() + " - " + circle.getChallengeTitle();
                    circleNames.add(displayName);
                }

                // Setup dropdown adapter
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        ExpenseCreationActivity.this,
                        android.R.layout.simple_dropdown_item_1line,
                        circleNames);
                etSavingsCircle.setAdapter(adapter);

                // Set default to "None"
                etSavingsCircle.setText("None", false);

                // Handle circle selection
                etSavingsCircle.setOnItemClickListener((parent, view, position, id) -> {
                    if (position == 0) {
                        selectedCircle = null; // "None" selected
                    } else {
                        selectedCircle = availableCircles.get(position - 1);
                    }
                });
            }

            @Override
            public void onError(String error) {
                // If circles can't be loaded, just disable the field
                etSavingsCircle.setEnabled(false);
                etSavingsCircle.setText("No circles available", false);
            }
        });
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveExpense());
        btnCancel.setOnClickListener(v -> finish());

        // Date picker
        etDate.setOnClickListener(v -> showDatePicker());
    }

    //Set Default date
    private void setDefaultDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        // Use DateManager to get current date (custom or system)
        Calendar currentDate = DateManager.getInstance(this).getCurrentDate();
        String today = sdf.format(currentDate.getTime());
        etDate.setText(today);
    }

    //Show date picker
    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy",
                            Locale.getDefault());
                    etDate.setText(sdf.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );

        // Allow past dates but not future dates beyond today
        // Use DateManager to get current time (custom or system)
        long currentTime = DateManager.getInstance(this).getCurrentTimeMillis();
        datePickerDialog.getDatePicker().setMaxDate(currentTime);
        datePickerDialog.show();
    }

    private void saveExpense() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }

        // Create expense object
        Expense expense = createExpenseFromInputs();

        // Link to selected circle if one was chosen
        if (selectedCircle != null) {
            expense.setCircleRef(selectedCircle.getCircleId());
            android.util.Log.d(TAG, "Linking expense to circle: " 
                + selectedCircle.getCircleId());
            android.util.Log.d(TAG, "Expense details - Name: " + expense.getName() 
                + ", Amount: " + expense.getAmount() + ", CircleRef: " + expense.getCircleRef());
            
            // Update circle's member contribution
            String userId = com.google.firebase.auth.FirebaseAuth.getInstance()
                .getCurrentUser() != null
                ? com.google.firebase.auth.FirebaseAuth.getInstance()
                    .getCurrentUser().getUid()
                : null;
            
            if (userId != null) {
                // Note: In a full implementation, we'd get the memberId and update
                // For now, we'll update the circle's memberContributions map
                updateCircleContribution(selectedCircle, userId, expense.getAmount());
            }
        } else {
            android.util.Log.d(TAG, "No savings circle selected for this expense");
        }
        
        // Link to selected budget if one was chosen (can have both budget and circle)
        if (selectedBudget != null) {
            expense.setBudgetRef(selectedBudget.getBudgetId());
            // Update budget's spent amount locally
            selectedBudget.updateSpentAmount(expense.getAmount());
            // Recalculate budget utilization from all expenses (ensures accuracy)
            budgetRepository.calculateBudgetUtilization(selectedBudget.getBudgetId(),
                new BudgetRepository.SingleBudgetCallback() {
                    @Override
                    public void onSuccess(Budget updatedBudget) {
                        // Budget recalculated and updated - warning check happens in repository
                        android.util.Log.d(TAG, "Budget recalculated: "
                                + updatedBudget.getBudgetTitle()
                                + " | Spent: " + updatedBudget.getCurrentSpent()
                                + " | Progress: " + updatedBudget.calculateProgress() + "%");
                    }

                    @Override
                    public void onError(String error) {
                        // Fallback: update budget manually and check
                        budgetRepository.updateBudget(selectedBudget,
                                new BudgetRepository.OperationCallback() {
                                    @Override
                                    public void onSuccess(String message) {
                                        com.example.sprintproject.service
                                                .BudgetWarningService
                                                .getInstance().checkBudget(selectedBudget);
                                    }

                                    @Override
                                    public void onError(String error2) {
                                        // Log error but don't prevent expense creation
                                    }
                                });
                    }
                });
        } else if (selectedCircle == null) {
            // Link expense to budgets by category if no specific budget or circle selected
            AppUtils.linkExpenseToBudgets(expense);
        }

        // Save to Firebase using ViewModel
        expenseViewModel.createExpense(expense);
    }
    
    /**
     * Update circle contribution when expense is linked to circle
     * @param circle Circle to update
     * @param userId User ID
     * @param amount Amount to contribute
     */
    private void updateCircleContribution(SavingsCircle circle, String userId, double amount) {
        // Update the CircleMember record - this triggers auto-completion logic
        circleRepository.updateMemberContribution(circle.getCircleId(), userId, amount,
            new SavingsCircleRepository.OperationCallback() {
                @Override
                public void onSuccess(String message) {
                    // Member contribution updated successfully
                    // Auto-completion will be triggered if goal is met
                    // Warning check is handled in repository after update
                }
                
                @Override
                public void onError(String error) {
                    // Log error but don't prevent expense creation
                    Toast.makeText(ExpenseCreationActivity.this, 
                                 "Warning: " + error, 
                                 Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    private boolean validateInputs() {
        String name = etExpenseName.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etExpenseName.setError("Expense name is required");
            etExpenseName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Amount is required");
            etAmount.requestFocus();
            return false;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                etAmount.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Please enter a valid amount");
            etAmount.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(category)) {
            etCategory.setError("Category is required");
            etCategory.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(date)) {
            etDate.setError("Date is required");
            etDate.requestFocus();
            return false;
        }

        return true;
    }

    private Expense createExpenseFromInputs() {
        String id = ""; // Will be set by Firebase
        String name = etExpenseName.getText().toString().trim();
        double amount = Double.parseDouble(etAmount.getText().toString().trim());
        String category = etCategory.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        // Format date for storage (YYYY-MM-DD)
        SimpleDateFormat storageFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String formattedDate = storageFormat.format(selectedDate.getTime());

        // Get current user ID
        String userId = com.google.firebase.auth.FirebaseAuth.getInstance()
            .getCurrentUser() != null
            ? com.google.firebase.auth.FirebaseAuth.getInstance()
                .getCurrentUser().getUid()
            : null;

        // Create expense using default constructor and setters
        Expense expense = new Expense();
        expense.setId(id);
        expense.setName(name);
        expense.setDate(formattedDate);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDescription(notes);
        expense.setUserId(userId);
        
        // Set timestamp from selected date for proper sorting and filtering
        expense.setTimestamp(selectedDate.getTimeInMillis());

        return expense;
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ExpenseCreationActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(ExpenseCreationActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(ExpenseCreationActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(ExpenseCreationActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(ExpenseCreationActivity.this,
                        SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
