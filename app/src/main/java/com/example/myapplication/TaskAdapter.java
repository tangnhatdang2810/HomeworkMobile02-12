package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class TaskAdapter extends ArrayAdapter<Task> {
    private Context context;
    private List<Task> tasks;
    private DatabaseHelper databaseHelper;

    public TaskAdapter(@NonNull Context context, @NonNull List<Task> tasks, DatabaseHelper databaseHelper) {
        super(context, 0, tasks);
        this.context = context;
        this.tasks = tasks;
        this.databaseHelper = databaseHelper;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.task_item, parent, false);
        }

        Task task = tasks.get(position);

        CheckBox checkboxSelectItem = convertView.findViewById(R.id.checkboxSelectItem);
        TextView numberTextView = convertView.findViewById(R.id.taskNumber);
        TextView titleTextView = convertView.findViewById(R.id.taskTitle);
        TextView deadlineTextView = convertView.findViewById(R.id.taskDeadline);
        RadioButton radioStatus = convertView.findViewById(R.id.radioStatus);

        numberTextView.setText((position + 1) + ".");
        titleTextView.setText(task.getTitle());
        deadlineTextView.setText(task.getDeadline());
        radioStatus.setChecked(task.isCompleted());
        checkboxSelectItem.setChecked(task.isSelected());

        // Prevent radio button clicks from triggering item click
        // Allow toggling radio buttons (can uncheck)
        radioStatus.setOnClickListener(v -> {
            if (task.isCompleted()) {
                radioStatus.setChecked(false);
                task.setCompleted(false);
            } else {
                radioStatus.setChecked(true);
                task.setCompleted(true);
            }
            // Save status to database
            if (databaseHelper != null && task.getId() > 0) {
                databaseHelper.updateTaskStatus(task.getId(), task.isCompleted());
            }
        });

        checkboxSelectItem.setOnClickListener(v -> {
            task.setSelected(checkboxSelectItem.isChecked());
        });

        return convertView;
    }
}
