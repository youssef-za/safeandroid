package com.safewomen.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.safewomen.app.R;
import com.safewomen.app.data.database.entity.EmergencyContact;

import java.util.List;

public class EmergencyContactAdapter extends RecyclerView.Adapter<EmergencyContactAdapter.ContactViewHolder> {
    private List<EmergencyContact> contacts;
    private final ContactItemListener listener;

    public interface ContactItemListener {
        void onContactClick(EmergencyContact contact);
        void onDeleteClick(EmergencyContact contact);
    }

    public EmergencyContactAdapter(List<EmergencyContact> contacts, ContactItemListener listener) {
        this.contacts = contacts;
        this.listener = listener;
    }

    public void updateContacts(List<EmergencyContact> newContacts) {
        this.contacts = newContacts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_emergency_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        EmergencyContact contact = contacts.get(position);
        holder.bind(contact);
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    class ContactViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView phoneText;
        private final TextView relationshipText;
        private final ImageButton deleteButton;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            phoneText = itemView.findViewById(R.id.phoneText);
            relationshipText = itemView.findViewById(R.id.relationshipText);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        void bind(EmergencyContact contact) {
            nameText.setText(contact.getName());
            phoneText.setText(contact.getPhoneNumber());
            relationshipText.setText(contact.getRelationship());

            itemView.setOnClickListener(v -> listener.onContactClick(contact));
            deleteButton.setOnClickListener(v -> listener.onDeleteClick(contact));
        }
    }
} 