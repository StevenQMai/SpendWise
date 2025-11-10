package com.example.week9;

import java.time.LocalDate;

public abstract class Task implements Assignable {
    protected String title;
    protected String description;
    protected LocalDate dueDate;
    protected String status;    // e.g., "Pending", "In Progress", "Completed"
    protected String priority;  // e.g., "Low", "Medium", "High", "Critical"
    protected TeamMember assignee;

    protected Task(String title, String description, LocalDate dueDate, String priority) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = "Pending";
    }

    public void assignTo(TeamMember member) { this.assignee = member; }

    public abstract void performTask();
}
