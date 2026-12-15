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
2. **Toggle Priority Sorting**: Tap the sort icon on the top right of the Toolbar to toggle task ordering priority-wise (**High to Low** or **Low to High**) with clear toast feedback.
3. **Add New Tasks**: Tap the floating action button (`+`) to open a dialog where I can enter a task title and assign a priority level (*High*, *Medium*, or *Low*).
4. **Toggle Completion Status**: Tap the status icon (`O` / `✓`) on any task item to instantly toggle between Pending (`O`) and Completed (`✓`).
5. **Edit Existing Tasks**: Tap anywhere on a task row to bring up the edit dialog, allowing me to modify the task title or priority level.
6. **Swipe to Delete**: Swipe a task item to the left to quickly delete it from the list, accompanied by a custom red canvas swipe background and trash icon visual feedback. Header rows are locked and protected from deletion.
7. **Data Persistence**: Have all tasks, creation dates, and completion statuses automatically saved to an on-device SQLite database, ensuring data persists across app restarts.

---

## 🏗 Architectural Details

The application is structured following the classic **Model-View-Controller (MVC)** architectural pattern combined with Android SQLite local persistence.

```
+-------------------------------------------------------------------+
|                            VIEW LAYER                             |
|  - activity_main.xml (CoordinatorLayout, Toolbar, RecyclerView)   |
|  - ic_sort.xml (Vector drawable sort icon for Toolbar)            |
|  - item_date_header.xml (Date section pill header layout)         |
|  - item_task.xml (Task Row layout with Status & Priority badges)   |
|  - dialog_task.xml (Custom AlertDialog input view)                |
+-------------------------------------------------------------------+
                                  ^
                                  |
                                  v
+-------------------------------------------------------------------+
|                         CONTROLLER LAYER                          |
|  - MainActivity.java (Event handling, Priority Sort, Touch)       |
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

### 2. View Layer
- **`activity_main.xml`**: Root layout containing top `Toolbar` with app logo, title, and right-aligned priority sort icon (`btnSortPriority`), along with `RecyclerView` (`recyclerViewTasks`) and FAB (`fabAddTask`).
- **`ic_sort.xml`**: Vector drawable for the Toolbar sort icon button.
- **`item_date_header.xml`**: Date section pill header view.
- **`item_task.xml`**: Individual task row view featuring status toggle icon, title, and priority pill.
- **`dialog_task.xml`**: Dialog view inflating an `EditText` for title and a `Spinner` for priority.

### 3. Controller Layer
- **`TaskListItem.java`**: Wrapper class representing either a `TYPE_HEADER` or a `TYPE_TASK` for heterogeneous `RecyclerView` rendering.
- **`MainActivity.java`**:
  - `btnSortPriority` click listener toggles `isHighToLow` flag and re-sorts tasks.
  - `loadTasks()`: Uses `Collections.sort` with custom comparator to order tasks by `created_date DESC`, then priority (`High`=3, `Medium`=2, `Low`=1 based on sort mode), then `id DESC`.
  - Manages `showTaskDialog()` and `setupSwipeToDelete()`.
- **`TaskAdapter.java`**: Multi-viewtype adapter for rendering date headers and tasks with priority color badges.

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
