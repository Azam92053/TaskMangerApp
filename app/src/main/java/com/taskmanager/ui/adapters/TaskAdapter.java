package com.taskmanager.ui.adapters;

import android.graphics.Paint;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.model.Task;
import com.taskmanager.util.DateUtils;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
        void onCheckboxClick(Task task, boolean isChecked);
        void onDeleteClick(Task task);
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
                    return a.isCompleted() == b.isCompleted()
                            && a.getTitle().equals(b.getTitle())
                            && a.getPriority() == b.getPriority()
                            && a.getDueDate() == b.getDueDate();
                }
            };

    public TaskAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnTaskClickListener(OnTaskClickListener l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = getItem(position);
        holder.bind(task);
    }

    public Task getTaskAt(int position) {
        return getItem(position);
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    class TaskViewHolder extends RecyclerView.ViewHolder {

        private final CheckBox  cbComplete;
        private final TextView  tvTitle, tvDueDate, tvCategory, tvPriority;
        private final ImageView ivDelete;
        private final View      priorityIndicator;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbComplete        = itemView.findViewById(R.id.cb_complete);
            tvTitle           = itemView.findViewById(R.id.tv_task_title);
            tvDueDate         = itemView.findViewById(R.id.tv_due_date);
            tvCategory        = itemView.findViewById(R.id.tv_category);
            tvPriority        = itemView.findViewById(R.id.tv_priority);
            ivDelete          = itemView.findViewById(R.id.iv_delete);
            priorityIndicator = itemView.findViewById(R.id.view_priority_indicator);
        }

        void bind(Task task) {
            cbComplete.setOnCheckedChangeListener(null);
            cbComplete.setChecked(task.isCompleted());

            tvTitle.setText(task.getTitle());
            tvDueDate.setText(DateUtils.formatDate(task.getDueDate()));
            tvCategory.setText(task.getCategory() != null ? task.getCategory() : "");
            tvPriority.setText(task.getPriorityLabel());

            // Strike-through completed tasks
            if (task.isCompleted()) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setAlpha(0.5f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setAlpha(1f);
            }

            // Priority colour indicator
            int color = switch (task.getPriority()) {
                case 2 -> itemView.getContext().getColor(R.color.priority_high);
                case 1 -> itemView.getContext().getColor(R.color.priority_medium);
                default -> itemView.getContext().getColor(R.color.priority_low);
            };
            priorityIndicator.setBackgroundColor(color);

            // Overdue highlight
            if (DateUtils.isOverdue(task.getDueDate()) && !task.isCompleted()) {
                tvDueDate.setTextColor(itemView.getContext().getColor(R.color.overdue_red));
            } else {
                tvDueDate.setTextColor(itemView.getContext()
                        .getColor(R.color.text_secondary));
            }

            // Listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTaskClick(task);
            });

            cbComplete.setOnCheckedChangeListener((btn, checked) -> {
                if (listener != null) listener.onCheckboxClick(task, checked);
            });

            ivDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(task);
            });
        }
    }
}
