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

/**
 * TaskAdapter is a custom RecyclerView Adapter supporting multiple view types:
 * 1. Date Header (item_date_header.xml)
 * 2. Task Item (item_task.xml)
 *
 * It binds task and header data to the visual views inside RecyclerView.
 */
public class TaskAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Interface definition for callbacks when a user clicks on a task row or toggles completion status.
     */
    public interface OnTaskClickListener {
        void onTaskClick(Task task);         // Triggered when user taps a task row to edit
        void onTaskStatusToggle(Task task);  // Triggered when user taps status checkbox/icon
    }

    private final ArrayList<TaskListItem> itemList;
    private final OnTaskClickListener listener;

    public TaskAdapter(ArrayList<TaskListItem> itemList, OnTaskClickListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    /**
     * Determines whether the item at position is a Date Header (0) or a Task Row (1).
     */
    @Override
    public int getItemViewType(int position) {
        return itemList.get(position).getType();
    }

    /**
     * Inflates the appropriate XML layout based on viewType and creates corresponding ViewHolder.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TaskListItem.TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_date_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
            return new TaskViewHolder(view);
        }
    }

    /**
     * Binds data from itemList to the views in ViewHolder based on position and item type.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TaskListItem item = itemList.get(position);

        if (holder instanceof HeaderViewHolder) {
            // --- BIND DATE HEADER ---
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.textDateHeader.setText(item.getHeaderText());

        } else if (holder instanceof TaskViewHolder) {
            // --- BIND TASK ITEM ---
            TaskViewHolder taskHolder = (TaskViewHolder) holder;
            Task task = item.getTask();

            taskHolder.textTitle.setText(task.getTitle());
            taskHolder.textPriority.setText(task.getPriority());

            // Color-code priority badges based on task priority level
            if ("High".equals(task.getPriority())) {
                taskHolder.textPriority.setBackgroundColor(Color.parseColor("#FFEBEE")); // Soft Red
                taskHolder.textPriority.setTextColor(Color.parseColor("#C62828"));       // Dark Red
            } else if ("Medium".equals(task.getPriority())) {
                taskHolder.textPriority.setBackgroundColor(Color.parseColor("#FFF8E1")); // Soft Yellow
                taskHolder.textPriority.setTextColor(Color.parseColor("#F57F17"));       // Dark Yellow
            } else {
                taskHolder.textPriority.setBackgroundColor(Color.parseColor("#E8F5E9")); // Soft Green
                taskHolder.textPriority.setTextColor(Color.parseColor("#2E7D32"));       // Dark Green
            }

            // Update status icon box style and text formatting (bold if done)
            updateVisualState(taskHolder, task.isDone());

            // 1. Tap status box -> Toggle Done / Pending
            taskHolder.textStatusIcon.setOnClickListener(v -> listener.onTaskStatusToggle(task));

            // 2. Tap anywhere else on the row -> Open Edit Dialog
            taskHolder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
        }
    }

    /**
     * Helper method to update the visual appearance of a task row when completed vs pending.
     */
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
        return itemList.size();
    }

    /**
     * ViewHolder class for Date Header rows.
     */
    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView textDateHeader;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            textDateHeader = itemView.findViewById(R.id.textDateHeader);
        }
    }

    /**
     * ViewHolder class for Task item rows.
     */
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
