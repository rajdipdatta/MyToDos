package com.rd.mytodos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * TaskDatabaseHelper manages SQLite database operations (CRUD: Create, Read, Update, Delete).
 * Extends SQLiteOpenHelper which simplifies database creation and version management in Android.
 */
public class TaskDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "simple_todo.db"; // Database file name
    private static final int DB_VERSION = 2;               // Incremented version to add created_date column

    public TaskDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /**
     * Called automatically when the database is created for the first time.
     * Executes SQL to create the 'tasks' table with required columns.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "priority TEXT, " +
                "is_done INTEGER, " +
                "created_date TEXT)");
    }

    /**
     * Called when database version is upgraded.
     * Ensures database schema upgrades seamlessly without deleting user data.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Upgrade from version 1 to 2: Add created_date column and populate existing rows
            db.execSQL("ALTER TABLE tasks ADD COLUMN created_date TEXT");
            String today = getCurrentDateString();
            db.execSQL("UPDATE tasks SET created_date = '" + today + "' WHERE created_date IS NULL");
        }
    }

    /**
     * Helper method to get the current system date as a formatted string "yyyy-MM-dd".
     */
    private String getCurrentDateString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    /**
     * CREATE: Inserts a new task record into SQLite database with today's date.
     * @param title Description of the task
     * @param priority Priority level ("High", "Medium", "Low")
     * @return Row ID of newly inserted task record
     */
    public long addTask(String title, String priority) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("priority", priority);
        cv.put("is_done", 0); // 0 = false (pending)
        cv.put("created_date", getCurrentDateString());

        long id = db.insert("tasks", null, cv);
        db.close(); // Always close database connection when done
        return id;
    }

    /**
     * READ: Fetches all tasks from database ordered by creation date (descending) and ID (descending).
     * @return ArrayList of Task objects sorted newest first
     */
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        // Query tasks ordered by date descending (newest dates first) and ID descending
        Cursor c = db.rawQuery("SELECT * FROM tasks ORDER BY created_date DESC, id DESC", null);

        if (c.moveToFirst()) {
            int dateColIndex = c.getColumnIndex("created_date");
            do {
                int id = c.getInt(0);
                String title = c.getString(1);
                String priority = c.getString(2);
                boolean isDone = c.getInt(3) == 1;

                // Safely read created_date column with fallback if null
                String createdDate = (dateColIndex != -1 && !c.isNull(dateColIndex))
                        ? c.getString(dateColIndex)
                        : getCurrentDateString();

                list.add(new Task(id, title, priority, isDone, createdDate));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }

    /**
     * UPDATE: Modifies the title and priority of an existing task by its ID.
     */
    public void updateTask(int id, String title, String priority) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("priority", priority);

        db.update("tasks", cv, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * UPDATE STATUS: Updates the completion status (is_done) of a task by its ID.
     */
    public void updateTaskStatus(int id, boolean isDone) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_done", isDone ? 1 : 0); // Store 1 for true, 0 for false

        db.update("tasks", cv, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * DELETE: Deletes a task record from SQLite database by its ID.
     */
    public void deleteTask(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("tasks", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
