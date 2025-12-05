package projects.service;

import java.util.List;
import projects.Project;
import projects.dao.ProjectDao;

public class ProjectService {

    private ProjectDao projectDao = new ProjectDao();

    /** Adds a project */
    public Project addProject(Project project) {
        return projectDao.insertProject(project);
    }

    /** Fetch all projects (id + name) */
    public List<Project> fetchAllProjects() {
        return projectDao.fetchAllProjects();
    }

    /** Fetch a full project by ID including materials, steps, categories */
    public Project fetchProjectById(int projectId) {
        return projectDao.fetchProjectById(projectId);
    }
}
