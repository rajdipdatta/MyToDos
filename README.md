# MyToDos 📝

A clean, responsive, and lightweight Android To-Do application built in Java using Android SDK, Material Design components, and SQLite for persistent local storage.

---

## 📱 App Screenshot

| Main Screen (`MainActivity`) |
| :---: |
| ![MainActivity Screen](screenshot.png) |

---

## 📖 User Stories

As a user of **MyToDos**, I can:

1. **View Grouped To-Do List**: See all my tasks dynamically grouped under creation date headers (`TODAY`, `YESTERDAY`, or formatted dates like `MAY 14, 2025`), sorted in descending order of dates (newest first).
2. **Add New Tasks**: Tap the floating action button (`+`) to open a dialog where I can enter a task title and assign a priority level (*High*, *Medium*, or *Low*).
3. **Toggle Completion Status**: Tap the status icon (`O` / `✓`) on any task item to instantly toggle between Pending (`O`) and Completed (`✓`).
4. **Edit Existing Tasks**: Tap anywhere on a task row to bring up the edit dialog, allowing me to modify the task title or priority level.
5. **Swipe to Delete**: Swipe a task item to the left to quickly delete it from the list, accompanied by a custom red canvas swipe background and trash icon visual feedback. Header rows are locked and protected from deletion.
6. **Data Persistence**: Have all tasks, creation dates, and completion statuses automatically saved to an on-device SQLite database, ensuring data persists across app restarts.

---

## 🏗 Architectural Details

The application is structured following the classic **Model-View-Controller (MVC)** architectural pattern combined with Android SQLite local persistence.

```
+-------------------------------------------------------------------+
|                            VIEW LAYER                             |
|  - activity_main.xml (CoordinatorLayout, Toolbar, RecyclerView)   |
|  - item_date_header.xml (Date section pill header layout)         |
|  - item_task.xml (Task Row layout with Status & Priority badges)   |
|  - dialog_task.xml (Custom AlertDialog input view)                |
+-------------------------------------------------------------------+
                                  ^
                                  |
                                  v
+-------------------------------------------------------------------+
|                         CONTROLLER LAYER                          |
|  - MainActivity.java (Event handling, Dialog management, Touch)   |
|  - TaskAdapter.java (Multi-viewtype Adapter & ViewHolder binding) |
|  - TaskListItem.java (Header / Task row wrapper model)            |
+-------------------------------------------------------------------+
                                  ^
                                  |
                                  v
+-------------------------------------------------------------------+
|                            MODEL LAYER                            |
|  - Task.java (POJO Data Model with createdDate)                   |
|  - TaskDatabaseHelper.java (SQLiteOpenHelper Data Access Layer)   |
+-------------------------------------------------------------------+
```

### 1. Model Layer
- **`Task.java`**: Data transfer object (POJO) representing a task item with properties:
  - `id` (`int`): Database primary key.
  - `title` (`String`): Descriptive text for the task.
  - `priority` (`String`): Task priority (`"High"`, `"Medium"`, or `"Low"`).
  - `isDone` (`boolean`): Task completion status.
  - `createdDate` (`String`): Creation date formatted as `yyyy-MM-dd`.
- **`TaskDatabaseHelper.java`**: Manages SQLite database creation and CRUD operations.
  - **Database Name**: `simple_todo.db`
  - **Database Version**: `2`
  - **Table Schema**:
    ```sql
    CREATE TABLE tasks (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        title TEXT,
        priority TEXT,
        is_done INTEGER,
        created_date TEXT
    );
    ```
  - **Data Operations**:
    - `addTask(String title, String priority)`: Inserts a new task with today's date (`yyyy-MM-dd`).
    - `getAllTasks()`: Queries all tasks ordered by `created_date DESC, id DESC`.
    - `updateTask(int id, String title, String priority)`: Updates title and priority of a task.
    - `updateTaskStatus(int id, boolean isDone)`: Updates completion status.
    - `deleteTask(int id)`: Removes a task by ID.

### 2. View Layer
- **`activity_main.xml`**: Root layout using `CoordinatorLayout` containing:
  - Top `Toolbar` with custom centered title (`MY TO-DO LIST`) and custom app icon frame.
  - `RecyclerView` (`recyclerViewTasks`) for rendering grouped date headers and task rows.
  - Floating Action Button (`fabAddTask`) positioned at the bottom right.
- **`item_date_header.xml`**: Date section pill header view.
- **`item_task.xml`**: Individual task row view featuring:
  - Status toggle container (`textStatusIcon`).
  - Task title text view (`textTaskTitle`).
  - Color-coded priority pill badge (`textPriorityBadge`).
- **`dialog_task.xml`**: Dialog view inflating an `EditText` for task input and a `Spinner` for priority selection.

### 3. Controller Layer
- **`TaskListItem.java`**: Wrapper class representing either a `TYPE_HEADER` or a `TYPE_TASK` for heterogeneous `RecyclerView` rendering.
- **`MainActivity.java`**:
  - Initializes the Toolbar, database connection, and RecyclerView adapter.
  - `loadTasks()`: Queries tasks from database, detects date transitions, inserts date header items (`TODAY`, `YESTERDAY`, `MMM dd, yyyy`), and populates `displayList`.
  - Implements `showTaskDialog()` for creating and editing tasks using `AlertDialog`.
  - Configures `ItemTouchHelper` with `SimpleCallback` for swipe-left-to-delete gesture, locking header rows (`getSwipeDirs` returns `0` for headers) and showing red delete background on task rows.
- **`TaskAdapter.java`**:
  - Multi-viewtype adapter handling `TYPE_HEADER` (`HeaderViewHolder`) and `TYPE_TASK` (`TaskViewHolder`).
  - Applies color coding to priority badges:
    - **High**: Red tint (`#FFEBEE` / `#C62828`)
    - **Medium**: Yellow tint (`#FFF8E1` / `#F57F17`)
    - **Low**: Green tint (`#E8F5E9` / `#2E7D32`)
  - Updates visual status state (`✓` with purple filled background vs `O` with outlined background and normal text weight).
  - Delegates row click events to `MainActivity` via `OnTaskClickListener`.

---

## 🛠 Tech Stack & Requirements

- **Language**: Java
- **UI Framework**: Android XML Layouts, Material Components (`com.google.android.material`)
- **Database**: Android SQLite (`SQLiteOpenHelper`)
- **Target SDK**: 37
- **Minimum SDK**: 23 (Android 6.0 Marshmallow)
- **Java Compatibility**: JDK 11

---

## 🚀 Getting Started

1. Clone or open the project repository in **Android Studio**.
2. Sync the project with Gradle files (`build.gradle.kts`).
3. Select an Android Emulator or connected physical device running API 23 or higher.
4. Click **Run** (`Shift + F10`) to build and launch **MyToDos**.
