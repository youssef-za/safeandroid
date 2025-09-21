package com.safewomen.app.viewmodel;

import android.app.Application;
import android.database.Cursor;
import android.provider.ContactsContract;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.safewomen.app.data.database.entity.EmergencyContact;
import com.safewomen.app.data.repository.EmergencyContactRepository;

import java.util.ArrayList;
import java.util.List;

public class EmergencyContactViewModel extends AndroidViewModel {
    private final EmergencyContactRepository repository;
    private final MutableLiveData<List<EmergencyContact>> contacts = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public EmergencyContactViewModel(Application application) {
        super(application);
        repository = new EmergencyContactRepository(application);
    }

    public LiveData<List<EmergencyContact>> getContacts() {
        return contacts;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loadContacts(int userId) {
        isLoading.setValue(true);
        repository.getContactsForUser(userId, new EmergencyContactRepository.ContactCallback() {
            @Override
            public void onSuccess(List<EmergencyContact> contactList) {
                contacts.postValue(contactList);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void addContact(int userId, String name, String phoneNumber, String relationship) {
        isLoading.setValue(true);
        EmergencyContact contact = new EmergencyContact();
        contact.setName(name);
        contact.setPhoneNumber(phoneNumber);
        contact.setRelationship(relationship);

        repository.addContact(userId, contact, new EmergencyContactRepository.ContactOperationCallback() {
            @Override
            public void onSuccess() {
                loadContacts(userId); // Refresh the contacts list
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void removeContact(int userId, int contactId) {
        isLoading.setValue(true);
        repository.removeContact(userId, contactId, new EmergencyContactRepository.ContactOperationCallback() {
            @Override
            public void onSuccess() {
                loadContacts(userId); // Refresh the contacts list
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public List<EmergencyContact> getPhoneContacts() {
        List<EmergencyContact> phoneContacts = new ArrayList<>();
        Cursor cursor = getApplication().getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                },
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    String name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                    String number = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                    
                    EmergencyContact contact = new EmergencyContact();
                    contact.setName(name);
                    contact.setPhoneNumber(number);
                    phoneContacts.add(contact);
                }
            } finally {
                cursor.close();
            }
        }

        return phoneContacts;
    }

    public int getContactCount(int userId) {
        return repository.getContactCount(userId);
    }
} 