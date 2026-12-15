package com.rd.mytodos;

import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

/**
 * MainActivity serves as the main UI screen and Controller of the application.
 * It manages the Toolbar, RecyclerView, Database interactions, Priority Sorting, Task Dialogs, and Swipe-to-Delete gestures.
 */
public class MainActivity extends AppCompatActivity {

    private ArrayList<TaskListItem> displayList; // List holding both date headers and task items
    private TaskAdapter adapter;
    private TaskDatabaseHelper dbHelper;
    private boolean isHighToLow = true;           // Sorting flag: true = High-to-Low, false = Low-to-High

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Step 1: Setup Custom Toolbar & Priority Sort Icon ---
        Toolbar toolbar = findViewById(R.id.topToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Hide default left-aligned title
        }

        // Handle Sort Icon Click (Top Right of Toolbar)
        ImageView btnSortPriority = findViewById(R.id.btnSortPriority);
        btnSortPriority.setOnClickListener(v -> {
            isHighToLow = !isHighToLow; // Toggle sort direction
            loadTasks();                 // Reload & re-sort task list

            // User friendly toast feedback
            String message = isHighToLow
                    ? "Sorted by Priority: High -> Low"
                    : "Sorted by Priority: Low -> High";
            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
        });

        // --- Step 2: Initialize Database and Data List ---
        dbHelper = new TaskDatabaseHelper(this);
        displayList = new ArrayList<>();

        // --- Step 3: Setup RecyclerView and Adapter ---
        RecyclerView recyclerView = findViewById(R.id.recyclerViewTasks);

