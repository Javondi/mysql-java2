package projects.dao;

import projects.exception.DbException;
import projects.Project;
import projects.Material;
import projects.Step;
import projects.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDao {

    private static final String CONNECTION_URL =
            "jdbc:mysql://localhost:3306/projects?useSSL=false&serverTimezone=UTC";

    private static final String USERNAME = "projects";
    private static final String PASSWORD = "projects";

    /** Helper method to get a new DB connection */
    private Connection getConnection() {
        try {
            return DriverManager.getConnection(CONNECTION_URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            throw new DbException("Unable to get database connection", e);
        }
    }

    /** -------------------------
     *  Insert a new project
     *  ------------------------- */
    public Project insertProject(Project project) {
        String sql = ""
                + "INSERT INTO project "
                + "(project_name, estimated_hours, actual_hours, difficulty, notes) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, project.getProjectName());
            stmt.setObject(2, project.getEstimatedHours());
            stmt.setObject(3, project.getActualHours());
            stmt.setObject(4, project.getDifficulty());
            stmt.setString(5, project.getNotes());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    project.setProjectId(rs.getInt(1));
                }
            }

            return project;

        } catch (SQLException e) {
            throw new DbException("Error inserting project.", e);
        }
    }

    /** -------------------------
     *  Fetch all projects
     *  ------------------------- */
    public List<Project> fetchAllProjects() {
        String sql = "SELECT * FROM project ORDER BY project_name";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<Project> projects = new ArrayList<>();

            while (rs.next()) {
                Project project = new Project();
                project.setProjectId(rs.getInt("project_id"));
                project.setProjectName(rs.getString("project_name"));
                projects.add(project);
            }

            return projects;

        } catch (SQLException e) {
            throw new DbException("Error fetching all projects", e);
        }
    }

    /** -------------------------
     *  Fetch a project by ID with materials, steps, categories
     *  ------------------------- */
    public Project fetchProjectById(int projectId) {
        String sql = "SELECT * FROM project WHERE project_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Project project = new Project();
                project.setProjectId(rs.getInt("project_id"));
                project.setProjectName(rs.getString("project_name"));
                project.setEstimatedHours(rs.getBigDecimal("estimated_hours"));
                project.setActualHours(rs.getBigDecimal("actual_hours"));
                project.setDifficulty(rs.getInt("difficulty"));
                project.setNotes(rs.getString("notes"));

                project.setMaterials(fetchMaterialsForProject(conn, projectId));
                project.setSteps(fetchStepsForProject(conn, projectId));
                project.setCategories(fetchCategoriesForProject(conn, projectId));

                return project;
            }

        } catch (SQLException e) {
            throw new DbException("Error fetching project by ID", e);
        }
    }

    /** -------------------------
     *  Helper: fetch materials
     *  ------------------------- */
    private List<Material> fetchMaterialsForProject(Connection conn, int projectId) throws SQLException {
        String sql = "SELECT * FROM material WHERE project_id = ? ORDER BY material_name";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, projectId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Material> materials = new ArrayList<>();

                while (rs.next()) {
                    Material m = new Material();
                    m.setMaterialId(rs.getInt("material_id"));
                    m.setProjectId(rs.getInt("project_id"));
                    m.setMaterialName(rs.getString("material_name"));
                    m.setNumRequired(rs.getInt("num_required"));
                    m.setCost(rs.getBigDecimal("cost"));
                    materials.add(m);
                }

                return materials;
            }
        }
    }

    /** -------------------------
     *  Helper: fetch steps
     *  ------------------------- */
    private List<Step> fetchStepsForProject(Connection conn, int projectId) throws SQLException {
        String sql = "SELECT * FROM step WHERE project_id = ? ORDER BY step_order";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, projectId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Step> steps = new ArrayList<>();

                while (rs.next()) {
                    Step s = new Step();
                    s.setStepId(rs.getInt("step_id"));
                    s.setProjectId(rs.getInt("project_id"));
                    s.setStepText(rs.getString("step_text"));
                    s.setStepOrder(rs.getInt("step_order"));
                    steps.add(s);
                }

                return steps;
            }
        }
    }

    /** -------------------------
     *  Helper: fetch categories
     *  ------------------------- */
    private List<Category> fetchCategoriesForProject(Connection conn, int projectId) throws SQLException {
        String sql = ""
                + "SELECT c.category_id, c.category_name "
                + "FROM project_category pc "
                + "JOIN category c ON pc.category_id = c.category_id "
                + "WHERE pc.project_id = ? "
                + "ORDER BY c.category_name";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, projectId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Category> categories = new ArrayList<>();

                while (rs.next()) {
                    Category c = new Category();
                    c.setCategoryId(rs.getInt("category_id"));
                    c.setCategoryName(rs.getString("category_name"));
                    categories.add(c);
                }

                return categories;
            }
        }
    }

}
