package com.example.sprintproject.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Budget;
import com.example.sprintproject.util.DateManager;
import com.example.sprintproject.util.InputValidator;
import com.example.sprintproject.util.ThemeManager;
import com.example.sprintproject.viewmodel.BudgetViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BudgetCreationActivity extends AppCompatActivity {

    private TextInputEditText budgetTitleInput;
    private TextInputEditText budgetAmountInput;
    private AutoCompleteTextView categoryDropdown;
    private RadioGroup frequencyRadioGroup;
    private TextInputEditText startDateInput;
    private Button createBudgetButton;
    private Button cancelButton;
    private BottomNavigationView bottomNavigation;

    private BudgetViewModel budgetViewModel;
    private long selectedStartDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Apply theme before setting content view
        ThemeManager themeManager = ThemeManager.getInstance(this);
        themeManager.applyTheme(this);
        
        setContentView(R.layout.activity_budget_creation);

        try {
            initializeViews();
            setupCategoryDropdown();
            setupDatePicker();
            setupBottomNavigation();

            budgetViewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

            // Observe operation result
            budgetViewModel.getOperationResult().observe(this, result -> {
                if (result != null) {
                    Toast.makeText(this, result, Toast.LENGTH_SHORT).show();
                    if (result.contains("successfully")) {
                        // Navigate back to Budget screen
                        Intent intent = new Intent(BudgetCreationActivity.this,
                                BudgetActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }
            });

            // Setup button listeners
            createBudgetButton.setOnClickListener(v -> handleCreateBudget());
            cancelButton.setOnClickListener(v -> finish());
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing budget creation: "
                    + e.getMessage(), Toast.LENGTH_LONG).show();
            // Go back to budget screen if there's an error
            finish();
        }
    }

    private void initializeViews() {
        budgetTitleInput = findViewById(R.id.budgetTitleInput);
        budgetAmountInput = findViewById(R.id.budgetAmountInput);
        categoryDropdown = findViewById(R.id.categoryDropdown);
        frequencyRadioGroup = findViewById(R.id.frequencyRadioGroup);
        startDateInput = findViewById(R.id.startDateInput);
        createBudgetButton = findViewById(R.id.createBudgetButton);
        cancelButton = findViewById(R.id.cancelButton);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    //Category dropdown
    private void setupCategoryDropdown() {
        String[] categories = {
            "Food & Dining",
            "Transportation",
            "Entertainment",
            "Shopping",
            "Bills & Utilities",
            "Healthcare",
            "Education",
            "Travel",
            "Personal Care",
            "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        categoryDropdown.setAdapter(adapter);
    }

    //Date picker
    private void setupDatePicker() {
        startDateInput.setOnClickListener(v -> {
            // Use DateManager to get current date (custom or system)
            Calendar calendar = DateManager.getInstance(this).getCurrentDate();

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        calendar.set(Calendar.HOUR_OF_DAY, 0);
                        calendar.set(Calendar.MINUTE, 0);
                        calendar.set(Calendar.SECOND, 0);
                        calendar.set(Calendar.MILLISECOND, 0);

                        selectedStartDate = calendar.getTimeInMillis();

                        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                        startDateInput.setText(sdf.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            // Don't allow past dates
            // Use DateManager to get current time (custom or system)
            long currentTime = DateManager.getInstance(this).getCurrentTimeMillis();
            datePickerDialog.getDatePicker().setMinDate(currentTime - 1000);
            datePickerDialog.show();
        });
    }


    //Setup Bottom navigation
    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_budget);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(BudgetCreationActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                // Go back to budget screen
                startActivity(new Intent(BudgetCreationActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(BudgetCreationActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(BudgetCreationActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(BudgetCreationActivity.this, SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    //Handling Create budget
    private void handleCreateBudget() {
        // Get input values
        String title = budgetTitleInput.getText() != null
                ? budgetTitleInput.getText().toString().trim() : "";
        String amountStr = budgetAmountInput.getText() != null
                ? budgetAmountInput.getText().toString().trim() : "";
        String category = categoryDropdown.getText() != null
                ? categoryDropdown.getText().toString().trim() : "";

        int selectedFrequencyId = frequencyRadioGroup.getCheckedRadioButtonId();
        String frequency = "";
        if (selectedFrequencyId == R.id.weeklyRadio) {
            frequency = "weekly";
        } else if (selectedFrequencyId == R.id.monthlyRadio) {
            frequency = "monthly";
        }

        // Validate all inputs
        String titleError = InputValidator.validateBudgetTitle(title);
        if (titleError != null) {
            Toast.makeText(this, titleError, Toast.LENGTH_SHORT).show();
            return;
        }

        String amountError = InputValidator.validateBudgetAmount(amountStr);
        if (amountError != null) {
            Toast.makeText(this, amountError, Toast.LENGTH_SHORT).show();
            return;
        }

        String categoryError = InputValidator.validateCategory(category);
        if (categoryError != null) {
            Toast.makeText(this, categoryError, Toast.LENGTH_SHORT).show();
            return;
        }

        String frequencyError = InputValidator.validateFrequency(frequency);
        if (frequencyError != null) {
            Toast.makeText(this, frequencyError, Toast.LENGTH_SHORT).show();
            return;
        }

        String dateError = InputValidator.validateStartDate(selectedStartDate, this);
        if (dateError != null) {
            Toast.makeText(this, dateError, Toast.LENGTH_SHORT).show();
            return;
        }

        // All validations passed, create budget
        double amount = Double.parseDouble(amountStr);
        Budget budget = new Budget(title, amount, category, frequency, selectedStartDate, "");

        budgetViewModel.createBudget(budget);
    }
}
