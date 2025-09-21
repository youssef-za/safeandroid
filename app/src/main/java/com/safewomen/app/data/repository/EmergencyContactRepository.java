package com.safewomen.app.data.repository;

import android.content.Context;

import com.safewomen.app.api.ApiClient;
import com.safewomen.app.api.ApiResponse;
import com.safewomen.app.data.database.SafeWomenDatabase;
import com.safewomen.app.data.database.dao.EmergencyContactDao;
import com.safewomen.app.data.database.entity.EmergencyContact;
import com.safewomen.app.data.database.entity.UserEmergencyContact;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmergencyContactRepository {
    private final EmergencyContactDao contactDao;
    private final SafeWomenDatabase database;
    EmergencyContact ApiEmergencyContact= new EmergencyContact();

    public EmergencyContactRepository(Context context) {
        database = SafeWomenDatabase.getInstance(context);
        contactDao = database.emergencyContactDao();
    }

    public interface ContactCallback {
        void onSuccess(List<EmergencyContact> contacts);
        void onError(String message);
    }

    public interface ContactOperationCallback {
        void onSuccess();
        void onError(String message);
    }

    public void getContactsForUser(int userId, ContactCallback callback) {
        new Thread(() -> {
            List<EmergencyContact> localContacts = contactDao.getAllForUser(userId);
            if (!localContacts.isEmpty()) {
                callback.onSuccess(localContacts);
            }

            ApiClient.getClient().getEmergencyContacts(userId).enqueue(new Callback<ApiResponse<List<ApiEmergencyContact>>>() {
                @Override
                public void onResponse(Call<ApiResponse<List<ApiEmergencyContact>>> call, Response<ApiResponse<List<ApiEmergencyContact>>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        List<ApiEmergencyContact> apiContacts = response.body().getData();
                        new Thread(() -> {
                            for (ApiEmergencyContact apiContact : apiContacts) {
                                EmergencyContact localContact = new EmergencyContact(
                                        apiContact.getId(),
                                        apiContact.getName(),
                                        apiContact.getPhoneNumber(),
                                        apiContact.getRelationship(),
                                        apiContact.isActive(),
                                        apiContact.getCreatedAt()
                                );
                                contactDao.insert(localContact);
                                contactDao.insertUserContact(new UserEmergencyContact(userId, localContact.getId()));
                            }
                            callback.onSuccess(contactDao.getAllForUser(userId));
                        }).start();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<List<ApiEmergencyContact>>> call, Throwable t) {
                    if (localContacts.isEmpty()) {
                        callback.onError(t.getMessage());
                    }
                }
            });
        }).start();
    }

    public void addContact(int userId, EmergencyContact contact, ContactOperationCallback callback) {
        Map<String, Object> contactData = new HashMap<>();
        contactData.put("name", contact.getName());
        contactData.put("phone_number", contact.getPhoneNumber());
        contactData.put("relationship", contact.getRelationship());

        ApiClient.getClient().addEmergencyContact(contactData).enqueue(new Callback<ApiResponse<ApiEmergencyContact>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiEmergencyContact>> call, Response<ApiResponse<ApiEmergencyContact>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ApiEmergencyContact apiContact = response.body().getData();
                    new Thread(() -> {
                        EmergencyContact localContact = new EmergencyContact(
                                apiContact.getId(),
                                apiContact.getName(),
                                apiContact.getPhoneNumber(),
                                apiContact.getRelationship(),
                                apiContact.isActive(),
                                apiContact.getCreatedAt()
                        );
                        contactDao.insert(localContact);
                        contactDao.insertUserContact(new UserEmergencyContact(userId, localContact.getId()));
                        callback.onSuccess();
                    }).start();
                } else {
                    callback.onError("Failed to add contact");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiEmergencyContact>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void removeContact(int userId, int contactId, ContactOperationCallback callback) {
        ApiClient.getClient().deleteEmergencyContact(contactId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    new Thread(() -> {
                        contactDao.removeUserContact(userId, contactId);
                        contactDao.deactivateContact(contactId);
                        callback.onSuccess();
                    }).start();
                } else {
                    callback.onError("Failed to remove contact");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public int getContactCount(int userId) {
        return contactDao.getUserContactCount(userId);
    }
}
