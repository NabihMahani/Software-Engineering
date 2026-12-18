package controller;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Task;

/**
 * Coordinates CRUD operations and status updates for tasks via JDBC.
 */
public class TaskController {

    public boolean createTask(Task task) {
        if (task == null || task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            return false;
        }

        String sql = """
            INSERT INTO tasks (user_id, title, description, priority, deadline, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, task.getUserId());
            stmt.setString(2, task.getTitle().trim());
            stmt.setString(3, task.getDescription() != null ? task.getDescription().trim() : "");
            stmt.setString(4, task.getPriority());
            stmt.setString(5, task.getDeadline().toString());
            stmt.setString(6, task.getStatus());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating task: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTask(Task task) {
        if (task == null || task.getTaskId() <= 0 || task.getTitle().trim().isEmpty()) {
            return false;
        }

        String sql = """
            UPDATE tasks
            SET title = ?, description = ?, priority = ?, deadline = ?, status = ?
            WHERE task_id = ? AND user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, task.getTitle().trim());
            stmt.setString(2, task.getDescription() != null ? task.getDescription().trim() : "");
            stmt.setString(3, task.getPriority());
            stmt.setString(4, task.getDeadline().toString());
            stmt.setString(5, task.getStatus());
            stmt.setInt(6, task.getTaskId());
            stmt.setInt(7, task.getUserId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating task: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteTask(int taskId, int userId) {
        String sql = "DELETE FROM tasks WHERE task_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, taskId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting task: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTaskStatus(int taskId, String status) {
        String sql = "UPDATE tasks SET status = ? WHERE task_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, taskId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating task status: " + e.getMessage());
            return false;
        }
    }

    public List<Task> getTasksByUser(int userId, String statusFilter) {
        List<Task> tasks = new ArrayList<>();
        boolean filterByStatus = statusFilter != null && !statusFilter.equals("All");

        String sql = filterByStatus
                ? "SELECT task_id, user_id, title, description, priority, deadline, status FROM tasks WHERE user_id = ? AND status = ? ORDER BY task_id DESC"
                : "SELECT task_id, user_id, title, description, priority, deadline, status FROM tasks WHERE user_id = ? ORDER BY task_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            if (filterByStatus) {
                stmt.setString(2, statusFilter);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Task task = new Task(
                            rs.getInt("task_id"),
                            rs.getInt("user_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("priority"),
                            LocalDate.parse(rs.getString("deadline")),
                            rs.getString("status")
                    );
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
        return tasks;
    }
}