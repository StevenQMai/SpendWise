package com.example.sprintproject.view;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Budget Details Activity - Placeholder for Step 5
 * This will show detailed information about a specific budget
 */
public class BudgetDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Get budget ID from intent
        String budgetId = getIntent().getStringExtra("BUDGET_ID");

        if (budgetId == null) {
            Toast.makeText(this, "Error: Budget not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // TODO: Implement in Step 5 - Create layout and display budget details
        Toast.makeText(this, "Budget Details - Coming in Step 5", Toast.LENGTH_SHORT).show();
        finish();
    }
}
