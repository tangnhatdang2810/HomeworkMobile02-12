package com.example.myapplication;

import java.io.Serializable;

public class ContactInfo implements Serializable {
    private long id;
    private String name;
    private String phoneNumber;

    public ContactInfo(String name, String phoneNumber) {
        this.id = -1; // Will be set when saved to database
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return name + " - " + phoneNumber;
    }
}
