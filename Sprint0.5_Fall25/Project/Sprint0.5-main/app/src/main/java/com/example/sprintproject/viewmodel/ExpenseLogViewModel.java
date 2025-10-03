package com.example.sprintproject.viewmodel;

import androidx.lifecycle.ViewModel;
import com.example.sprintproject.model.Expense;
import java.util.ArrayList;
import java.util.List;

public class ExpenseLogViewModel extends ViewModel {
    private List<Expense> expenseList;

    public ExpenseLogViewModel() {
        expenseList = new ArrayList<>();
        loadDummyData();
    }

    public List<Expense> getExpenseList() {
        return expenseList;
    }

    private void loadDummyData() {
        expenseList.add(new Expense("1", "Groceries", "2023-09-15", 50.0, "Food", "Meal prepping"));
    }
}

