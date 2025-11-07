package com.example.week9;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Project {
    private List<Task> tasks;
    private List<TeamMember> teamMembers;

    public Project() {
        this.tasks = new ArrayList<>();
        this.teamMembers = new ArrayList<>();
    }

    public void addTask(Task task) { tasks.add(task); }
    public void removeTask(Task task) { tasks.remove(task); }

    public void addTeamMember(TeamMember member) { teamMembers.add(member); }
    public void removeTeamMember(TeamMember member) { teamMembers.remove(member); }

    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }
}
