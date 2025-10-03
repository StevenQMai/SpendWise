package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sprintproject.R;

public class ExpenseLogActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_log);

        Button addButton = findViewById(R.id.addExpenseButton);
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExpenseCreationActivity.class);
            startActivity(intent);
        });
    }
}
