package com.rd.mytodos;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    // Simple interface to notify MainActivity when a row is tapped for editing
    public interface OnTaskClickListener {
        void onTaskClick(Task task, int position);
    }

    private final ArrayList<Task> taskList;
    private final TaskDatabaseHelper dbHelper;
    private final OnTaskClickListener listener;

    public TaskAdapter(ArrayList<Task> taskList, TaskDatabaseHelper dbHelper, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.dbHelper = dbHelper;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.textTitle.setText(task.getTitle());
        holder.textPriority.setText(task.getPriority());

        // Set Priority Badge Colors
        if ("High".equals(task.getPriority())) {
            holder.textPriority.setBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.textPriority.setTextColor(Color.parseColor("#C62828"));
        } else if ("Medium".equals(task.getPriority())) {
            holder.textPriority.setBackgroundColor(Color.parseColor("#FFF8E1"));
            holder.textPriority.setTextColor(Color.parseColor("#F57F17"));
        } else {
            holder.textPriority.setBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.textPriority.setTextColor(Color.parseColor("#2E7D32"));
        }

        // Update pastel status box and text style
        updateVisualState(holder, task.isDone());

        // 1. Tap status box to toggle Done / Pending
        holder.textStatusIcon.setOnClickListener(v -> {
            boolean newState = !task.isDone();
            task.setDone(newState);
            dbHelper.updateTaskStatus(task.getId(), newState);
            updateVisualState(holder, newState);
        });

        // 2. Tap anywhere else on the row to open Edit Dialog
        holder.itemView.setOnClickListener(v -> {
            listener.onTaskClick(task, holder.getAdapterPosition());
        });
    }

    private void updateVisualState(TaskViewHolder holder, boolean isDone) {
        if (isDone) {
            holder.textStatusIcon.setText("✓");
            holder.textStatusIcon.setTextColor(Color.parseColor("#FFFFFF"));
            holder.textStatusIcon.setBackgroundResource(R.drawable.bg_status_done);
            holder.textTitle.setTypeface(null, Typeface.BOLD);
        } else {
            holder.textStatusIcon.setText("O");
            holder.textStatusIcon.setTextColor(Color.parseColor("#6200EE"));
            holder.textStatusIcon.setBackgroundResource(R.drawable.bg_status_pending);
            holder.textTitle.setTypeface(null, Typeface.NORMAL);
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textStatusIcon, textTitle, textPriority;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textStatusIcon = itemView.findViewById(R.id.textStatusIcon);
            textTitle = itemView.findViewById(R.id.textTaskTitle);
            textPriority = itemView.findViewById(R.id.textPriorityBadge);
        }
    }
}