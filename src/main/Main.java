package main;

import exception.TaskNotFoundException;
import model.*;
import repository.FileTaskRepository;
import service.TaskService;
import utility.InputValidator;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String DATA_FILE = "data/tasks.csv";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FileTaskRepository repository = new FileTaskRepository(DATA_FILE);
        TaskService service = new TaskService(repository);

        System.out.println("=== To-Do List Manager (Local Storage) ===");
        System.out.println("Loaded " + service.getAllTasks().size() + " saved task(s).");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputValidator.readMenuChoice(scanner, "Enter choice: ", 1, 12);

            try {
                switch (choice) {
                    case 1 -> addTask(scanner, service);
                    case 2 -> printTasks(service.getAllTasks());
                    case 3 -> updateTask(scanner, service);
                    case 4 -> deleteTask(scanner, service);
                    case 5 -> changeStatus(scanner, service, true);
                    case 6 -> changeStatus(scanner, service, false);
                    case 7 -> searchTask(scanner, service);
                    case 8 -> filterTasks(scanner, service);
                    case 9 -> printTasks(service.sortByDueDate());
                    case 10 -> printTasks(service.sortByPriority());
                    case 11 -> System.out.println(service.getSummary());
                    case 12 -> {
                        System.out.println("Saving and exiting. Goodbye!");
                        running = false;
                    }
                }
            } catch (TaskNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("""
                \n--- MAIN MENU ---
                1. Add Task
                2. View All Tasks
                3. Update Task
                4. Delete Task
                5. Mark Task Completed
                6. Mark Task Pending
                7. Search Task by Title
                8. Filter Tasks
                9. Sort by Due Date
                10. Sort by Priority
                11. Task Summary
                12. Exit""");
    }

    private static void addTask(Scanner scanner, TaskService service) {
        String title = InputValidator.readNonEmptyString(scanner, "Title: ");
        String description = InputValidator.readOptionalString(scanner, "Description (optional): ");
        TaskPriority priority = readEnum(scanner, TaskPriority.values(), "Priority");
        TaskCategory category = readEnum(scanner, TaskCategory.values(), "Category");
        LocalDate dueDate = InputValidator.readDate(scanner, "Due date (yyyy-MM-dd): ");

        Task task = service.addTask(title, description, priority, category, dueDate);
        System.out.println("Task added successfully: " + task);
    }

    private static void updateTask(Scanner scanner, TaskService service) throws TaskNotFoundException {
        int id = InputValidator.readInt(scanner, "Enter task ID to update: ");
        service.getTaskById(id); // validates existence early, clearer error
        String title = InputValidator.readNonEmptyString(scanner, "New title: ");
        String description = InputValidator.readOptionalString(scanner, "New description: ");
        TaskPriority priority = readEnum(scanner, TaskPriority.values(), "New priority");
        TaskCategory category = readEnum(scanner, TaskCategory.values(), "New category");
        LocalDate dueDate = InputValidator.readDate(scanner, "New due date (yyyy-MM-dd): ");

        service.updateTask(id, title, description, priority, category, dueDate);
        System.out.println("Task #" + id + " updated successfully.");
    }

    private static void deleteTask(Scanner scanner, TaskService service) throws TaskNotFoundException {
        int id = InputValidator.readInt(scanner, "Enter task ID to delete: ");
        service.deleteTask(id);
        System.out.println("Task #" + id + " deleted successfully.");
    }

    private static void changeStatus(Scanner scanner, TaskService service, boolean complete)
            throws TaskNotFoundException {
        int id = InputValidator.readInt(scanner, "Enter task ID: ");
        if (complete) {
            service.markCompleted(id);
            System.out.println("Task #" + id + " marked as Completed.");
        } else {
            service.markPending(id);
            System.out.println("Task #" + id + " marked as Pending.");
        }
    }

    private static void searchTask(Scanner scanner, TaskService service) {
        String keyword = InputValidator.readNonEmptyString(scanner, "Search keyword: ");
        printTasks(service.searchByTitle(keyword));
    }

    private static void filterTasks(Scanner scanner, TaskService service) {
        System.out.println("Filter by: 1. Status  2. Priority  3. Category  4. Overdue");
        int choice = InputValidator.readMenuChoice(scanner, "Choice: ", 1, 4);
        switch (choice) {
            case 1 -> printTasks(service.filterByStatus(readEnum(scanner, TaskStatus.values(), "Status")));
            case 2 -> printTasks(service.filterByPriority(readEnum(scanner, TaskPriority.values(), "Priority")));
            case 3 -> printTasks(service.filterByCategory(readEnum(scanner, TaskCategory.values(), "Category")));
            case 4 -> printTasks(service.getOverdueTasks());
        }
    }

    private static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks to display.");
            return;
        }
        tasks.forEach(System.out::println);
    }

    /** Generic helper: shows numbered enum options and validates the user's choice. */
    private static <E extends Enum<E>> E readEnum(Scanner scanner, E[] values, String label) {
        System.out.println(label + " options:");
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i]);
        }
        int choice = InputValidator.readMenuChoice(scanner, "Choose " + label + ": ", 1, values.length);
        return values[choice - 1];
    }
}