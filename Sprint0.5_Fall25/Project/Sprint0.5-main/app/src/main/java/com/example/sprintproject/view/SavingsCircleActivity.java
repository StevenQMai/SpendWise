package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sprintproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SavingsCircleActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    
    //Oncreate for savings circle
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savings_circle);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_profile);

        setupBottomNavigation();
    }

    //bottom navigation for savings circle
    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(SavingsCircleActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(SavingsCircleActivity.this, BudgetActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_log) {
                startActivity(new Intent(SavingsCircleActivity.this, ExpenseLogActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(SavingsCircleActivity.this, ChatbotActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Already on this screen
                return true;
            }
            return false;
        });
    }
}