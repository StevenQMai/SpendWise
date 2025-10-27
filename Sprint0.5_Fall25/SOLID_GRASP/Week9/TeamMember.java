import java.util.ArrayList;
import java.util.List;

public class TeamMember {
    private String name;
    private String email;
    private List<Project> assignedProjects;

    public TeamMember(String name, String email) {
        this.name = name;
        this.email = email;
        this.assignedProjects = new ArrayList<>();
    }

    public void joinProject(Project project) {
        if (!assignedProjects.contains(project)) {
            assignedProjects.add(project);
            project.addTeamMember(this);
        }
    }

    public void leaveProject(Project project) {
        assignedProjects.remove(project);
        project.removeTeamMember(this);
    }

    // Getters
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<Project> getAssignedProjects() { return new ArrayList<>(assignedProjects); }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TeamMember that = (TeamMember) obj;
        return email != null ? email.equals(that.email) : that.email == null;
    }

    @Override
    public int hashCode() {
        return email != null ? email.hashCode() : 0;
    }
}