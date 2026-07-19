package exception;

/** Thrown when an operation references a task ID that doesn't exist. */
public class TaskNotFoundException extends Exception {
    public TaskNotFoundException(String message) {
        super(message);
    }
}