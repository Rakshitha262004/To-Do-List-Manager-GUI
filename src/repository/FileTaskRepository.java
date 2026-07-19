package repository;

import model.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading/writing tasks to a local CSV file.
 * This is the "local storage" layer of the application.
 */
public class FileTaskRepository {

    private final String filePath;
    private static final String HEADER =
            "id,title,description,priority,category,status,dueDate,createdDate,completedDate";

    public FileTaskRepository(String filePath) {
        this.filePath = filePath;
        ensureFileExists();
    }

    /** Creates the data file (and parent folder) automatically if missing. */
    private void ensureFileExists() {
        try {
            Path path = Paths.get(filePath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                    writer.write(HEADER);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not initialize data file: " + e.getMessage());
        }
    }

    /** Loads all tasks from the CSV file. Skips corrupted lines instead of crashing. */
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            return tasks; // no file yet -> empty list, not an error
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line = reader.readLine(); // skip header
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                try {
                    tasks.add(parseLine(line));
                } catch (Exception e) {
                    System.out.println("Skipping corrupted line " + lineNumber + " in data file.");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read data file: " + e.getMessage());
        }
        return tasks;
    }

    /** Overwrites the CSV file with the current in-memory task list. */
    public void saveTasks(List<Task> tasks) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath))) {
            writer.write(HEADER);
            writer.newLine();
            for (Task task : tasks) {
                writer.write(toCsvLine(task));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save tasks: " + e.getMessage());
        }
    }

    private String toCsvLine(Task t) {
        return String.join(",",
                String.valueOf(t.getId()),
                escape(t.getTitle()),
                escape(t.getDescription()),
                t.getPriority().name(),
                t.getCategory().name(),
                t.getStatus().name(),
                String.valueOf(t.getDueDate()),
                String.valueOf(t.getCreatedDate()),
                t.getCompletedDate() == null ? "" : t.getCompletedDate().toString()
        );
    }

    private Task parseLine(String line) {
        String[] parts = line.split(",", -1);
        int id = Integer.parseInt(parts[0]);
        String title = unescape(parts[1]);
        String description = unescape(parts[2]);
        TaskPriority priority = TaskPriority.valueOf(parts[3]);
        TaskCategory category = TaskCategory.valueOf(parts[4]);
        TaskStatus status = TaskStatus.valueOf(parts[5]);
        LocalDate dueDate = LocalDate.parse(parts[6]);
        LocalDate createdDate = LocalDate.parse(parts[7]);
        LocalDate completedDate = parts.length > 8 && !parts[8].isBlank()
                ? LocalDate.parse(parts[8]) : null;

        return new Task(id, title, description, priority, category, status,
                dueDate, createdDate, completedDate);
    }

    // Simple escaping so commas inside text fields don't break CSV parsing
    private String escape(String value) {
        if (value == null) return "";
        return value.replace(",", ";");
    }

    private String unescape(String value) {
        return value.replace(";", ",");
    }
}