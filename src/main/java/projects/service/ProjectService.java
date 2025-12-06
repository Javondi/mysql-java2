package projects.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import projects.Project;
import projects.dao.ProjectDao;
import projects.exception.DbException;

public class ProjectService {

    private ProjectDao projectDao = new ProjectDao();

    /* ------------------ ADD PROJECT ------------------ */
    public Project addProject(Project project) {
        return projectDao.insertProject(project);
    }

    /* ------------------ FETCH ALL ------------------ */
    public List<Project> fetchAllProjects() {
        return projectDao.fetchAllProjects();
    }

    /* ------------------ FETCH ONE ------------------ */
    public Project fetchProjectById(Integer projectId) {
        Optional<Project> optional = projectDao.fetchProjectById(projectId);
        return optional.orElseThrow(() ->
                new NoSuchElementException("Project with ID " + projectId + " does not exist."));
    }

    /* ------------------ UPDATE ------------------ */
    public void updateProject(Project project) {
        if (!projectDao.modifyProjectDetails(project)) {
            throw new DbException("Unable to update project. ID may not exist.");
        }
    }

    /* ------------------ DELETE ------------------ */
    public void deleteProject(Integer projectId) {
        if (!projectDao.deleteProject(projectId)) {
            throw new DbException("Unable to delete project. ID may not exist.");
        }
    }
}
