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
        assignedProjects.add(project);
        project.addTeamMember(this);
    }

    public void leaveProject(Project project) {
        assignedProjects.remove(project);
        project.removeTeamMember(this);
    }
}