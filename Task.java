import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single To-Do task with all its properties.
 * This is the data model (POJO) of the application.
 */
public class Task {

    // --- Fields ---
    private String title;
    private boolean completed;
    private LocalDateTime deadline;  // null means no deadline set
    private String priority;         // "Low", "Medium", or "High"

    // Formatter used when saving/loading deadlines to/from file
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // --- Constructor ---

    /**
     * Creates a new Task.
     *
     * @param title    The task description (must not be empty)
     * @param deadline The due date/time, or null if none
     * @param priority "Low", "Medium", or "High"
     */
    public Task(String title, LocalDateTime deadline, String priority) {
        this.title     = title;
        this.completed = false;   // new tasks always start as incomplete
        this.deadline  = deadline;
        this.priority  = priority;
    }

    // --- Getters & Setters ---

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    // --- Helper Methods ---

    /**
     * Returns deadline as a formatted string, or "No Deadline" if not set.
     */
    public String getDeadlineString() {
        if (deadline == null) return "No Deadline";
        return deadline.format(DATE_FORMATTER);
    }

    /**
     * Toggles completed status between true and false.
     */
    public void toggleCompleted() {
        this.completed = !this.completed;
    }

    @Override
    public String toString() {
        return "Task{title='" + title + "', completed=" + completed +
               ", priority='" + priority + "', deadline=" + getDeadlineString() + "}";
    }
}
