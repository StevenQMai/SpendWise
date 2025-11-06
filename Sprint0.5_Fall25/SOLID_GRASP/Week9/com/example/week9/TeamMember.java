package com.example.week9;

import java.util.ArrayList;
import java.util.List;

public class TeamMember {
    private List<Project> assignedProjects;

    public TeamMember() {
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
