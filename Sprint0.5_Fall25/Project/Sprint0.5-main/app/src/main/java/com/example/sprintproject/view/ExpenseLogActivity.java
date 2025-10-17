package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sprintproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ExpenseLogActivity extends AppCompatActivity {

    private TextView emptyStateText;
    private FloatingActionButton fabCreateExpense;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_log);

        // Initialize views
        emptyStateText = findViewById(R.id.emptyStateText);
        fabCreateExpense = findViewById(R.id.fabCreateExpense);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Show empty state for now (Step 2 will add the list functionality)
        if (emptyStateText != null) {
            emptyStateText.setVisibility(android.view.View.VISIBLE);
        }

        // Setup FAB to navigate to expense creation
        if (fabCreateExpense != null) {
            fabCreateExpense.setOnClickListener(v -> {
                Intent intent = new Intent(ExpenseLogActivity.this, ExpenseCreationActivity.class);
                startActivity(intent);
            });
        }

        // Setup bottom navigation
        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        if (bottomNavigation == null) {
            return;
        }

        bottomNavigation.setSelectedItemId(R.id.nav_log);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ExpenseLogActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(ExpenseLogActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                // Already on this screen
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(ExpenseLogActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(ExpenseLogActivity.this, SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}