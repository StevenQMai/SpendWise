package com.example.week9;

import java.util.logging.Logger;

public class ProjectManager extends TeamMember {
    private static final Logger logger = Logger.getLogger(ProjectManager.class.getName());
    
    public ProjectManager() {
        super();
    }

    public void overseeProject() {
        logger.info("Overseeing project");
    }
}
