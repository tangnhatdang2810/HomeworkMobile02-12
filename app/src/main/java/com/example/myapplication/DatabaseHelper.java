package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "TodoApp.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_TASKS = "tasks";
    private static final String TABLE_CONTACTS = "contacts";

    // Tasks table columns
    private static final String TASK_ID = "id";
    private static final String TASK_TITLE = "title";
    private static final String TASK_DESCRIPTION = "description";
    private static final String TASK_DEADLINE = "deadline";
    private static final String TASK_COMPLETED = "completed";

    // Contacts table columns
    private static final String CONTACT_ID = "id";
    private static final String CONTACT_TASK_ID = "task_id";
    private static final String CONTACT_NAME = "name";
    private static final String CONTACT_PHONE = "phone";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tasks table
        String CREATE_TASKS_TABLE = "CREATE TABLE " + TABLE_TASKS + "("
                + TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + TASK_TITLE + " TEXT NOT NULL,"
                + TASK_DESCRIPTION + " TEXT,"
                + TASK_DEADLINE + " TEXT NOT NULL,"
                + TASK_COMPLETED + " INTEGER DEFAULT 0"
                + ")";
        db.execSQL(CREATE_TASKS_TABLE);

        // Create contacts table
        String CREATE_CONTACTS_TABLE = "CREATE TABLE " + TABLE_CONTACTS + "("
                + CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + CONTACT_TASK_ID + " INTEGER NOT NULL,"
                + CONTACT_NAME + " TEXT NOT NULL,"
                + CONTACT_PHONE + " TEXT NOT NULL,"
                + "FOREIGN KEY(" + CONTACT_TASK_ID + ") REFERENCES " + TABLE_TASKS + "(" + TASK_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_CONTACTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Add a new task
    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TASK_TITLE, task.getTitle());
        values.put(TASK_DESCRIPTION, task.getDescription());
        values.put(TASK_DEADLINE, task.getDeadline());
        values.put(TASK_COMPLETED, task.isCompleted() ? 1 : 0);

        long taskId = db.insert(TABLE_TASKS, null, values);
        
        // Add contacts for this task
        if (task.getContacts() != null && !task.getContacts().isEmpty()) {
            for (ContactInfo contact : task.getContacts()) {
                addContact(taskId, contact);
            }
        }
        
        db.close();
        return taskId;
    }

    // Add a contact for a task
    private long addContact(long taskId, ContactInfo contact) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(CONTACT_TASK_ID, taskId);
        values.put(CONTACT_NAME, contact.getName());
        values.put(CONTACT_PHONE, contact.getPhoneNumber());

        long id = db.insert(TABLE_CONTACTS, null, values);
        db.close();
        return id;
    }

    // Get all tasks
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> taskList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_TASKS + " ORDER BY " + TASK_DEADLINE;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(TASK_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(TASK_TITLE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(TASK_DESCRIPTION));
                String deadline = cursor.getString(cursor.getColumnIndexOrThrow(TASK_DEADLINE));
                boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(TASK_COMPLETED)) == 1;

                Task task = new Task(title, description, deadline, completed);
                task.setId(id);
                
                // Load contacts for this task
                task.setContacts(getContactsForTask(id));
                
                taskList.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return taskList;
    }

    // Get contacts for a specific task
    private ArrayList<ContactInfo> getContactsForTask(long taskId) {
        ArrayList<ContactInfo> contacts = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_CONTACTS + " WHERE " + CONTACT_TASK_ID + " = ?";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(taskId)});

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(CONTACT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(CONTACT_NAME));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(CONTACT_PHONE));

                ContactInfo contact = new ContactInfo(name, phone);
                contact.setId(id);
                contacts.add(contact);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return contacts;
    }

    // Update a task
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TASK_TITLE, task.getTitle());
        values.put(TASK_DESCRIPTION, task.getDescription());
        values.put(TASK_DEADLINE, task.getDeadline());
        values.put(TASK_COMPLETED, task.isCompleted() ? 1 : 0);

        int rowsAffected = db.update(TABLE_TASKS, values, TASK_ID + " = ?",
                new String[]{String.valueOf(task.getId())});

        // Delete old contacts
        db.delete(TABLE_CONTACTS, CONTACT_TASK_ID + " = ?",
                new String[]{String.valueOf(task.getId())});

        // Add new contacts
        if (task.getContacts() != null && !task.getContacts().isEmpty()) {
            for (ContactInfo contact : task.getContacts()) {
                addContact(task.getId(), contact);
            }
        }

        db.close();
        return rowsAffected;
    }

    // Update task completed status
    public int updateTaskStatus(long taskId, boolean completed) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(TASK_COMPLETED, completed ? 1 : 0);

        int rowsAffected = db.update(TABLE_TASKS, values, TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)});

        db.close();
        return rowsAffected;
    }

    // Delete a task
    public void deleteTask(long taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Contacts will be deleted automatically due to CASCADE
        db.delete(TABLE_TASKS, TASK_ID + " = ?", new String[]{String.valueOf(taskId)});
        db.close();
    }

    // Delete multiple tasks
    public void deleteTasks(ArrayList<Long> taskIds) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Long id : taskIds) {
                db.delete(TABLE_TASKS, TASK_ID + " = ?", new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Get task count
    public int getTaskCount() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_TASKS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        
        cursor.close();
        db.close();
        return count;
    }
}
