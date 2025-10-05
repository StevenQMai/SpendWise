package com.example.sprintproject.model;

public class Expense {
    private String id;
    private String name;
    private String date;
    private double amount;
    private String category;
    private String description;

    public Expense() {
        // Default constructor required for Firebase (Sprint 2)
    }

    public Expense(String id, String name, String date, double amount, String category, String description) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    // Getters and setters for the fields
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

}


