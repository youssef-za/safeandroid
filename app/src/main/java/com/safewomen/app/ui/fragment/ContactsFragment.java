package com.safewomen.app.ui.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.safewomen.app.R;
import com.safewomen.app.data.database.entity.EmergencyContact;
import com.safewomen.app.ui.adapter.EmergencyContactAdapter;
import com.safewomen.app.viewmodel.EmergencyContactViewModel;
import com.safewomen.app.viewmodel.UserViewModel;

import java.util.ArrayList;
import java.util.List;

public class ContactsFragment extends Fragment implements EmergencyContactAdapter.ContactItemListener {
    private static final int CONTACTS_PERMISSION_REQUEST = 1002;

    private EmergencyContactViewModel contactViewModel;
    private UserViewModel userViewModel;
    private EmergencyContactAdapter adapter;
    private View loadingView;
    private View emptyView;
    private RecyclerView recyclerView;
    private FloatingActionButton addContactButton;
    private FloatingActionButton importContactsButton;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        contactViewModel = new ViewModelProvider(requireActivity()).get(EmergencyContactViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_contacts, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        recyclerView = view.findViewById(R.id.contactsRecyclerView);
        loadingView = view.findViewById(R.id.loadingView);
        emptyView = view.findViewById(R.id.emptyView);
        addContactButton = view.findViewById(R.id.addContactButton);
        importContactsButton = view.findViewById(R.id.importContactsButton);

        // Setup RecyclerView
        adapter = new EmergencyContactAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Set up observers
        contactViewModel.getContacts().observe(getViewLifecycleOwner(), contacts -> {
            adapter.updateContacts(contacts);
            updateEmptyState(contacts);
        });

        contactViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading ->
            loadingView.setVisibility(isLoading ? View.VISIBLE : View.GONE)
        );

        contactViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        // Load contacts for current user
        Integer userId = userViewModel.getCurrentUser().getValue() != null ?
            userViewModel.getCurrentUser().getValue().getId() : null;
        if (userId != null) {
            contactViewModel.loadContacts(userId);
        }

        // Set up click listeners
        addContactButton.setOnClickListener(v -> showAddContactDialog());
        importContactsButton.setOnClickListener(v -> checkContactsPermission());
    }

    private void updateEmptyState(List<EmergencyContact> contacts) {
        if (contacts.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showAddContactDialog() {
        // Inflate custom dialog layout
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_contact, null);
        
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_contact)
            .setView(dialogView)
            .setPositiveButton(R.string.add, (dialog, which) -> {
                // Get values from dialog views
                String name = dialogView.findViewById(R.id.nameInput).toString().trim();
                String phone = dialogView.findViewById(R.id.phoneInput).toString().trim();
                String relationship = dialogView.findViewById(R.id.relationshipInput).toString().trim();

                if (name.isEmpty() || phone.isEmpty() || relationship.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.all_fields_required, Toast.LENGTH_SHORT).show();
                    return;
                }

                Integer userId = userViewModel.getCurrentUser().getValue() != null ?
                    userViewModel.getCurrentUser().getValue().getId() : null;
                if (userId != null) {
                    contactViewModel.addContact(userId, name, phone, relationship);
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void checkContactsPermission() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, CONTACTS_PERMISSION_REQUEST);
        } else {
            showImportContactsDialog();
        }
    }

    private void showImportContactsDialog() {
        List<EmergencyContact> phoneContacts = contactViewModel.getPhoneContacts();
        String[] contactNames = phoneContacts.stream()
            .map(EmergencyContact::getName)
            .toArray(String[]::new);

        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.import_contacts)
            .setItems(contactNames, (dialog, which) -> {
                EmergencyContact selectedContact = phoneContacts.get(which);
                // Show dialog to add relationship
                showAddRelationshipDialog(selectedContact);
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void showAddRelationshipDialog(EmergencyContact contact) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_relationship, null);
        
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_relationship)
            .setView(dialogView)
            .setPositiveButton(R.string.add, (dialog, which) -> {
                String relationship = dialogView.findViewById(R.id.relationshipInput).toString().trim();
                if (relationship.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.relationship_required, Toast.LENGTH_SHORT).show();
                    return;
                }

                Integer userId = userViewModel.getCurrentUser().getValue() != null ?
                    userViewModel.getCurrentUser().getValue().getId() : null;
                if (userId != null) {
                    contactViewModel.addContact(userId, contact.getName(), contact.getPhoneNumber(), relationship);
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == CONTACTS_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImportContactsDialog();
            } else {
                Toast.makeText(requireContext(), R.string.contacts_permission_required, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onContactClick(EmergencyContact contact) {
        // Show contact details or edit dialog
    }

    @Override
    public void onDeleteClick(EmergencyContact contact) {
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_contact)
            .setMessage(getString(R.string.delete_contact_confirmation, contact.getName()))
            .setPositiveButton(R.string.delete, (dialog, which) -> {
                Integer userId = userViewModel.getCurrentUser().getValue() != null ?
                    userViewModel.getCurrentUser().getValue().getId() : null;
                if (userId != null) {
                    contactViewModel.removeContact(userId, contact.getId());
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }
} 