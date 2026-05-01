# 📋 JavaFX To-Do List Application

A clean, feature-rich To-Do List desktop app built with **Java + JavaFX**.

---

## ✨ Features

| Feature | Details |
|---|---|
| ➕ Add Tasks | Title, deadline (date picker), priority (Low/Medium/High) |
| 🗑 Delete Tasks | Remove selected task with one click |
| ✅ Toggle Complete | Mark/unmark tasks as done (strikethrough in list) |
| 📅 Deadlines | Optional date picker, displayed in every task row |
| 🎨 Priority Colors | Green = Low · Amber = Medium · Red = High |
| 💾 Auto-Save | Tasks saved to `tasks.txt` on every change and on close |
| 🔄 Auto-Load | Tasks loaded automatically from `tasks.txt` on start |
| 🌙 Dark Mode | Toggle between Light and Dark themes |

---

## 🗂 Project Structure

```
TodoApp/
 ├── Main.java          ← JavaFX UI + event handling
 ├── Task.java          ← Task data model (title, status, deadline, priority)
 ├── TaskManager.java   ← Business logic (add, delete, toggle)
 ├── FileHandler.java   ← File persistence (save/load tasks.txt)
 ├── style.css          ← Light & Dark mode CSS stylesheet
 └── README.md          ← You are here
```

---

## 🚀 Setup & Running

### Prerequisites

- **Java JDK 11+** installed
- **JavaFX SDK** downloaded separately (required since JDK 11+)

### Step 1 — Download JavaFX SDK

1. Go to: https://gluonhq.com/products/javafx/
2. Download **JavaFX SDK** (choose your OS)
3. Extract to a folder, e.g.:
   - Windows: `C:\javafx-sdk-21`
   - macOS/Linux: `/opt/javafx-sdk-21`

### Step 2 — Compile

Navigate to the `TodoApp/` directory, then run:

**Windows (Command Prompt):**
```
javac --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls *.java
```

**macOS / Linux:**
```bash
javac --module-path /opt/javafx-sdk-21/lib --add-modules javafx.controls *.java
```

### Step 3 — Run

**Windows:**
```
java --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls Main
```

**macOS / Linux:**
```bash
java --module-path /opt/javafx-sdk-21/lib --add-modules javafx.controls Main
```

> 💡 **Tip:** Create a `run.bat` (Windows) or `run.sh` (Mac/Linux) with the above command so you don't have to type it every time.

---

## 🎯 How to Use

1. **Add a task** — Type in the title field, optionally pick a deadline and priority, then click **＋ Add Task** (or press Enter)
2. **Complete a task** — Select it in the list, click **✔ Toggle Complete** — the title gets a strikethrough
3. **Delete a task** — Select it, click **🗑 Delete Selected**
4. **Dark Mode** — Click **🌙 Dark Mode** button in the top-right corner
5. **Auto-save** — All changes are saved automatically; `tasks.txt` appears in the same folder

---

## 💾 Data File Format

Tasks are saved in `tasks.txt` in a simple pipe-delimited format:

```
Buy groceries|false|High|2025-12-31 23:59
Read a book|true|Low|No Deadline
Study JavaFX|false|Medium|2025-11-15 23:59
```

Fields: `title | completed | priority | deadline`

- `completed` is `true` or `false`
- `priority` is `Low`, `Medium`, or `High`
- `deadline` is `yyyy-MM-dd HH:mm` or `No Deadline`

---

## 🧰 Troubleshooting

| Problem | Fix |
|---|---|
| `Error: JavaFX runtime components are missing` | Make sure `--module-path` points to the correct JavaFX `lib` folder |
| `style.css not found` | Make sure `style.css` is in the **same directory** as the `.java` files when you run |
| App opens but list is empty | Normal on first run — `tasks.txt` is created automatically when you add a task |
| Malformed line warnings in console | A corrupted line in `tasks.txt` was skipped — the rest of your tasks are safe |

---

## 🔧 Customization Ideas

- Add a **time picker** (hours + minutes) alongside the date picker
- Add **task editing** (double-click to rename)
- Add **sorting** by priority or deadline
- Add **categories/tags** for grouping tasks
- Swap `tasks.txt` for JSON using a library like Gson

---

*Built with ❤️ using Java + JavaFX*
