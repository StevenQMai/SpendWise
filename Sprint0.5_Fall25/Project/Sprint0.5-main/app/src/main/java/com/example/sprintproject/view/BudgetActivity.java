package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.sprintproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BudgetActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        //set up bottom navigation listener -> for future page imps
        //set up bottom navigation listener -> for future page imps
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                Toast.makeText(this, "Home selected", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(BudgetActivity.this, MainActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_budget) {
                Toast.makeText(this, "Budget selected", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(BudgetActivity.this, BudgetActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_log) {
                Toast.makeText(this, "Log selected", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(BudgetActivity.this, ExpenseLogActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat) {
                Toast.makeText(this, "Chat selected", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(BudgetActivity.this, ChatbotActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile) {
                Toast.makeText(this, "Profile selected", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(BudgetActivity.this, SavingsCircleActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });

    }
}