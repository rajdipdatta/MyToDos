package com.rd.mytodos;

/**
 * TaskListItem is a wrapper model class used by TaskAdapter to support multiple view types in RecyclerView.
 * A single item in the list can either be:
 * 1. A Date Header (TYPE_HEADER = 0) e.g., "TODAY", "YESTERDAY", "MAY 14, 2025"
 * 2. A Task Item (TYPE_TASK = 1) containing task details.
 */
public class TaskListItem {
    // Constants used to identify item view type in RecyclerView
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_TASK = 1;

    private final int type;
    private final String headerText;
    private final Task task;

    /**
     * Constructor for Date Header items.
     * @param headerText Label string for the date header (e.g. "TODAY")
     */
    public TaskListItem(String headerText) {
        this.type = TYPE_HEADER;
        this.headerText = headerText;
        this.task = null;
    }

    /**
     * Constructor for Task items.
     * @param task The Task model object containing task details
     */
    public TaskListItem(Task task) {
        this.type = TYPE_TASK;
        this.headerText = null;
        this.task = task;
    }

    // --- Getter Methods ---
    public int getType() { return type; }
    public String getHeaderText() { return headerText; }
    public Task getTask() { return task; }
}
