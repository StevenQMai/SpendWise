package com.example.sprintproject.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.Expense;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying expenses linked to a savings circle
 */
public class LinkedExpenseAdapter extends
        RecyclerView.Adapter<LinkedExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> expenses;
    private final Context context;

    public LinkedExpenseAdapter(Context context) {
        this.expenses = new ArrayList<>();
        this.context = context;
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses != null ? expenses : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_linked_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private TextView expenseNameText;
        private TextView expenseAmountText;
        private TextView expenseDateText;
        private TextView expenseCategoryText;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            expenseNameText = itemView.findViewById(R.id.expenseNameText);
            expenseAmountText = itemView.findViewById(R.id.expenseAmountText);
            expenseDateText = itemView.findViewById(R.id.expenseDateText);
            expenseCategoryText = itemView.findViewById(R.id.expenseCategoryText);
        }

        public void bind(Expense expense) {
            expenseNameText.setText(expense.getName());
            
            // Format amount
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            expenseAmountText.setText(currencyFormat.format(expense.getAmount()));
            
            // Format date
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy",
                    Locale.getDefault());
            try {
                Date date = new SimpleDateFormat("MM/dd/yyyy",
                        Locale.getDefault()).parse(expense.getDate());
                if (date != null) {
                    expenseDateText.setText(dateFormat.format(date));
                } else {
                    expenseDateText.setText(expense.getDate());
                }
            } catch (Exception e) {
                expenseDateText.setText(expense.getDate());
            }
            
            // Display category
            expenseCategoryText.setText(expense.getCategory());
        }
    }
}
