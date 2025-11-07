package com.example.week9;

import java.time.LocalDate;

public class UrgentTask extends Task {
    public UrgentTask(String title, String description, LocalDate dueDate) {
        super(title, description, dueDate, "High");
    }

    @Override
    public void performTask() {
        this.status = "In Progress";
    }
}
