package com.safewomen.app.data.repository;

import android.content.Context;

import com.safewomen.app.api.ApiClient;
import com.safewomen.app.api.ApiResponse;
import com.safewomen.app.data.database.SafeWomenDatabase;
import com.safewomen.app.data.database.dao.UserDao;
import com.safewomen.app.data.database.entity.User;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {
    private final UserDao userDao;
    private final SafeWomenDatabase database;

    public UserRepository(Context context) {
        database = SafeWomenDatabase.getInstance(context);
        userDao = database.userDao();
    }

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public void login(String email, String password, AuthCallback callback) {
        Map<String, String> loginData = new HashMap<>();
        loginData.put("email", email);
        loginData.put("password", password);

        ApiClient.getClient().login(loginData).enqueue(new Callback<ApiResponse<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, Object>>> call, Response<ApiResponse<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Map<String, Object> data = response.body().getData();
                    User user = new User();
                    // Map user data from response
                    Map<String, Object> userData = (Map<String, Object>) data.get("user");
                    user.setId(((Double) userData.get("id")).intValue());
                    user.setEmail((String) userData.get("email"));
                    user.setFullName((String) userData.get("full_name"));
                    user.setPhoneNumber((String) userData.get("phone_number"));
                    user.setAddress((String) userData.get("address"));
                    user.setAuthToken((String) data.get("token"));

                    // Save to local database
                    new Thread(() -> {
                        userDao.insert(user);
                        ApiClient.setAuthToken(user.getAuthToken());
                        callback.onSuccess(user);
                    }).start();
                } else {
                    callback.onError("Login failed");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, Object>>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void register(User user, AuthCallback callback) {
        Map<String, String> userData = new HashMap<>();
        userData.put("full_name", user.getFullName());
        userData.put("email", user.getEmail());
        userData.put("password", user.getPassword());
        userData.put("phone_number", user.getPhoneNumber());
        userData.put("address", user.getAddress());

        ApiClient.getClient().register(userData).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User registeredUser = response.body().getData();
                    new Thread(() -> {
                        userDao.insert(registeredUser);
                        callback.onSuccess(registeredUser);
                    }).start();
                } else {
                    callback.onError("Registration failed");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void logout() {
        new Thread(() -> {
            User user = userDao.getLoggedInUser();
            if (user != null) {
                userDao.clearAuthToken(user.getId());
                ApiClient.clearAuthToken();
            }
        }).start();
    }

    public User getLoggedInUser() {
        return userDao.getLoggedInUser();
    }

    public void updateProfile(User user, AuthCallback callback) {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("id", user.getId());
        updateData.put("full_name", user.getFullName());
        updateData.put("phone_number", user.getPhoneNumber());
        updateData.put("address", user.getAddress());

        ApiClient.getClient().updateUserProfile(updateData).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User updatedUser = response.body().getData();
                    new Thread(() -> {
                        userDao.update(updatedUser);
                        callback.onSuccess(updatedUser);
                    }).start();
                } else {
                    callback.onError("Profile update failed");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
} 