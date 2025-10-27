import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Project {
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Task> tasks;
    private List<TeamMember> teamMembers;
    private TeamMember projectManager;

    public Project(String name, String description, LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.tasks = new ArrayList<>();
        this.teamMembers = new ArrayList<>();
    }

    // Task management
    public void addTask(Task task) { 
        if (!tasks.contains(task)) {
            tasks.add(task); 
        }
    }

    public void removeTask(Task task) { 
        tasks.remove(task); 
    }

    // Team member management
    public void addTeamMember(TeamMember member) { 
        if (!teamMembers.contains(member)) {
            teamMembers.add(member); 
        }
    }

    public void removeTeamMember(TeamMember member) { 
        teamMembers.remove(member);
        // Unassign tasks from removed member
        tasks.stream()
             .filter(task -> member.equals(task.getAssignee()))
             .forEach(task -> task.assignTo(null));
    }

    public void setProjectManager(TeamMember manager) {
        if (teamMembers.contains(manager)) {
            this.projectManager = manager;
        }
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }
    public List<TeamMember> getTeamMembers() { return Collections.unmodifiableList(teamMembers); }
    public TeamMember getProjectManager() { return projectManager; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    // Analysis methods
    public List<Task> getTasksByStatus(TaskStatus status) {
        return tasks.stream()
                   .filter(task -> task.getStatus() == status)
                   .collect(Collectors.toList());
    }

    public List<Task> getOverdueTasks() {
        return tasks.stream()
                   .filter(Task::isOverdue)
                   .collect(Collectors.toList());
    }

    public double getCompletionPercentage() {
        if (tasks.isEmpty()) return 0.0;
        
        long completedTasks = tasks.stream()
                                  .filter(task -> task.getStatus() == TaskStatus.COMPLETED)
                                  .count();
        
        return (double) completedTasks / tasks.size() * 100;
    }

    public boolean isOnTrack() {
        return getCompletionPercentage() >= 75.0 && getOverdueTasks().isEmpty();
    }

    @Override
    public String toString() {
        return String.format("Project: %s (%.1f%% complete, %d tasks)", 
            name, getCompletionPercentage(), tasks.size());
    }
}