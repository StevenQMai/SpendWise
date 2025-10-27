import java.util.List;

public class ProjectManager extends TeamMember {
    public ProjectManager(String name, String email) {
        super(name, email);
    }

    public void overseeProject(Project project) {
        System.out.println("Overseeing project: " + project.getName());
        
        // Check project health
        if (!project.isOnTrack()) {
            System.out.println("⚠️ Project is not on track!");
            System.out.println("Completion: " + String.format("%.1f%%", project.getCompletionPercentage()));
            System.out.println("Overdue tasks: " + project.getOverdueTasks().size());
        } else {
            System.out.println("✅ Project is on track!");
        }
    }

    public void assignTask(Task task, TeamMember member) {
        // Check if member is in the same project as the task
        boolean memberInProject = false;
        for (Project project : member.getAssignedProjects()) {
            if (project.getTasks().contains(task)) {
                memberInProject = true;
                break;
            }
        }
        
        if (memberInProject) {
            task.assignTo(member);
            System.out.println("Task '" + task.getTitle() + "' assigned to " + member.getName());
        } else {
            System.out.println("Cannot assign task - member not in project");
        }
    }

    public void reviewProjectStatus(Project project) {
        System.out.println("\n=== Project Status Review ===");
        System.out.println(project);
        System.out.println("Team Members: " + project.getTeamMembers().size());
        System.out.println("Tasks by Status:");
        
        for (TaskStatus status : TaskStatus.values()) {
            List<Task> tasks = project.getTasksByStatus(status);
            if (!tasks.isEmpty()) {
                System.out.println("  " + status + ": " + tasks.size());
            }
        }
    }
}