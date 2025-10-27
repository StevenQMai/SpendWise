import java.time.LocalDate;
import java.time.Period;

public class RecurringTask extends Task {
    private Period recurrenceInterval;
    private LocalDate nextDueDate;

    public RecurringTask(String title, String description, LocalDate dueDate, 
                        TaskPriority priority, Period recurrenceInterval) {
        super(title, description, dueDate, priority);
        this.recurrenceInterval = recurrenceInterval;
        this.nextDueDate = dueDate;
    }

    @Override
    public void performTask() {
        // Mark current task done and schedule next occurrence
        this.status = TaskStatus.COMPLETED;
        scheduleNext();
    }

    private void scheduleNext() {
        nextDueDate = nextDueDate.plus(recurrenceInterval);
        this.dueDate = nextDueDate;
        this.status = TaskStatus.PENDING;
        this.progressPercentage = 0;
    }

    public Period getRecurrenceInterval() { return recurrenceInterval; }

    public LocalDate getNextDueDate() { return nextDueDate; }

    @Override
    public String toString() {
        return String.format("[RECURRING] %s - %s (Next: %s)", 
            title, status, nextDueDate);
    }
}