        adapter = new TaskAdapter(displayList, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(Task task) {
                // Row clicked -> Open Edit Task dialog
                showTaskDialog(task);
            }

            @Override
            public void onTaskStatusToggle(Task task) {
                // Status icon tapped -> Toggle Done/Pending in SQLite and reload list
                boolean newState = !task.isDone();
                task.setDone(newState);
                dbHelper.updateTaskStatus(task.getId(), newState);
                loadTasks();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // --- Step 4: Load tasks grouped by date and sorted by priority ---
        loadTasks();

        // --- Step 5: Floating Action Button (FAB) -> Add New Task ---
        FloatingActionButton fabAdd = findViewById(R.id.fabAddTask);
        fabAdd.setOnClickListener(v -> showTaskDialog(null));

        // --- Step 6: Setup Swipe Left to Delete Gesture ---
        setupSwipeToDelete(recyclerView);
    }

    /**
     * Loads all tasks from SQLite database, sorts them by creation date descending
     * and by priority according to current isHighToLow setting, inserts Date Headers,
     * and updates the RecyclerView.
     */
    private void loadTasks() {
        displayList.clear();
        ArrayList<Task> tasksFromDb = dbHelper.getAllTasks();

        // Sort tasks: Primary = Date DESC, Secondary = Priority (High->Low or Low->High), Tertiary = ID DESC
        Collections.sort(tasksFromDb, (t1, t2) -> {
            int dateCompare = t2.getCreatedDate().compareTo(t1.getCreatedDate());
            if (dateCompare != 0) {
                return dateCompare; // Date descending
            }

            int p1 = getPriorityValue(t1.getPriority());
            int p2 = getPriorityValue(t2.getPriority());
            if (p1 != p2) {
                return isHighToLow ? Integer.compare(p2, p1) : Integer.compare(p1, p2);
            }

            return Integer.compare(t2.getId(), t1.getId());
        });

        String lastDate = "";
        for (Task task : tasksFromDb) {
            String taskDate = task.getCreatedDate();
            // Whenever creation date changes, insert a new Date Header item first
            if (!taskDate.equals(lastDate)) {
                lastDate = taskDate;
                String headerTitle = formatDateHeader(taskDate);
                displayList.add(new TaskListItem(headerTitle));
            }
            // Add the task item right below its date header
            displayList.add(new TaskListItem(task));
        }

        adapter.notifyDataSetChanged();
    }

    /**
     * Helper method to map priority levels to numeric values for sorting.
     * High = 3, Medium = 2, Low = 1
     */
    private int getPriorityValue(String priority) {
        if ("High".equals(priority)) return 3;
        if ("Medium".equals(priority)) return 2;
        if ("Low".equals(priority)) return 1;
        return 0;
    }

    /**
     * Formats a raw date string ("yyyy-MM-dd") into user-friendly headers like "TODAY", "YESTERDAY", or "MAY 14, 2025".
     */
    private String formatDateHeader(String dateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        // Calculate yesterday's date
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        String yesterday = sdf.format(cal.getTime());

        if (dateStr.equals(today)) {
            return "TODAY";
        } else if (dateStr.equals(yesterday)) {
            return "YESTERDAY";
        } else {
            try {
                Date date = sdf.parse(dateStr);
                if (date != null) {
                    SimpleDateFormat displaySdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    return displaySdf.format(date).toUpperCase();
                }
            } catch (Exception ignored) {}
            return dateStr;
        }
    }

    /**
     * Reusable Dialog for BOTH adding a new task and editing an existing task.
     * @param taskToEdit null for Add Mode, or existing Task object for Edit Mode.
     */
    private void showTaskDialog(Task taskToEdit) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null);
        EditText editTitle = dialogView.findViewById(R.id.editDialogTitle);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinnerDialogPriority);

        // Populate Priority Spinner options
        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities);
        spinnerPriority.setAdapter(spinnerAdapter);

        // Pre-fill existing data if editing an existing task
        if (taskToEdit != null) {
            editTitle.setText(taskToEdit.getTitle());
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equals(taskToEdit.getPriority())) {
                    spinnerPriority.setSelection(i);
                    break;
                }
            }
        }

        // Build and display AlertDialog
        new AlertDialog.Builder(this)
                .setTitle(taskToEdit == null ? "Add New Task" : "Edit Task")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String title = editTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Task name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String priority = spinnerPriority.getSelectedItem().toString();

                    if (taskToEdit == null) {
                        // ADD MODE: Insert into database
                        dbHelper.addTask(title, priority);
                    } else {
                        // EDIT MODE: Update existing task in database
                        dbHelper.updateTask(taskToEdit.getId(), title, priority);
                    }
                    loadTasks(); // Reload RecyclerView list
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Configures ItemTouchHelper for swipe-left-to-delete behavior on task rows.
     * Prevents swiping on Date Header rows and draws a red background with trash icon during swipe.
     */
    private void setupSwipeToDelete(RecyclerView recyclerView) {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public int getSwipeDirs(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder viewHolder) {
                // Disable swiping for Date Header rows
                if (viewHolder instanceof TaskAdapter.HeaderViewHolder) {
                    return 0;
                }
                return super.getSwipeDirs(rv, viewHolder);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false; // Drag & drop reordering is disabled
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                if (pos >= 0 && pos < displayList.size()) {
                    TaskListItem item = displayList.get(pos);
                    if (item.getType() == TaskListItem.TYPE_TASK && item.getTask() != null) {
                        // Delete task record from SQLite database
                        dbHelper.deleteTask(item.getTask().getId());
                        loadTasks(); // Refresh list UI
                        Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                // Draw custom red background and white delete icon when swiping left
                if (vh instanceof TaskAdapter.TaskViewHolder && dX < 0) {
                    View itemView = vh.itemView;
                    ColorDrawable background = new ColorDrawable(Color.parseColor("#D93025"));
                    background.setBounds(itemView.getRight() + ((int) dX), itemView.getTop(), itemView.getRight(), itemView.getBottom());
                    background.draw(c);

                    Drawable icon = ContextCompat.getDrawable(MainActivity.this, android.R.drawable.ic_menu_delete);
                    if (icon != null) {
                        int iconMargin = (itemView.getHeight() - 64) / 2;
                        icon.setTint(Color.WHITE);
                        icon.setBounds(
                                itemView.getRight() - iconMargin - 64,
                                itemView.getTop() + iconMargin,
                                itemView.getRight() - iconMargin,
                                itemView.getBottom() - iconMargin
                        );
                        icon.draw(c);
                    }
                }
                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }
}
