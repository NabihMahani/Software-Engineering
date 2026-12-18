package ui;

import controller.TaskController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Task;
import model.User;

/**
 * Main dashboard screen displaying and managing tasks for the logged-in user.
 */
public class TaskDashboardUI extends JFrame {

    private final User currentUser;
    private final TaskController taskController = new TaskController();
    private final DefaultTableModel tableModel;
    private final JTable taskTable;
    private final JComboBox<String> statusFilter = new JComboBox<>(
            new String[]{"All", "Pending", "In Progress", "Completed"});
    private List<Task> currentTasks;

    public TaskDashboardUI(User user) {
        this.currentUser = user;
        setTitle("Task Management System - Dashboard (" + user.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 440);
        setLocationRelativeTo(null);

        String[] columns = {"ID", "Title", "Description", "Priority", "Deadline", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);

        initComponents();
        loadTasks(currentUser.getUserId());
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Filter by Status:"));
        topPanel.add(statusFilter);

        JButton addBtn = new JButton("New Task");
        JButton editBtn = new JButton("Edit Task");
        JButton deleteBtn = new JButton("Delete Task");
        JButton statusBtn = new JButton("Mark Completed");
        JButton logoutBtn = new JButton("Logout");

        topPanel.add(addBtn);
        topPanel.add(editBtn);
        topPanel.add(deleteBtn);
        topPanel.add(statusBtn);
        topPanel.add(logoutBtn);

        statusFilter.addActionListener(e -> refreshDashboard());
        addBtn.addActionListener(e -> openTaskForm(null));
        editBtn.addActionListener(e -> editSelectedTask());
        deleteBtn.addActionListener(e -> deleteSelectedTask());
        statusBtn.addActionListener(e -> markSelectedTaskCompleted());
        logoutBtn.addActionListener(e -> {
            new LoginUI().setVisible(true);
            dispose();
        });

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(taskTable), BorderLayout.CENTER);
    }

    public void loadTasks(int userId) {
        String selectedFilter = (String) statusFilter.getSelectedItem();
        currentTasks = taskController.getTasksByUser(userId, selectedFilter);
        tableModel.setRowCount(0);

        for (Task t : currentTasks) {
            tableModel.addRow(new Object[]{
                t.getTaskId(),
                t.getTitle(),
                t.getDescription(),
                t.getPriority(),
                t.getDeadline().toString(),
                t.getStatus()
            });
        }
    }

    public void refreshDashboard() {
        loadTasks(currentUser.getUserId());
    }

    private Task getSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow < 0 || currentTasks == null || selectedRow >= currentTasks.size()) {
            JOptionPane.showMessageDialog(this, "Please select a task from the table first.");
            return null;
        }
        return currentTasks.get(selectedRow);
    }

    private void openTaskForm(Task existingTask) {
        TaskFormUI form = new TaskFormUI(this, currentUser.getUserId(), existingTask);
        form.setVisible(true);
        if (form.isSaved()) {
            refreshDashboard();
        }
    }

    private void editSelectedTask() {
        Task selected = getSelectedTask();
        if (selected != null) {
            openTaskForm(selected);
        }
    }

    private void deleteSelectedTask() {
        Task selected = getSelectedTask();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete task: \"" + selected.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (taskController.deleteTask(selected.getTaskId(), currentUser.getUserId())) {
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete task.");
            }
        }
    }

    private void markSelectedTaskCompleted() {
        Task selected = getSelectedTask();
        if (selected != null) {
            handleStatusChange(selected.getTaskId(), "Completed");
        }
    }

    public void handleStatusChange(int taskId, String status) {
        if (taskController.updateTaskStatus(taskId, status)) {
            refreshDashboard();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update task status.");
        }
    }
}