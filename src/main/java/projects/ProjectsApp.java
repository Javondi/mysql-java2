package projects;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import projects.service.ProjectService;

public class ProjectsApp {

    private ProjectService projectService = new ProjectService();
    private Scanner scanner = new Scanner(System.in);

    private Project currentProject;

    public static void main(String[] args) {
        new ProjectsApp().processUserSelections();
    }

    /** Main menu loop */
    private void processUserSelections() {
        boolean done = false;

        while (!done) {
            int selection = getMenuSelection();

            switch (selection) {
                case 1:
                    createProject();
                    break;
                case 2:
                    listProjects();
                    break;
                case 3:
                    selectProject();
                    break;
                case -1:
                    done = true;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("\nInvalid selection. Try again.\n");
            }
        }
    }

    /** Display menu options */
    private int getMenuSelection() {
        System.out.println("\n=== PROJECTS MENU ===");
        System.out.println("1) Create a project");
        System.out.println("2) List projects");
        System.out.println("3) Select a project");
        System.out.println("Press Enter to quit");
        System.out.print("Enter your choice: ");

        String input = scanner.nextLine();

        if (input.isBlank()) {
            return -1; // Quit
        }

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return 0; // Invalid
        }
    }

    /** Create a new project */
    private void createProject() {
        System.out.print("Enter the project name: ");
        String name = scanner.nextLine();

        BigDecimal estimatedHours = getDecimal("Estimated hours (optional): ");
        BigDecimal actualHours = getDecimal("Actual hours (optional): ");
        Integer difficulty = getInt("Difficulty (optional): ");
        System.out.print("Notes (optional): ");
        String notes = scanner.nextLine();

        Project project = new Project();
        project.setProjectName(name);
        project.setEstimatedHours(estimatedHours);
        project.setActualHours(actualHours);
        project.setDifficulty(difficulty);
        project.setNotes(notes);

        project = projectService.addProject(project);
        System.out.println("\nProject created with ID: " + project.getProjectId());
    }

    /** List all projects */
    private void listProjects() {
        List<Project> projects = projectService.fetchAllProjects();

        System.out.println("\nProjects:");
        for (Project p : projects) {
            System.out.println("  " + p.getProjectId() + ": " + p.getProjectName());
        }
    }

    /** Select a project */
    private void selectProject() {
        Integer projectId = getInt("Enter project ID to select: ");

        if (projectId == null) {
            System.out.println("Invalid project ID.");
            return;
        }

        currentProject = projectService.fetchProjectById(projectId);

        if (currentProject == null) {
            System.out.println("\nProject not found.");
        } else {
            System.out.println("\n=== Project Details ===");
            System.out.println(currentProject);
        }
    }

    /** Safe decimal input helper */
    private BigDecimal getDecimal(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine();

        if (input.isBlank()) {
            return null;
        }

        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid decimal number.");
            return null;
        }
    }

    /** Safe integer input helper */
    private Integer getInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine();

        if (input.isBlank()) {
            return null;
        }

        try {
            return Integer.valueOf(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid integer.");
            return null;
        }
    }
}
