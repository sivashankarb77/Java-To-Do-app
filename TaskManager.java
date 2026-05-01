import java.util.ArrayList;
import java.util.List;

/**
 * Manages all task operations (add, delete, toggle, retrieve).
 * This is the business logic layer — it knows nothing about the UI.
 */
public class TaskManager {

    // The in-memory list of tasks
    private List<Task> tasks;

    // --- Constructor ---

    public TaskManager() {
        this.tasks = new ArrayList<>();
    }

    // --- Core Operations ---

    /**
     * Adds a new task to the list.
     *
     * @param task The Task object to add (must not be null)
     */
    public void addTask(Task task) {
        if (task == null) throw new IllegalArgumentException("Task cannot be null.");
        tasks.add(task);
    }

    /**
     * Deletes a task at the given index.
     *
     * @param index The 0-based index of the task to remove
     */
    public void deleteTask(int index) {
        if (index < 0 || index >= tasks.size()) {
            throw new IndexOutOfBoundsException("Invalid task index: " + index);
        }
        tasks.remove(index);
    }

    /**
     * Toggles the completion status of a task.
     *
     * @param index The 0-based index of the task to toggle
     */
    public void toggleComplete(int index) {
        if (index < 0 || index >= tasks.size()) {
            throw new IndexOutOfBoundsException("Invalid task index: " + index);
        }
        tasks.get(index).toggleCompleted();
    }

    /**
     * Returns a copy of the task list (prevents direct mutation from outside).
     */
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    /**
     * Replaces the current task list (used when loading from file).
     *
     * @param loadedTasks List of tasks loaded from storage
     */
    public void setTasks(List<Task> loadedTasks) {
        if (loadedTasks == null) return;
        this.tasks = new ArrayList<>(loadedTasks);
    }

    /**
     * Returns the number of tasks currently in the list.
     */
    public int getTaskCount() {
        return tasks.size();
    }

    /**
     * Returns a task by its index.
     */
    public Task getTask(int index) {
        return tasks.get(index);
    }
}
