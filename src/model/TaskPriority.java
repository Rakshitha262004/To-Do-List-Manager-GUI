package model;

/**
 * Represents how urgent a task is.
 * Ordinal order (LOW=0 ... CRITICAL=3) is used for priority sorting.
 */
public enum TaskPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}