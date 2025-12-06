package projects;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import projects.service.ProjectService;

public class ProjectsApp {

    private Scanner scanner = new Scanner(System.in);
    private ProjectService projectService = new ProjectService();
    private Project currentProject;

    public static void main(String[] args) {
        new ProjectsApp().runApp();
    }

    private void runApp() {
        boolean running = true;

        while (running) {
            printMenu();
            int selection = readInt("Enter a selection: ");

            switch (selection) {
                case 1 -> createProject();
                case 2 -> listProjects();
                case 3 -> selectProject();
                case 4 -> updateProjectDetails();
                case 5 -> deleteProject();
                case 0 -> {
                    System.out.println("Exiting...");
                    running = false;
                }
                default -> System.out.println("Invalid selection.");
            }
        }
    }

    /* ------------------------ MENU ------------------------ */
    private void printMenu() {
        System.out.println("\nMenu:");
        System.out.println("1) Add a project");
        System.out.println("2) List projects");
        System.out.println("3) Select a project");
        System.out.println("4) Update project details");
        System.out.println("5) Delete a project");
        System.out.println("0) Exit");
    }

    /* ------------------------ CREATE ------------------------ */
    private void createProject() {
        String name = readString("Enter project name: ");
        BigDecimal estHours = readBigDecimal("Estimated hours: ");
        BigDecimal actHours = readBigDecimal("Actual hours: ");
        Integer diff = readInt("Difficulty (1–5): ");
        String notes = readString("Notes: ");

        Project project = new Project();
        project.setProjectName(name);
        project.setEstimatedHours(estHours);
        project.setActualHours(actHours);
        project.setDifficulty(diff);
        project.setNotes(notes);

        project = projectService.addProject(project);

        System.out.println("Created project: " + project.getProjectId());
    }

    /* ------------------------ LIST ------------------------ */
    private void listProjects() {
        List<Project> projects = projectService.fetchAllProjects();

        System.out.println("\nPROJECTS:");
        for (Project p : projects) {
            System.out.println("  " + p.getProjectId() + ": " + p.getProjectName());
        }
    }

    /* ------------------------ SELECT ------------------------ */
    private void selectProject() {
        listProjects();

        int projectId = readInt("Enter project ID to select: ");

        try {
            currentProject = projectService.fetchProjectById(projectId);
            System.out.println("Selected project: " + currentProject.getProjectName());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            currentProject = null;
        }
    }

    /* ------------------------ UPDATE ------------------------ */
    private void updateProjectDetails() {
        if (currentProject == null) {
            System.out.println("No project selected.");
            return;
        }

        System.out.println("\nUpdating: " + currentProject.getProjectName());

        String name = readString("Enter new project name (" + currentProject.getProjectName() + "): ", true);
        BigDecimal estHours = readBigDecimal("Estimated hours (" + currentProject.getEstimatedHours() + "): ", true);
        BigDecimal actHours = readBigDecimal("Actual hours (" + currentProject.getActualHours() + "): ", true);
        Integer diff = readInt("Difficulty (" + currentProject.getDifficulty() + "): ", true);
        String notes = readString("Notes (" + currentProject.getNotes() + "): ", true);

        if (!name.isEmpty()) currentProject.setProjectName(name);
        if (estHours != null) currentProject.setEstimatedHours(estHours);
        if (actHours != null) currentProject.setActualHours(actHours);
        if (diff != null) currentProject.setDifficulty(diff);
        if (!notes.isEmpty()) currentProject.setNotes(notes);

        projectService.updateProject(currentProject);

        System.out.println("Project updated.");
    }

    /* ------------------------ DELETE ------------------------ */
    private void deleteProject() {
        listProjects();

        int projectId = readInt("Enter project ID to delete: ");

        try {
            projectService.deleteProject(projectId);
            System.out.println("Project deleted.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        if (currentProject != null && currentProject.getProjectId().equals(projectId)) {
            currentProject = null;
        }
    }

    /* ------------------------ INPUT HELPERS ------------------------ */

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private String readString(String prompt, boolean allowBlank) {
        System.out.print(prompt);
        String input = scanner.nextLine();
        return allowBlank ? input : (input.isEmpty() ? readString(prompt, false) : input);
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private Integer readInt(String prompt, boolean allowBlank) {
        System.out.print(prompt);
        String input = scanner.nextLine();

        if (allowBlank && input.isBlank()) return null;

        try {
            return Integer.parseInt(input);
        } catch (Exception e) {
            System.out.println("Invalid number.");
            return readInt(prompt, allowBlank);
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return new BigDecimal(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid decimal. Try again.");
            }
        }
    }

    private BigDecimal readBigDecimal(String prompt, boolean allowBlank) {
        System.out.print(prompt);
        String input = scanner.nextLine();

        if (allowBlank && input.isBlank()) return null;

        try {
            return new BigDecimal(input);
        } catch (Exception e) {
            System.out.println("Invalid decimal.");
            return readBigDecimal(prompt, allowBlank);
        }
    }
}
