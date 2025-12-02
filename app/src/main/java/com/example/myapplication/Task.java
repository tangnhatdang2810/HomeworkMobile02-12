package com.example.myapplication;

import java.io.Serializable;
import java.util.ArrayList;

public class Task implements Serializable {
    private long id;
    private String title;
    private String description;
    private String deadline;
    private boolean isCompleted;
    private boolean isSelected;
    private ArrayList<ContactInfo> contacts;

    public Task(String title, String description, String deadline, boolean isCompleted) {
        this.id = -1; // Will be set when saved to database
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.isCompleted = isCompleted;
        this.isSelected = false;
        this.contacts = new ArrayList<>();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public ArrayList<ContactInfo> getContacts() {
        return contacts;
    }

    public void setContacts(ArrayList<ContactInfo> contacts) {
        this.contacts = contacts;
    }

    public void addContact(ContactInfo contact) {
        if (this.contacts == null) {
            this.contacts = new ArrayList<>();
        }
        this.contacts.add(contact);
    }

    public void removeContact(int position) {
        if (this.contacts != null && position >= 0 && position < this.contacts.size()) {
            this.contacts.remove(position);
        }
    }
}
