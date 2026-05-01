import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Main JavaFX Application class.
 * Handles all UI construction, event handling, and wires together
 * TaskManager (logic) and FileHandler (persistence).
 *
 * Run with: java --module-path <path-to-javafx-lib> --add-modules javafx.controls Main
 * Or see README.md for full instructions.
 */
public class Main extends Application {

    // --- App State ---
    private TaskManager taskManager = new TaskManager();
    private boolean darkMode = false;

    // --- UI Components (declared here so event handlers can access them) ---
    private TextField titleField;
    private DatePicker deadlinePicker;
    private ComboBox<String> priorityBox;
    private ListView<Task> taskListView;
    private ObservableList<Task> observableTasks;
    private Scene scene;
    private Label statusLabel;
    private Button darkModeBtn;

    // --- JavaFX Entry Point ---

    @Override
    public void start(Stage primaryStage) {
        // 1. Load saved tasks from file
        List<Task> saved = FileHandler.loadTasks();
        taskManager.setTasks(saved);

        // 2. Build the UI
        BorderPane root = buildUI();

        // 3. Set up the scene
        scene = new Scene(root, 750, 600);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        // 4. Populate list from loaded tasks
        refreshTaskList();

        // 5. Show the window
        primaryStage.setTitle("✅  JavaFX To-Do List");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(450);

        // 6. Save tasks when window is closed
        primaryStage.setOnCloseRequest(e -> saveTasks());

        primaryStage.show();
    }

    // =========================================================================
    //  UI CONSTRUCTION
    // =========================================================================

    /**
     * Builds and returns the full application layout.
     */
    private BorderPane buildUI() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        // -- TOP: Title bar + dark mode toggle --
        root.setTop(buildTopBar());

        // -- CENTER: Input form + task list --
        VBox center = new VBox(12);
        center.setPadding(new Insets(16));
        center.getChildren().addAll(buildInputForm(), buildTaskList());
        VBox.setVgrow(buildTaskList(), Priority.ALWAYS);
        root.setCenter(center);

        // -- BOTTOM: Action buttons + status label --
        root.setBottom(buildBottomBar());

