package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class ContactAdapter extends ArrayAdapter<ContactInfo> {
    private Context context;
    private List<ContactInfo> contacts;
    private OnContactRemoveListener removeListener;

    public interface OnContactRemoveListener {
        void onRemoveContact(int position);
    }

    public ContactAdapter(@NonNull Context context, @NonNull List<ContactInfo> contacts, OnContactRemoveListener listener) {
        super(context, 0, contacts);
        this.context = context;
        this.contacts = contacts;
        this.removeListener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.contact_item, parent, false);
        }

        ContactInfo contact = contacts.get(position);

        TextView tvName = convertView.findViewById(R.id.tvContactName);
        TextView tvPhone = convertView.findViewById(R.id.tvContactPhone);
        ImageButton btnRemove = convertView.findViewById(R.id.btnRemoveContact);

        tvName.setText(contact.getName());
        tvPhone.setText(contact.getPhoneNumber());

        btnRemove.setOnClickListener(v -> {
            if (removeListener != null) {
                removeListener.onRemoveContact(position);
            }
        });

        return convertView;
    }
}
