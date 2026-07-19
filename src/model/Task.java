package model;

import java.time.LocalDate;

/**
 * Represents a single To-Do item.
 * Encapsulation: all fields are private; access is only via getters/setters,
 * which protects the object from being put into an invalid state.
 */
public class Task {

    private final int id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskCategory category;
    private TaskStatus status;
    private LocalDate dueDate;
    private final LocalDate createdDate;
    private LocalDate completedDate; // null until completed

    public Task(int id, String title, String description, TaskPriority priority,
                TaskCategory category, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.dueDate = dueDate;
        this.status = TaskStatus.PENDING;
        this.createdDate = LocalDate.now();
        this.completedDate = null;
    }

    // Full constructor used when loading a task back from the CSV file
    public Task(int id, String title, String description, TaskPriority priority,
                TaskCategory category, TaskStatus status, LocalDate dueDate,
                LocalDate createdDate, LocalDate completedDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.status = status;
        this.dueDate = dueDate;
        this.createdDate = createdDate;
        this.completedDate = completedDate;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public TaskCategory getCategory() { return category; }
    public void setCategory(TaskCategory category) { this.category = category; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getCreatedDate() { return createdDate; }
    public LocalDate getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDate completedDate) { this.completedDate = completedDate; }

    /** A task is overdue if its due date has passed and it isn't completed yet. */
    public boolean isOverdue() {
        return status != TaskStatus.COMPLETED
                && dueDate != null
                && dueDate.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        String overdueTag = isOverdue() ? " [OVERDUE]" : "";
        return String.format("#%d | %-20s | %-10s | %-8s | %-8s | Due: %s%s",
                id, title, priority, category, status, dueDate, overdueTag);
    }
}