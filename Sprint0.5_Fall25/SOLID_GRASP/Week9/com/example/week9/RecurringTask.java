package com.example.week9;

import java.time.LocalDate;

public class RecurringTask extends Task {
    private int recurrenceDays;

    public RecurringTask(String title, String description, LocalDate dueDate, String priority, int recurrenceDays) {
        super(title, description, dueDate, priority);
        this.recurrenceDays = recurrenceDays;
    }

    @Override
    public void performTask() {
        this.status = "Completed";
        this.dueDate = this.dueDate.plusDays(recurrenceDays);
    }
}
