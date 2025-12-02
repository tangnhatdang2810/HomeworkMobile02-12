package com.example.myapplication;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Calendar;

public class AddEditTaskActivity extends AppCompatActivity {

    private static final int REQUEST_READ_CONTACTS = 100;
    
    private EditText editTitle, editDescription, editDeadline;
    private Spinner spinnerStatus;
    private Button btnDone;
    private ImageButton btnAddContact;
    private ListView contactListView;
    private Task existingTask;
    private DatabaseHelper databaseHelper;
    
    private ArrayList<ContactInfo> contactList;
    private ContactAdapter contactAdapter;
    private ActivityResultLauncher<Intent> pickContactLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        // Disable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Initialize views
        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        editDeadline = findViewById(R.id.editDeadline);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnDone = findViewById(R.id.btnDone);
        btnAddContact = findViewById(R.id.btnAddContact);
        contactListView = findViewById(R.id.contactListView);

        // Initialize contact list
        contactList = new ArrayList<>();
        contactAdapter = new ContactAdapter(this, contactList, position -> {
            // Remove contact from list
            contactList.remove(position);
            contactAdapter.notifyDataSetChanged();
            Toast.makeText(this, "Contact removed", Toast.LENGTH_SHORT).show();
        });
        contactListView.setAdapter(contactAdapter);

        // Setup contact picker launcher
        pickContactLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri contactUri = result.getData().getData();
                        loadContactInfo(contactUri);
                    }
                }
        );

        // Setup status spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Setup date picker for deadline
        editDeadline.setOnClickListener(v -> showDatePicker());

        // Setup add contact button
        btnAddContact.setOnClickListener(v -> {
            if (checkContactPermission()) {
                openContactPicker();
            }
        });

        // Check if editing existing task
        Intent intent = getIntent();
        if (intent.hasExtra("task")) {
            existingTask = (Task) intent.getSerializableExtra("task");
            populateFields();
            setTitle("Edit Task");
        } else {
            setTitle("Add New Task");
        }

        // Done button click listener
        btnDone.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                    editDeadline.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void populateFields() {
        if (existingTask != null) {
            editTitle.setText(existingTask.getTitle());
            editDescription.setText(existingTask.getDescription());
            editDeadline.setText(existingTask.getDeadline());
            spinnerStatus.setSelection(existingTask.isCompleted() ? 1 : 0);
            
            // Load existing contacts
            if (existingTask.getContacts() != null) {
                contactList.clear();
                contactList.addAll(existingTask.getContacts());
                contactAdapter.notifyDataSetChanged();
            }
        }
    }

    private boolean checkContactPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_READ_CONTACTS);
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_READ_CONTACTS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openContactPicker();
            } else {
                Toast.makeText(this, "Permission denied to read contacts", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openContactPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
        pickContactLauncher.launch(intent);
    }

    private void loadContactInfo(Uri contactUri) {
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(contactUri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                
                if (nameIndex >= 0 && phoneIndex >= 0) {
                    String name = cursor.getString(nameIndex);
                    String phone = cursor.getString(phoneIndex);
                    
                    // Check if contact already exists
                    for (ContactInfo existingContact : contactList) {
                        if (existingContact.getPhoneNumber().equals(phone)) {
                            Toast.makeText(this, "Contact already added", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    
                    ContactInfo contact = new ContactInfo(name, phone);
                    contactList.add(contact);
                    contactAdapter.notifyDataSetChanged();
                    Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading contact", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private void saveTask() {
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String deadline = editDeadline.getText().toString().trim();
        boolean isCompleted = spinnerStatus.getSelectedItemPosition() == 1;

        // Validation
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (deadline.isEmpty()) {
            Toast.makeText(this, "Please select a deadline", Toast.LENGTH_SHORT).show();
            return;
        }

        if (existingTask != null) {
            // Update existing task
            existingTask.setTitle(title);
            existingTask.setDescription(description);
            existingTask.setDeadline(deadline);
            existingTask.setCompleted(isCompleted);
            existingTask.setContacts(new ArrayList<>(contactList));
            
            databaseHelper.updateTask(existingTask);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        } else {
            // Add new task
            Task task = new Task(title, description, deadline, isCompleted);
            task.setContacts(new ArrayList<>(contactList));
            
            databaseHelper.addTask(task);
            Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
