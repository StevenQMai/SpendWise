package com.example.sprintproject.model;

import com.google.firebase.firestore.Exclude;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

public class Expense {
    private String id;
    private String name;
    private String date;
    private double amount;
    private String category;
    private String description;
    private String currency;
    private String paymentMethod;
    private String location;
    private boolean isRecurring;
    private int priority;
    private String tags;
    private String receiptImagePath;
    private long timestamp;
    private String userId;
    private boolean isTaxDeductible;
    private String budgetRef; // Optional reference to linked budget ID
    private String circleRef; // Optional reference to linked savings circle ID

    public Expense() {
        // Default constructor required for Firebase (Sprint 2) 
        this.timestamp = System.currentTimeMillis();
        this.currency = "USD";
        this.paymentMethod = "Cash";
        this.isRecurring = false;
        this.priority = 1;
        this.isTaxDeductible = false;
    }

    public Expense(String id, String name, String date, double amount,
                   String category, String description) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.timestamp = System.currentTimeMillis();
        this.currency = "USD";
        this.paymentMethod = "Cash";
        this.isRecurring = false;
        this.priority = 1;
        this.isTaxDeductible = false;
    }

    @Exclude
    public boolean isValidAmount() {
        return amount > 0 && amount <= 1000000;
    }
    
    @Exclude
    public boolean isValidCategory() {
        return category != null && !category.trim().isEmpty();
    }
    
    @Exclude
    public boolean isValidExpense() {
        return isValidAmount() && isValidCategory() && name != null && !name.trim().isEmpty();
    }

    @Exclude
    public String getFormattedAmount() {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return currency + " " + df.format(amount);
    }
    
    @Exclude
    public String getFormattedDate() {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy");
            Date dateObj = inputFormat.parse(date);
            return outputFormat.format(dateObj);
        } catch (Exception e) {
            return date;
        }
    }
    
    @Exclude
    public String getShortDescription() {
        if (description == null || description.length() <= 50) {
            return description;
        }
        return description.substring(0, 47) + "...";
    }

    @Exclude
    public double getAmountInCents() {
        return amount * 100;
    }
    
    @Exclude
    public boolean isHighPriority() {
        return priority >= 4;
    }
    @Exclude
    public boolean isLowPriority() {
        return priority <= 2;
    }
    
    @Exclude
    public String getPriorityString() {
        switch (priority) {
        case 1: return "Low";
        case 2: return "Medium-Low";
        case 3: return "Medium";
        case 4: return "High";
        case 5: return "Critical";
        default: return "Unknown";
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Expense expense = (Expense) obj;
        return Double.compare(expense.amount, amount) == 0
                && Objects.equals(id, expense.id)
                && Objects.equals(name, expense.name)
                && Objects.equals(date, expense.date)
                && Objects.equals(category, expense.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, date, amount, category);
    }

    @Override
    public String toString() {
        return "Expense{"
                + "id='" + id + '\''
                + ", name='" + name + '\''
                + ", amount=" + getFormattedAmount()
                + ", category='" + category + '\''
                + ", date='" + getFormattedDate() + '\''
                + ", priority=" + getPriorityString()
                + '}';
    }

    // Getters and setters for the fields
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isRecurring() {
        return isRecurring;
    }

    public void setRecurring(boolean recurring) {
        isRecurring = recurring;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getReceiptImagePath() {
        return receiptImagePath;
    }

    public void setReceiptImagePath(String receiptImagePath) {
        this.receiptImagePath = receiptImagePath;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isTaxDeductible() {
        return isTaxDeductible;
    }

    public void setTaxDeductible(boolean taxDeductible) {
        isTaxDeductible = taxDeductible;
    }

    public String getBudgetRef() {
        return budgetRef;
    }

    public void setBudgetRef(String budgetRef) {
        this.budgetRef = budgetRef;
    }

    public String getCircleRef() {
        return circleRef;
    }

    public void setCircleRef(String circleRef) {
        this.circleRef = circleRef;
    }
}


