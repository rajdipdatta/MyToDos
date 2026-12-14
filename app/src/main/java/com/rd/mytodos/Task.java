package com.rd.mytodos;

/**
 * Task is a Data Model (POJO - Plain Old Java Object) class.
 * It represents a single To-Do item with its properties like id, title, priority,
 * completion status, and creation date.
 */
public class Task {
    private int id;             // Primary key generated automatically by SQLite
    private String title;       // Description of the task
    private String priority;    // Priority level: "High", "Medium", or "Low"
    private boolean isDone;     // true if completed, false if pending
    private String createdDate; // Date formatted as "yyyy-MM-dd"

    /**
     * Constructor to initialize a Task object with all its fields.
     */
    public Task(int id, String title, String priority, boolean isDone, String createdDate) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.isDone = isDone;
        this.createdDate = createdDate;
    }

    // --- Getter Methods ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getPriority() { return priority; }
    public boolean isDone() { return isDone; }
    public String getCreatedDate() { return createdDate; }

    // --- Setter Methods ---
    public void setTitle(String title) { this.title = title; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDone(boolean done) { isDone = done; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
}
