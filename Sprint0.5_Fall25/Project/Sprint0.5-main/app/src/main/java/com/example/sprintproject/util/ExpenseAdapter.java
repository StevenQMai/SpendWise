package com.example.sprintproject.util;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sprintproject.R;
import com.example.sprintproject.model.Expense;
import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> expenses = new ArrayList<>();
    private final OnExpenseClickListener listener;

    public ExpenseAdapter(OnExpenseClickListener listener) {
        this.listener = listener;
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense, listener);
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvExpenseName;
        private final TextView tvAmount;
        private final TextView tvCategory;
        private final TextView tvDate;
        private final TextView tvPaymentMethod;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExpenseName = itemView.findViewById(R.id.tvExpenseName);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
        }

        public void bind(Expense expense, OnExpenseClickListener listener) {
            try {
                // Set expense name
                tvExpenseName.setText(expense.getName() != null
                        ? expense.getName() : "Unnamed Expense");

                // Set amount
                tvAmount.setText(expense.getFormattedAmount());

                // Set category
                tvCategory.setText(expense.getCategory() != null
                        ? expense.getCategory() : "N/A");

                // Set date
                tvDate.setText(expense.getFormattedDate());

                // Set payment method
                String paymentMethod = expense.getPaymentMethod() != null
                        ? expense.getPaymentMethod() : "Cash";
                tvPaymentMethod.setText("Paid via " + paymentMethod);

                // Set click listener
                itemView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onExpenseClick(expense);
                    }
                });
            } catch (Exception e) {
                // Silently handle error, don't crash
                tvExpenseName.setText("Error loading expense");
            }
        }
    }

    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
    }
}
