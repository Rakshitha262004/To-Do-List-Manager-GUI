package gui;

import exception.TaskNotFoundException;
import model.*;
import repository.FileTaskRepository;
import service.TaskService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TaskManagerGUI extends JFrame {

    private static final String DATA_FILE = "data/tasks.csv";

    private final TaskService service;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField titleField = new JTextField(15);
    private final JTextField descField = new JTextField(15);
    private final JComboBox<TaskPriority> priorityBox = new JComboBox<>(TaskPriority.values());
    private final JComboBox<TaskCategory> categoryBox = new JComboBox<>(TaskCategory.values());
    private final JTextField dueDateField = new JTextField(10); // yyyy-MM-dd

    private final JTextField searchField = new JTextField(12);
    private final JComboBox<String> filterBox = new JComboBox<>(
            new String[]{"All", "Pending", "In Progress", "Completed", "Overdue"});

    private final JLabel summaryLabel = new JLabel();

    public TaskManagerGUI() {
        super("To-Do List Manager - Local Storage (GUI Edition)");

        FileTaskRepository repository = new FileTaskRepository(DATA_FILE);
        service = new TaskService(repository);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Title", "Priority", "Category", "Status", "Due Date", "Overdue"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildActionPanel(), BorderLayout.SOUTH);
        add(buildSidePanel(), BorderLayout.EAST);

        refreshTable(service.getAllTasks());
        updateSummary();
    }

    // ---------- UI BUILDERS ----------

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Task Details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Title:"), c);
        c.gridx = 1; panel.add(titleField, c);
        c.gridx = 2; panel.add(new JLabel("Description:"), c);
        c.gridx = 3; panel.add(descField, c);

        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Priority:"), c);
        c.gridx = 1; panel.add(priorityBox, c);
        c.gridx = 2; panel.add(new JLabel("Category:"), c);
        c.gridx = 3; panel.add(categoryBox, c);

        c.gridx = 0; c.gridy = 2; panel.add(new JLabel("Due Date (yyyy-MM-dd):"), c);
        c.gridx = 1; panel.add(dueDateField, c);

        JButton addButton = new JButton("Add Task");
        addButton.addActionListener(e -> handleAdd());
        c.gridx = 2; panel.add(addButton, c);

        JButton updateButton = new JButton("Update Selected");
        updateButton.addActionListener(e -> handleUpdate());
        c.gridx = 3; panel.add(updateButton, c);

        return panel;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton completeBtn = new JButton("Mark Completed");
        completeBtn.addActionListener(e -> handleStatusChange(true));

        JButton pendingBtn = new JButton("Mark Pending");
        pendingBtn.addActionListener(e -> handleStatusChange(false));

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> handleDelete());

        JButton sortDueBtn = new JButton("Sort by Due Date");
        sortDueBtn.addActionListener(e -> refreshTable(service.sortByDueDate()));

        JButton sortPriorityBtn = new JButton("Sort by Priority");
        sortPriorityBtn.addActionListener(e -> refreshTable(service.sortByPriority()));

        JButton refreshBtn = new JButton("Refresh / Clear Filters");
        refreshBtn.addActionListener(e -> {
            filterBox.setSelectedIndex(0);
            searchField.setText("");
            refreshTable(service.getAllTasks());
        });

        panel.add(completeBtn);
        panel.add(pendingBtn);
        panel.add(deleteBtn);
        panel.add(sortDueBtn);
        panel.add(sortPriorityBtn);
        panel.add(refreshBtn);
        return panel;
    }

    private JPanel buildSidePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Search / Filter / Summary"));
        panel.setPreferredSize(new Dimension(220, 0));

        panel.add(new JLabel("Search by title:"));
        panel.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshTable(service.searchByTitle(searchField.getText().trim())));
        panel.add(searchBtn);

        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("Filter by status:"));
        panel.add(filterBox);
        JButton filterBtn = new JButton("Apply Filter");
        filterBtn.addActionListener(e -> applyFilter());
        panel.add(filterBtn);

        panel.add(Box.createVerticalStrut(20));
        panel.add(new JLabel("Summary:"));
        summaryLabel.setVerticalAlignment(SwingConstants.TOP);
        panel.add(summaryLabel);

        return panel;
    }

    // ---------- ACTION HANDLERS ----------

    private void handleAdd() {
        try {
            String title = requireNonEmpty(titleField.getText(), "Title");
            String desc = descField.getText().trim();
            TaskPriority priority = (TaskPriority) priorityBox.getSelectedItem();
            TaskCategory category = (TaskCategory) categoryBox.getSelectedItem();
            LocalDate dueDate = parseDate(dueDateField.getText().trim());

            service.addTask(title, desc, priority, category, dueDate);
            clearForm();
            refreshTable(service.getAllTasks());
            updateSummary();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdate() {
        Integer id = getSelectedTaskId();
        if (id == null) return;
        try {
            String title = requireNonEmpty(titleField.getText(), "Title");
            String desc = descField.getText().trim();
            TaskPriority priority = (TaskPriority) priorityBox.getSelectedItem();
            TaskCategory category = (TaskCategory) categoryBox.getSelectedItem();
            LocalDate dueDate = parseDate(dueDateField.getText().trim());

            service.updateTask(id, title, desc, priority, category, dueDate);
            clearForm();
            refreshTable(service.getAllTasks());
            updateSummary();
        } catch (IllegalArgumentException | TaskNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDelete() {
        Integer id = getSelectedTaskId();
        if (id == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete task #" + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            service.deleteTask(id);
            refreshTable(service.getAllTasks());
            updateSummary();
        } catch (TaskNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleStatusChange(boolean complete) {
        Integer id = getSelectedTaskId();
        if (id == null) return;
        try {
            if (complete) service.markCompleted(id);
            else service.markPending(id);
            refreshTable(service.getAllTasks());
            updateSummary();
        } catch (TaskNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void applyFilter() {
        String choice = (String) filterBox.getSelectedItem();
        List<Task> result = switch (choice) {
            case "Pending" -> service.filterByStatus(TaskStatus.PENDING);
            case "In Progress" -> service.filterByStatus(TaskStatus.IN_PROGRESS);
            case "Completed" -> service.filterByStatus(TaskStatus.COMPLETED);
            case "Overdue" -> service.getOverdueTasks();
            default -> service.getAllTasks();
        };
        refreshTable(result);
    }

    // ---------- HELPERS ----------

    private Integer getSelectedTaskId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Please select a task in the table first.");
            return null;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void refreshTable(List<Task> tasks) {
        tableModel.setRowCount(0);
        for (Task t : tasks) {
            tableModel.addRow(new Object[]{
                    t.getId(), t.getTitle(), t.getPriority(), t.getCategory(),
                    t.getStatus(), t.getDueDate(), t.isOverdue() ? "YES" : "No"
            });
        }
    }

    private void updateSummary() {
        summaryLabel.setText("<html>" + service.getSummary().replace("\n", "<br>") + "</html>");
    }

    private void clearForm() {
        titleField.setText("");
        descField.setText("");
        dueDateField.setText("");
        priorityBox.setSelectedIndex(0);
        categoryBox.setSelectedIndex(0);
    }

    private String requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Due date must be in yyyy-MM-dd format.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskManagerGUI().setVisible(true));
    }
}