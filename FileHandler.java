import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading tasks to/from a local CSV-style file.
 *
 * File format (one task per line):
 *   title|completed|priority|deadline
 *
 * Example:
 *   Buy groceries|false|High|2025-12-31 18:00
 *   Read book|true|Low|No Deadline
 */
public class FileHandler {

    private static final String FILE_PATH = "tasks.txt";
    private static final String DELIMITER  = "|";
    private static final String REGEX_DELIM = "\\|";

    // --- Save ---

    /**
     * Saves all tasks to tasks.txt.
     * Creates the file if it doesn't exist; overwrites if it does.
     *
     * @param tasks The list of tasks to persist
     */
    public static void saveTasks(List<Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Task task : tasks) {
                String line = encode(task);
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error saving tasks: " + e.getMessage());
        }
    }

    // --- Load ---

    /**
     * Loads tasks from tasks.txt.
     * Returns an empty list if the file doesn't exist yet (first run).
     *
     * @return List of Task objects loaded from file
     */
    public static List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(FILE_PATH);

        // If the file doesn't exist yet, just return empty list (graceful startup)
        if (!file.exists()) {
            System.out.println("[FileHandler] No save file found. Starting fresh.");
            return tasks;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) continue; // skip blank lines

                Task task = decode(line, lineNumber);
                if (task != null) tasks.add(task);
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error loading tasks: " + e.getMessage());
        }

        System.out.println("[FileHandler] Loaded " + tasks.size() + " task(s).");
        return tasks;
    }

    // --- Private Helpers ---

    /**
     * Converts a Task to a pipe-delimited string for storage.
     */
    private static String encode(Task task) {
        return task.getTitle()         + DELIMITER
             + task.isCompleted()      + DELIMITER
             + task.getPriority()      + DELIMITER
             + task.getDeadlineString(); // "No Deadline" or formatted date
    }

    /**
     * Parses a pipe-delimited line back into a Task object.
     * Returns null if the line is malformed (and logs a warning).
     */
    private static Task decode(String line, int lineNumber) {
        String[] parts = line.split(REGEX_DELIM, -1);

        if (parts.length != 4) {
            System.err.println("[FileHandler] Skipping malformed line " + lineNumber + ": " + line);
            return null;
        }

        try {
            String title     = parts[0].trim();
            boolean completed = Boolean.parseBoolean(parts[1].trim());
            String priority  = parts[2].trim();
            String deadlineStr = parts[3].trim();

            // Parse deadline (or null if "No Deadline")
            LocalDateTime deadline = null;
            if (!deadlineStr.equals("No Deadline")) {
                deadline = LocalDateTime.parse(deadlineStr, Task.DATE_FORMATTER);
            }

            // Validate priority (default to "Low" if corrupted)
            if (!priority.equals("Low") && !priority.equals("Medium") && !priority.equals("High")) {
                priority = "Low";
            }

            Task task = new Task(title, deadline, priority);
            task.setCompleted(completed);
            return task;

        } catch (Exception e) {
            System.err.println("[FileHandler] Error parsing line " + lineNumber + ": " + e.getMessage());
            return null;
        }
    }
}
