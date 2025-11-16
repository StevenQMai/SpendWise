package com.example.sprintproject.model;

import java.util.Calendar;

@SuppressWarnings("unused") // Getters/setters needed for Firestore and future Steps 2-5
public class Budget {
    private String budgetId;
    private String budgetTitle;
    private double totalAmount;
    private String category;
    private String frequency; // "weekly" or "monthly" for usage
    private long startDate;
    private long endDate;
    private double currentSpent;
    private String status; // "completed", "in_progress", "incomplete"
    private double extraSavings;
    private long createdAt;
    private String userId;
    private double remainingAmount;
    private String circleRef; // Reference to SavingsCircle ID (for group budgets)

    // Empty constructor required for Firestore
    public Budget() {
    }

    // Constructor for creating new budget
    public Budget(String budgetTitle, double totalAmount, String category,
                  String frequency, long startDate, String userId) {
        this.budgetTitle = budgetTitle;
        this.totalAmount = totalAmount;
        this.category = category;
        this.frequency = frequency;
        this.startDate = startDate;
        this.userId = userId;
        this.currentSpent = 0.0;
        this.status = "in_progress";
        this.extraSavings = 0.0;
        this.createdAt = System.currentTimeMillis();
        this.endDate = calculateEndDate();
        this.remainingAmount = totalAmount;
    }

    // Calculate end date based on frequency
    private long calculateEndDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startDate);

        if ("weekly".equalsIgnoreCase(frequency)) {
            calendar.add(Calendar.DAY_OF_YEAR, 7);
        } else if ("monthly".equalsIgnoreCase(frequency)) {
            calendar.add(Calendar.MONTH, 1);
        }

        return calendar.getTimeInMillis();
    }

    // Calculate current status based on dates and spending for budget
    public void updateStatus() {
        long currentTime = System.currentTimeMillis();

        if (currentTime > endDate) {
            // Budget period has ended
            if (currentSpent <= totalAmount) {
                status = "completed";
                extraSavings = totalAmount - currentSpent;
            } else {
                status = "incomplete";
                extraSavings = 0.0;
            }
        } else if (currentTime >= startDate) {
            // Budget is active
            status = "in_progress";
            extraSavings = 0.0;
        }
    }

    // Check if budget's active status
    public boolean isActive() {
        long currentTime = System.currentTimeMillis();
        return currentTime >= startDate && currentTime <= endDate;
    }

    // Calculate progress percentage
    public double calculateProgress() {
        if (totalAmount <= 0) {
            return 0.0;
        }
        double progress = (currentSpent / totalAmount) * 100.0;
        // Ensure progress is never negative
        return Math.max(0.0, progress);
    }

    // Update spent amount when expenses added
    public void updateSpentAmount(double amount) {
        // Ignore negative amounts (invalid expenses)
        if (amount < 0) {
            return;
        }
        this.currentSpent += amount;
        updateStatus();
    }

    public double getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(double remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    /**
     * Update the remaining amount based on currents spent
     */
    public void updateRemainingAmount() {
        this.remainingAmount = this.totalAmount - this.currentSpent;
    }

    // Getters and Setters
    public String getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(String budgetId) {
        this.budgetId = budgetId;
    }

    public String getBudgetTitle() {
        return budgetTitle;
    }

    public void setBudgetTitle(String budgetTitle) {
        this.budgetTitle = budgetTitle;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long startDate) {
        this.startDate = startDate;
        this.endDate = calculateEndDate();
    }

    public long getEndDate() {
        return endDate;
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
    }

    public double getCurrentSpent() {
        return currentSpent;
    }

    public void setCurrentSpent(double currentSpent) {
        this.currentSpent = currentSpent;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getExtraSavings() {
        return extraSavings;
    }

    public void setExtraSavings(double extraSavings) {
        this.extraSavings = extraSavings;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCircleRef() {
        return circleRef;
    }

    public void setCircleRef(String circleRef) {
        this.circleRef = circleRef;
    }

    // Budget Window Calculator methods (2-of-3 calculation)
    public static class BudgetCalculator {
        
        private BudgetCalculator() {
            // Private constructor to hide implicit public one
        }
        
        public static Double calculateTotal(Double spent, Double remaining) {
            if (spent != null && remaining != null) {
                return spent + remaining;
            }
            return null;
        }

        public static Double calculateSpent(Double total, Double remaining) {
            if (total != null && remaining != null) {
                return total - remaining;
            }
            return null;
        }

        public static Double calculateRemaining(Double total, Double spent) {
            if (total != null && spent != null) {
                return total - spent;
            }
            return null;
        }
    }
}
