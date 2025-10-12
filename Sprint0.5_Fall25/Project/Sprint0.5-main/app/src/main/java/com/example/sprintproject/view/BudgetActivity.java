package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sprintproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class BudgetActivity extends AppCompatActivity {

    private TextView emptyStateText;
    private FloatingActionButton fabCreateBudget;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        // Initialize views
        emptyStateText = findViewById(R.id.emptyStateText);
        fabCreateBudget = findViewById(R.id.fabCreateBudget);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Show empty state for now (Step 2 will add the list functionality)
        if (emptyStateText != null) {
            emptyStateText.setVisibility(android.view.View.VISIBLE);
        }

        // Setup FAB to navigate to budget creation
        if (fabCreateBudget != null) {
            fabCreateBudget.setOnClickListener(v -> {
                Intent intent = new Intent(BudgetActivity.this, BudgetCreationActivity.class);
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

        bottomNavigation.setSelectedItemId(R.id.nav_budget);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(BudgetActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                // Already on this screen
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(BudgetActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(BudgetActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(BudgetActivity.this, SavingsCircleActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
