package service;

import exception.TaskNotFoundException;
import model.*;
import repository.FileTaskRepository;

import java.time.LocalDate;
import java.util.*;

/** Contains all business logic for managing tasks. */
public class TaskService {

    private final List<Task> tasks;
    private final FileTaskRepository repository;
    private int nextId;

    public TaskService(FileTaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>(repository.loadTasks());
        this.nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }

    public Task addTask(String title, String description, TaskPriority priority,
                        TaskCategory category, LocalDate dueDate) {
        Task task = new Task(nextId++, title, description, priority, category, dueDate);
        tasks.add(task);
        persist();
        return task;
    }

    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public Task getTaskById(int id) throws TaskNotFoundException {
        return tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElseThrow(() -> new TaskNotFoundException("No task found with ID " + id));
    }

    public void updateTask(int id, String title, String description, TaskPriority priority,
                            TaskCategory category, LocalDate dueDate) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setCategory(category);
        task.setDueDate(dueDate);
        persist();
    }

    public void deleteTask(int id) throws TaskNotFoundException {
        Task task = getTaskById(id); // throws if not found
        tasks.remove(task);
        persist();
    }

    public void markCompleted(int id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedDate(LocalDate.now());
        persist();
    }

    public void markPending(int id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setStatus(TaskStatus.PENDING);
        task.setCompletedDate(null);
        persist();
    }

    public List<Task> searchByTitle(String keyword) {
        String lower = keyword.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(lower))
                .toList();
    }

    public List<Task> filterByStatus(TaskStatus status) {
        return tasks.stream().filter(t -> t.getStatus() == status).toList();
    }

    public List<Task> filterByPriority(TaskPriority priority) {
        return tasks.stream().filter(t -> t.getPriority() == priority).toList();
    }

    public List<Task> filterByCategory(TaskCategory category) {
        return tasks.stream().filter(t -> t.getCategory() == category).toList();
    }

    public List<Task> getOverdueTasks() {
        return tasks.stream().filter(Task::isOverdue).toList();
    }

    public List<Task> sortByDueDate() {
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparing(Task::getDueDate));
        return sorted;
    }

    public List<Task> sortByPriority() {
        List<Task> sorted = new ArrayList<>(tasks);
        // Reverse ordinal so CRITICAL (3) comes first, LOW (0) comes last
        sorted.sort((a, b) -> b.getPriority().ordinal() - a.getPriority().ordinal());
        return sorted;
    }

    public String getSummary() {
        long total = tasks.size();
        long pending = tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
        long inProgress = tasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long completed = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long overdue = tasks.stream().filter(Task::isOverdue).count();

        return String.format("""
                ---- Task Summary ----
                Total tasks     : %d
                Pending         : %d
                In Progress     : %d
                Completed       : %d
                Overdue         : %d
                -----------------------""", total, pending, inProgress, completed, overdue);
    }

    private void persist() {
        repository.saveTasks(tasks);
    }
}