        return root;
    }

    /** Top bar with app title and dark mode button. */
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("top-bar");
        bar.setPadding(new Insets(14, 20, 14, 20));
        bar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("📋  My To-Do List");
        title.getStyleClass().add("app-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        darkModeBtn = new Button("🌙 Dark Mode");
        darkModeBtn.getStyleClass().add("btn-secondary");
        darkModeBtn.setOnAction(e -> toggleDarkMode());

        bar.getChildren().addAll(title, spacer, darkModeBtn);
        return bar;
    }

    /** Input form: title, deadline, priority, add button. */
    private VBox buildInputForm() {
        VBox form = new VBox(10);
        form.getStyleClass().add("input-form");
        form.setPadding(new Insets(14));

        // Task title input
        titleField = new TextField();
        titleField.setPromptText("Enter task title…");
        titleField.getStyleClass().add("task-input");

        // Allow pressing Enter to add task
        titleField.setOnAction(e -> handleAddTask());

        // Deadline picker
        deadlinePicker = new DatePicker();
        deadlinePicker.setPromptText("Select deadline (optional)");
        deadlinePicker.getStyleClass().add("date-picker");
        deadlinePicker.setEditable(false);

        // Priority dropdown
        priorityBox = new ComboBox<>(
                FXCollections.observableArrayList("Low", "Medium", "High"));
        priorityBox.setValue("Medium");
        priorityBox.getStyleClass().add("priority-box");

        // Add button
        Button addBtn = new Button("＋  Add Task");
        addBtn.getStyleClass().addAll("btn-primary", "btn-add");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleAddTask());

        // Layout: title full width, then deadline + priority side by side
        HBox row2 = new HBox(10);
        HBox.setHgrow(deadlinePicker, Priority.ALWAYS);
        deadlinePicker.setMaxWidth(Double.MAX_VALUE);
        priorityBox.setPrefWidth(130);
        row2.getChildren().addAll(deadlinePicker, priorityBox);

        form.getChildren().addAll(
                new Label("Task Title:"), titleField,
                new Label("Deadline & Priority:"), row2,
                addBtn
        );
        return form;
    }

    /** The main task list view. */
    private VBox buildTaskList() {
        VBox listContainer = new VBox(8);
        listContainer.getStyleClass().add("list-container");
        listContainer.setPadding(new Insets(10));
        VBox.setVgrow(listContainer, Priority.ALWAYS);

        Label listTitle = new Label("Tasks");
        listTitle.getStyleClass().add("section-title");

        observableTasks = FXCollections.observableArrayList();
        taskListView = new ListView<>(observableTasks);
        taskListView.getStyleClass().add("task-list-view");
        VBox.setVgrow(taskListView, Priority.ALWAYS);

        // Custom cell factory — renders each task with priority color + strikethrough
        taskListView.setCellFactory(lv -> new TaskCell());

        listContainer.getChildren().addAll(listTitle, taskListView);
        return listContainer;
    }

    /** Bottom bar: Delete, Toggle Complete, status label. */
    private HBox buildBottomBar() {
        HBox bar = new HBox(10);
        bar.getStyleClass().add("bottom-bar");
        bar.setPadding(new Insets(12, 16, 12, 16));
        bar.setAlignment(Pos.CENTER_LEFT);

        Button deleteBtn = new Button("🗑  Delete Selected");
        deleteBtn.getStyleClass().addAll("btn-danger");
        deleteBtn.setOnAction(e -> handleDeleteTask());

        Button toggleBtn = new Button("✔  Toggle Complete");
        toggleBtn.getStyleClass().addAll("btn-success");
        toggleBtn.setOnAction(e -> handleToggleTask());

        statusLabel = new Label("Ready.");
        statusLabel.getStyleClass().add("status-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(deleteBtn, toggleBtn, spacer, statusLabel);
        return bar;
    }

    // =========================================================================
    //  EVENT HANDLERS
    // =========================================================================

    /** Validates input and adds a new task. */
    private void handleAddTask() {
        String title = titleField.getText().trim();

        // --- Validation ---
        if (title.isEmpty()) {
            showStatus("⚠  Task title cannot be empty.", "error");
            titleField.requestFocus();
            return;
        }

        // Parse deadline (optional)
        LocalDateTime deadline = null;
        LocalDate selectedDate = deadlinePicker.getValue();
        if (selectedDate != null) {
            // Default time to end of day (23:59)
            deadline = LocalDateTime.of(selectedDate, LocalTime.of(23, 59));
        }

        String priority = priorityBox.getValue();

        // Create and add task
        Task task = new Task(title, deadline, priority);
        taskManager.addTask(task);

        // Save immediately
        saveTasks();
        refreshTaskList();

        // Clear inputs
        titleField.clear();
        deadlinePicker.setValue(null);
        priorityBox.setValue("Medium");
        titleField.requestFocus();

        showStatus("✅  Task added: "" + title + """, "success");
    }

    /** Deletes the selected task. */
    private void handleDeleteTask() {
        int index = taskListView.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showStatus("⚠  Please select a task to delete.", "error");
            return;
        }

        String title = taskManager.getTask(index).getTitle();
        taskManager.deleteTask(index);
        saveTasks();
        refreshTaskList();
        showStatus("🗑  Deleted: "" + title + """, "info");
    }

    /** Toggles completion of the selected task. */
    private void handleToggleTask() {
        int index = taskListView.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showStatus("⚠  Please select a task to toggle.", "error");
            return;
        }

        taskManager.toggleComplete(index);
        saveTasks();
        refreshTaskList();
        // Re-select same item
        taskListView.getSelectionModel().select(index);

        boolean done = taskManager.getTask(index).isCompleted();
        String title = taskManager.getTask(index).getTitle();
        showStatus((done ? "☑  Completed: " : "☐  Reopened: ") + """ + title + """, "success");
    }

    /** Toggles light/dark mode by swapping CSS classes on the root. */
    private void toggleDarkMode() {
        darkMode = !darkMode;
        if (darkMode) {
            scene.getRoot().getStyleClass().add("dark");
            darkModeBtn.setText("☀ Light Mode");
        } else {
            scene.getRoot().getStyleClass().remove("dark");
            darkModeBtn.setText("🌙 Dark Mode");
        }
    }

    // =========================================================================
    //  HELPERS
    // =========================================================================

    /** Syncs the ListView with the current state of TaskManager. */
    private void refreshTaskList() {
        observableTasks.setAll(taskManager.getAllTasks());
    }

    /** Persists current tasks to file. */
    private void saveTasks() {
        FileHandler.saveTasks(taskManager.getAllTasks());
    }

    /** Updates the status bar label with a styled message. */
    private void showStatus(String message, String type) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("error", "success", "info");
        statusLabel.getStyleClass().add(type);
    }

    // =========================================================================
    //  CUSTOM LIST CELL
    // =========================================================================

    /**
     * Custom ListCell that renders each task with:
     *  - Priority color indicator
     *  - Title (strikethrough if completed)
     *  - Deadline label
     *  - Priority badge
     */
    private static class TaskCell extends ListCell<Task> {

        private final HBox container    = new HBox(10);
        private final Label priorityDot = new Label();
        private final TextFlow titleFlow = new TextFlow();
        private final Text titleText    = new Text();
        private final Label deadlineLabel = new Label();
        private final Label priorityBadge = new Label();
        private final VBox textBox      = new VBox(2);
        private final Region spacer     = new Region();

        public TaskCell() {
            super();
            container.setAlignment(Pos.CENTER_LEFT);
            container.setPadding(new Insets(6, 8, 6, 8));
            container.getStyleClass().add("task-cell-box");

            priorityDot.setPrefWidth(10);
            priorityDot.setPrefHeight(10);
            priorityDot.getStyleClass().add("priority-dot");

            titleFlow.getChildren().add(titleText);
            titleText.getStyleClass().add("task-title-text");

            deadlineLabel.getStyleClass().add("deadline-label");
            priorityBadge.getStyleClass().add("priority-badge");

            HBox.setHgrow(spacer, Priority.ALWAYS);
            textBox.getChildren().addAll(titleFlow, deadlineLabel);
            HBox.setHgrow(textBox, Priority.ALWAYS);

            container.getChildren().addAll(priorityDot, textBox, spacer, priorityBadge);
        }

        @Override
        protected void updateItem(Task task, boolean empty) {
            super.updateItem(task, empty);

            if (empty || task == null) {
                setGraphic(null);
                setText(null);
                return;
            }

            // Title — strikethrough if completed
            titleText.setText(task.getTitle());
            titleText.setStrikethrough(task.isCompleted());
            titleText.setStyle(task.isCompleted()
                    ? "-fx-fill: #888888;"
                    : "");

            // Deadline
            deadlineLabel.setText("📅 " + task.getDeadlineString());

            // Priority badge and dot color
            String p = task.getPriority();
            priorityBadge.setText(p);
            priorityBadge.getStyleClass().removeAll("badge-low", "badge-medium", "badge-high");
            priorityDot.getStyleClass().removeAll("dot-low", "dot-medium", "dot-high");
            container.getStyleClass().removeAll("completed-task");

            switch (p) {
                case "High":
                    priorityBadge.getStyleClass().add("badge-high");
                    priorityDot.getStyleClass().add("dot-high");
                    break;
                case "Medium":
                    priorityBadge.getStyleClass().add("badge-medium");
                    priorityDot.getStyleClass().add("dot-medium");
                    break;
                default:
                    priorityBadge.getStyleClass().add("badge-low");
                    priorityDot.getStyleClass().add("dot-low");
            }

            if (task.isCompleted()) {
                container.getStyleClass().add("completed-task");
            }

            setGraphic(container);
        }
    }

    // =========================================================================
    //  MAIN
    // =========================================================================

    public static void main(String[] args) {
        launch(args);
    }
}
