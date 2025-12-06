package projects.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import projects.Project;
import projects.exception.DbException;

public class ProjectDao {

    private static final String PROJECT_TABLE = "project";

    /* -------------------- INSERT PROJECT -------------------- */
    public Project insertProject(Project project) {
        String sql = "INSERT INTO " + PROJECT_TABLE +
                " (project_name, estimated_hours, actual_hours, difficulty, notes) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, project.getProjectName());
            stmt.setBigDecimal(2, project.getEstimatedHours());
            stmt.setBigDecimal(3, project.getActualHours());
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
            throw new DbException(e);
        }
    }

    /* -------------------- FETCH ALL PROJECTS -------------------- */
    public List<Project> fetchAllProjects() {
        String sql = "SELECT * FROM " + PROJECT_TABLE + " ORDER BY project_id";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<Project> list = new LinkedList<>();

            while (rs.next()) {
                list.add(extract(rs));
            }

            return list;

        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /* -------------------- FETCH BY ID -------------------- */
    public Optional<Project> fetchProjectById(Integer projectId) {
        String sql = "SELECT * FROM " + PROJECT_TABLE + " WHERE project_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extract(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /* -------------------- UPDATE PROJECT -------------------- */
    public boolean modifyProjectDetails(Project project) {
        String sql = "UPDATE " + PROJECT_TABLE +
                " SET project_name = ?, estimated_hours = ?, actual_hours = ?, difficulty = ?, notes = ? " +
                "WHERE project_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, project.getProjectName());
            stmt.setBigDecimal(2, project.getEstimatedHours());
            stmt.setBigDecimal(3, project.getActualHours());
            stmt.setObject(4, project.getDifficulty());
            stmt.setString(5, project.getNotes());
            stmt.setInt(6, project.getProjectId());

            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /* -------------------- DELETE PROJECT -------------------- */
    public boolean deleteProject(Integer projectId) {
        String sql = "DELETE FROM " + PROJECT_TABLE + " WHERE project_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);
            return stmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /* -------------------- RESULTSET EXTRACTOR -------------------- */
    private Project extract(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setProjectId(rs.getInt("project_id"));
        p.setProjectName(rs.getString("project_name"));
        p.setEstimatedHours(rs.getBigDecimal("estimated_hours"));
        p.setActualHours(rs.getBigDecimal("actual_hours"));
        p.setDifficulty(rs.getInt("difficulty"));
        p.setNotes(rs.getString("notes"));
        return p;
    }
}
