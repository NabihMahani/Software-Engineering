package ui;

import controller.TaskController;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import model.Task;

/**
 * Dialog form for creating or editing a Task.
 */
public class TaskFormUI extends JDialog {

    private final TaskController taskController = new TaskController();
    private final int userId;
    private final Task existingTask;
    private boolean saved = false;

    private final JTextField titleField = new JTextField(22);
    private final JTextArea descriptionArea = new JTextArea(3, 22);
    private final JComboBox<String> priorityBox = new JComboBox<>(new String[]{"High", "Medium", "Low"});
    private final JTextField deadlineField = new JTextField(22);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed"});

    public TaskFormUI(JFrame parent, int userId, Task existingTask) {
        super(parent, existingTask == null ? "Create New Task" : "Edit Task", true);
        this.userId = userId;
        this.existingTask = existingTask;

        setSize(420, 320);
        setLocationRelativeTo(parent);
        initComponents();

        if (existingTask != null) {
            loadTaskData(existingTask);
        } else {
            deadlineField.setText(LocalDate.now().plusDays(3).toString());
        }
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        formPanel.add(priorityBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Deadline (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        formPanel.add(deadlineField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusBox, gbc);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> saveTask());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadTaskData(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        priorityBox.setSelectedItem(task.getPriority());
        deadlineField.setText(task.getDeadline().toString());
        statusBox.setSelectedItem(task.getStatus());
    }

    private boolean validateInputs() {
        if (titleField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task title is required.");
            return false;
        }
        try {
            LocalDate.parse(deadlineField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid deadline date. Use format YYYY-MM-DD.");
            return false;
        }
        return true;
    }

    private void saveTask() {
        if (!validateInputs()) {
            return;
        }

        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String priority = (String) priorityBox.getSelectedItem();
        LocalDate deadline = LocalDate.parse(deadlineField.getText().trim());
        String status = (String) statusBox.getSelectedItem();

        boolean result;
        if (existingTask == null) {
            Task newTask = new Task(userId, title, description, priority, deadline, status);
            result = taskController.createTask(newTask);
        } else {
            existingTask.setTitle(title);
            existingTask.setDescription(description);
            existingTask.setPriority(priority);
            existingTask.setDeadline(deadline);
            existingTask.setStatus(status);
            result = taskController.updateTask(existingTask);
        }

        if (result) {
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save task.");
        }
    }

    public boolean isSaved() {
        return saved;
    }
}