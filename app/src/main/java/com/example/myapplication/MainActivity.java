package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ListView taskListView;
    private ArrayList<Task> taskList;
    private TaskAdapter taskAdapter;
    private DatabaseHelper databaseHelper;
    
    private ActivityResultLauncher<Intent> addEditTaskLauncher;
    private int longPressPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set title for ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Todo List");
        }

        // Initialize views
        taskListView = findViewById(R.id.taskListView);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);
        
        // Load tasks from database
        taskList = databaseHelper.getAllTasks();
        
        taskAdapter = new TaskAdapter(this, taskList, databaseHelper);
        taskListView.setAdapter(taskAdapter);

        // Register context menu for long press
        registerForContextMenu(taskListView);

        // Setup Activity Result Launcher for navigation with result
        addEditTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // Reload data from database
                    loadTasksFromDatabase();
                }
        );

        // ListView item click listener - Edit existing task
        taskListView.setOnItemClickListener((parent, view, position, id) -> {
            Task selectedTask = taskList.get(position);
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("task", selectedTask);
            addEditTaskLauncher.launch(intent);
        });
    }

    private void loadTasksFromDatabase() {
        taskList.clear();
        taskList.addAll(databaseHelper.getAllTasks());
        taskAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_new) {
            // Open activity to add new task
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            addEditTaskLauncher.launch(intent);
            return true;
        } else if (id == R.id.action_select_all) {
            // Select all items
            for (Task task : taskList) {
                task.setSelected(true);
            }
            taskAdapter.notifyDataSetChanged();
            Toast.makeText(this, "All items selected", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_delete) {
            // Delete selected items
            deleteSelectedItems();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.taskListView) {
            getMenuInflater().inflate(R.menu.menu_context, menu);
            AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
            longPressPosition = info.position;
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.context_edit) {
            // Edit the long-pressed item
            if (longPressPosition >= 0 && longPressPosition < taskList.size()) {
                Task selectedTask = taskList.get(longPressPosition);
                Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                intent.putExtra("task", selectedTask);
                addEditTaskLauncher.launch(intent);
            }
            return true;
        } else if (id == R.id.context_delete) {
            // Delete the long-pressed item from database
            if (longPressPosition >= 0 && longPressPosition < taskList.size()) {
                Task taskToDelete = taskList.get(longPressPosition);
                databaseHelper.deleteTask(taskToDelete.getId());
                loadTasksFromDatabase();
                Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void deleteSelectedItems() {
        ArrayList<Long> idsToDelete = new ArrayList<>();
        for (Task task : taskList) {
            if (task.isSelected()) {
                idsToDelete.add(task.getId());
            }
        }
        
        if (!idsToDelete.isEmpty()) {
            databaseHelper.deleteTasks(idsToDelete);
            loadTasksFromDatabase();
            Toast.makeText(this, idsToDelete.size() + " task(s) deleted", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    private void sortTasksByDeadline() {
        Collections.sort(taskList, new Comparator<Task>() {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            @Override
            public int compare(Task t1, Task t2) {
                try {
                    Date date1 = dateFormat.parse(t1.getDeadline());
                    Date date2 = dateFormat.parse(t2.getDeadline());
                    if (date1 != null && date2 != null) {
                        return date1.compareTo(date2);
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                return 0;
            }
        });
    }
}