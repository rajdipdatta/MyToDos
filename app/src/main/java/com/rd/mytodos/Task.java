package com.rd.mytodos;

public class Task {
    private int id; // Primary Key from SQLite
    private String title;
    private String priority;
    private boolean isDone;

    public Task(int id, String title, String priority, boolean isDone) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.isDone = isDone;
    }

    // Getter methods
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getPriority() { return priority; }
    public boolean isDone() { return isDone; }

    // Setter methods (Add these to fix the error)
    public void setTitle(String title) { this.title = title; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDone(boolean done) { isDone = done; }
}