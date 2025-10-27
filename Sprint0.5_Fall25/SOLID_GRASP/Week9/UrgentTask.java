import java.time.LocalDate;

public class UrgentTask extends Task {
    private int escalationLevel;

    public UrgentTask(String title, String description, LocalDate dueDate) {
        super(title, description, dueDate, TaskPriority.CRITICAL);
        this.escalationLevel = 0;
    }

    @Override
    public void performTask() {
        // Immediate action required
        this.status = TaskStatus.IN_PROGRESS;
        escalate();
    }

    public void escalate() {
        if (escalationLevel < 3) {
            escalationLevel++;
        }
    }

    public int getEscalationLevel() { return escalationLevel; }

    public boolean needsEscalation() {
        return isOverdue() && escalationLevel < 3;
    }

    @Override
    public String toString() {
        return String.format("[URGENT] %s - %s (Escalation: %d)", 
            title, status, escalationLevel);
    }
}