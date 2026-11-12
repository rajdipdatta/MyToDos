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

1. **View To-Do List**: See all my tasks displayed in a clean list under a "TODAY" section, sorted with the newest tasks at the top.
2. **Add New Tasks**: Tap the floating action button (`+`) to open a dialog where I can enter a task title and assign a priority level (*High*, *Medium*, or *Low*).
3. **Toggle Completion Status**: Tap the status icon (`O` / `✓`) on any task item to instantly toggle between Pending (`O`) and Completed (`✓`).
4. **Edit Existing Tasks**: Tap anywhere on a task row to bring up the edit dialog, allowing me to modify the task title or priority level.
5. **Swipe to Delete**: Swipe a task item to the left to quickly delete it from the list, accompanied by a custom red canvas swipe background and trash icon visual feedback.
6. **Data Persistence**: Have all tasks and their completion statuses automatically saved to an on-device SQLite database, ensuring data persists across app restarts.

---

## 🏗 Architectural Details

The application is structured following the classic **Model-View-Controller (MVC)** architectural pattern combined with Android SQLite local persistence.

```
+-------------------------------------------------------------------+
|                            VIEW LAYER                             |
|  - activity_main.xml (CoordinatorLayout, Toolbar, RecyclerView)   |
|  - item_task.xml (Task Row layout with Status & Priority badges)   |
|  - dialog_task.xml (Custom AlertDialog input view)                |
+-------------------------------------------------------------------+
                                  ^
                                  |
                                  v
+-------------------------------------------------------------------+
|                         CONTROLLER LAYER                          |
|  - MainActivity.java (Event handling, Dialog management, Touch)   |
|  - TaskAdapter.java (RecyclerView Adapter & ViewHolder binding)   |
+-------------------------------------------------------------------+
                                  ^
                                  |
                                  v
+-------------------------------------------------------------------+
|                            MODEL LAYER                            |
|  - Task.java (POJO Data Model)                                    |
|  - TaskDatabaseHelper.java (SQLiteOpenHelper Data Access Layer)   |
+-------------------------------------------------------------------+
```

### 1. Model Layer
- **`Task.java`**: Data transfer object (POJO) representing a task item with properties:
  - `id` (`int`): Database primary key.
  - `title` (`String`): Descriptive text for the task.
  - `priority` (`String`): Task priority (`"High"`, `"Medium"`, or `"Low"`).
  - `isDone` (`boolean`): Task completion status.
- **`TaskDatabaseHelper.java`**: Manages SQLite database creation and CRUD operations.
  - **Database Name**: `simple_todo.db`
  - **Database Version**: `1`
  - **Table Schema**:
    ```sql
    CREATE TABLE tasks (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        title TEXT,
        priority TEXT,
        is_done INTEGER
    );
    ```
  - **Data Operations**:
    - `addTask(String title, String priority)`: Inserts a new task.
    - `getAllTasks()`: Queries all tasks ordered by `id DESC`.
    - `updateTask(int id, String title, String priority)`: Updates title and priority of a task.
    - `updateTaskStatus(int id, boolean isDone)`: Updates completion status.
    - `deleteTask(int id)`: Removes a task by ID.

### 2. View Layer
- **`activity_main.xml`**: Root layout using `CoordinatorLayout` containing:
  - Top `Toolbar` with custom centered title (`MY TO-DO LIST`) and custom app icon frame.
  - Section indicator (`TODAY` badge).
  - `RecyclerView` (`recyclerViewTasks`) for rendering task rows.
  - Floating Action Button (`fabAddTask`) positioned at the bottom right.
- **`item_task.xml`**: Individual task row view featuring:
  - Status toggle container (`textStatusIcon`).
  - Task title text view (`textTaskTitle`).
  - Color-coded priority pill badge (`textPriorityBadge`).
- **`dialog_task.xml`**: Dialog view inflating an `EditText` for task input and a `Spinner` for priority selection.

### 3. Controller Layer
- **`MainActivity.java`**:
  - Initializes the Toolbar, database connection, and RecyclerView adapter.
  - Implements `showTaskDialog()` for creating and editing tasks using `AlertDialog`.
  - Configures `ItemTouchHelper` with `SimpleCallback` for swipe-left-to-delete gesture, rendering a red background (`#D93025`) and white delete icon during swipe.
- **`TaskAdapter.java`**:
  - Binds task data to `TaskViewHolder`.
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
