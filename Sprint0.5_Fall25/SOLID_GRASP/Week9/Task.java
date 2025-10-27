import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Task implements TaskInterface, Assignable {
    protected String title;
    protected String description;
    protected LocalDate dueDate;
    protected TaskStatus status;
    protected TaskPriority priority;
    protected TeamMember assignee;
    protected int progressPercentage;

    public Task(String title, String description, LocalDate dueDate, TaskPriority priority) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = TaskStatus.PENDING;
        this.progressPercentage = 0;
    }

    // TaskInterface implementation
    @Override
    public String getTitle() { return title; }

    @Override
    public String getDescription() { return description; }

    @Override
    public LocalDate getDueDate() { return dueDate; }

    @Override
    public TaskStatus getStatus() { return status; }

    @Override
    public TaskPriority getPriority() { return priority; }

    @Override
    public void setStatus(TaskStatus status) { 
        this.status = status;
        if (status == TaskStatus.COMPLETED) {
            this.progressPercentage = 100;
        }
    }

    @Override
    public void updateProgress(int percentage) {
        if (percentage >= 0 && percentage <= 100) {
            this.progressPercentage = percentage;
            if (percentage == 100) {
                this.status = TaskStatus.COMPLETED;
            } else if (percentage > 0) {
                this.status = TaskStatus.IN_PROGRESS;
            }
        }
    }

    @Override
    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate) && status != TaskStatus.COMPLETED;
    }

    // Assignable implementation
    @Override
    public void assignTo(TeamMember member) { 
        this.assignee = member; 
    }

    @Override
    public TeamMember getAssignee() { return assignee; }

    @Override
    public boolean isAssigned() { return assignee != null; }

    // Additional methods
    public int getProgressPercentage() { return progressPercentage; }

    public long getDaysUntilDue() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    public abstract void performTask();

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%d%% complete)", 
            getClass().getSimpleName(), title, status, progressPercentage);
    }
}