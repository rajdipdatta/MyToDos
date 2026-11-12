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
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Task> taskList;
    private TaskAdapter adapter;
    private TaskDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inside onCreate(), right below setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.topToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Hides default left-aligned title
        }

        dbHelper = new TaskDatabaseHelper(this);
        taskList = dbHelper.getAllTasks();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewTasks);

        // Pass a click listener so tapping a row opens the Edit dialog
        adapter = new TaskAdapter(taskList, dbHelper, (task, position) -> {
            showTaskDialog(task, position);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Tapping FAB opens the Add dialog (passing null means "Add Mode")
        FloatingActionButton fabAdd = findViewById(R.id.fabAddTask);
        fabAdd.setOnClickListener(v -> showTaskDialog(null, -1));

        setupSwipeToDelete(recyclerView);
    }

    // Reused for BOTH adding a new task and editing an existing task
    private void showTaskDialog(Task taskToEdit, int position) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null);
        EditText editTitle = dialogView.findViewById(R.id.editDialogTitle);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinnerDialogPriority);

        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities);
        spinnerPriority.setAdapter(spinnerAdapter);

        // Pre-fill data if we are editing an existing task
        if (taskToEdit != null) {
            editTitle.setText(taskToEdit.getTitle());
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equals(taskToEdit.getPriority())) {
                    spinnerPriority.setSelection(i);
                    break;
                }
            }
        }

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
                        // ADD MODE
                        long newId = dbHelper.addTask(title, priority);
                        taskList.add(0, new Task((int) newId, title, priority, false));
                        adapter.notifyItemInserted(0);
                    } else {
                        // EDIT MODE
                        dbHelper.updateTask(taskToEdit.getId(), title, priority);
                        taskToEdit.setTitle(title);
                        taskToEdit.setPriority(priority);
                        adapter.notifyItemChanged(position);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Swipe LEFT only -> Shows Red background with Delete icon
    private void setupSwipeToDelete(RecyclerView recyclerView) {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                Task task = taskList.get(pos);

                dbHelper.deleteTask(task.getId());
                taskList.remove(pos);
                adapter.notifyItemRemoved(pos);
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                View itemView = vh.itemView;

                if (dX < 0) { // Swiping Left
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


/*
ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
 */