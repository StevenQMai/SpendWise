package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;

import com.example.sprintproject.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.widget.Button;
import com.example.sprintproject.util.AppUtils;

import android.app.DatePickerDialog;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import android.graphics.Color;




import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;


import java.util.HashMap;
import java.util.Map;



public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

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
        TextView tvCurrentDate = findViewById(R.id.tvCurrentDate);

        Calendar today = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        tvCurrentDate.setText(dateFormat.format(today.getTime()));


        btnCalendar.setOnClickListener(v -> {
            Calendar init = Calendar.getInstance();
            new DatePickerDialog(
                    MainActivity.this,
                    (view, y, m, d) -> {
                        Calendar picked = Calendar.getInstance();
                        picked.set(y, m, d, 0, 0, 0);
                        String formatted = dateFormat.format(picked.getTime());
                        tvCurrentDate.setText(formatted);
                        Toast.makeText(MainActivity.this, "Date set to " + formatted, Toast.LENGTH_SHORT).show();
                    },
                    init.get(Calendar.YEAR),
                    init.get(Calendar.MONTH),
                    init.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                // Already on this screen
                return true;
            } else if (itemId == R.id.nav_budget) {
                startActivity(new Intent(MainActivity.this, BudgetActivity.class));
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

    }}
