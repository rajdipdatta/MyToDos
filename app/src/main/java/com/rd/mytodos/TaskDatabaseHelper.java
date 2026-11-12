package com.rd.mytodos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class TaskDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "simple_todo.db";
    private static final int DB_VERSION = 1;

    public TaskDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, priority TEXT, is_done INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS tasks");
        onCreate(db);
    }

    // 1. CREATE
    public long addTask(String title, String priority) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("priority", priority);
        cv.put("is_done", 0);
        long id = db.insert("tasks", null, cv);
        db.close();
        return id;
    }

    // 2. READ
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM tasks ORDER BY id DESC", null);
        if (c.moveToFirst()) {
            do {
                list.add(new Task(
                        c.getInt(0),
                        c.getString(1),
                        c.getString(2),
                        c.getInt(3) == 1
                ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    // 3. UPDATE (Title & Priority)
    public void updateTask(int id, String title, String priority) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("priority", priority);
        db.update("tasks", cv, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 3b. UPDATE (Done Status)
    public void updateTaskStatus(int id, boolean isDone) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_done", isDone ? 1 : 0);
        db.update("tasks", cv, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 4. DELETE
    public void deleteTask(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("tasks", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
