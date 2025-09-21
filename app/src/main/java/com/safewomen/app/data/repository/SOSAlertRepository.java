package com.safewomen.app.data.repository;

import android.content.Context;

import com.safewomen.app.api.ApiClient;
import com.safewomen.app.api.ApiResponse;
import com.safewomen.app.data.database.SafeWomenDatabase;
import com.safewomen.app.data.database.dao.SOSAlertDao;
import com.safewomen.app.data.database.entity.SOSAlert;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SOSAlertRepository {
    private final SOSAlertDao alertDao;
    private final SafeWomenDatabase database;

    public SOSAlertRepository(Context context) {
        database = SafeWomenDatabase.getInstance(context);
        alertDao = database.sosAlertDao();
    }

    public interface AlertCallback {
        void onSuccess(SOSAlert alert);
        void onError(String message);
    }

    public interface AlertListCallback {
        void onSuccess(List<SOSAlert> alerts);
        void onError(String message);
    }

    public void createAlert(int userId, double latitude, double longitude, String audioPath, AlertCallback callback) {
        // First create local alert
        SOSAlert alert = new SOSAlert();
        alert.setUserId(userId);
        alert.setLatitude(latitude);
        alert.setLongitude(longitude);
        alert.setStatus("ACTIVE");

        new Thread(() -> {
            long localId = alertDao.insert(alert);
            
            // If there's an audio recording
            if (audioPath != null && !audioPath.isEmpty()) {
                File audioFile = new File(audioPath);
                RequestBody audioRequestBody = RequestBody.create(MediaType.parse("audio/*"), audioFile);
                MultipartBody.Part audioPart = MultipartBody.Part.createFormData("audio", audioFile.getName(), audioRequestBody);

                RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
                RequestBody latBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(latitude));
                RequestBody lonBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(longitude));

                ApiClient.getClient().createSOSAlertWithAudio(userIdBody, latBody, lonBody, audioPart)
                    .enqueue(new Callback<ApiResponse<SOSAlert>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<SOSAlert>> call, Response<ApiResponse<SOSAlert>> response) {
                            handleAlertResponse(response, callback);
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<SOSAlert>> call, Throwable t) {
                            callback.onError(t.getMessage());
                        }
                    });
            } else {
                // Create alert without audio
                Map<String, Object> alertData = new HashMap<>();
                alertData.put("user_id", userId);
                alertData.put("latitude", latitude);
                alertData.put("longitude", longitude);

                ApiClient.getClient().createSOSAlert(alertData).enqueue(new Callback<ApiResponse<SOSAlert>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<SOSAlert>> call, Response<ApiResponse<SOSAlert>> response) {
                        handleAlertResponse(response, callback);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<SOSAlert>> call, Throwable t) {
                        callback.onError(t.getMessage());
                    }
                });
            }
        }).start();
    }

    private void handleAlertResponse(Response<ApiResponse<SOSAlert>> response, AlertCallback callback) {
        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
            SOSAlert serverAlert = response.body().getData();
            new Thread(() -> {
                alertDao.insert(serverAlert);
                callback.onSuccess(serverAlert);
            }).start();
        } else {
            callback.onError("Failed to create alert on server");
        }
    }

    public void updateAlertStatus(int alertId, String status, AlertCallback callback) {
        Map<String, Object> statusData = new HashMap<>();
        statusData.put("status", status);

        ApiClient.getClient().updateAlertStatus(alertId, statusData).enqueue(new Callback<ApiResponse<SOSAlert>>() {
            @Override
            public void onResponse(Call<ApiResponse<SOSAlert>> call, Response<ApiResponse<SOSAlert>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    SOSAlert updatedAlert = response.body().getData();
                    new Thread(() -> {
                        alertDao.update(updatedAlert);
                        callback.onSuccess(updatedAlert);
                    }).start();
                } else {
                    callback.onError("Failed to update alert status");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<SOSAlert>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getActiveAlerts(int userId, AlertListCallback callback) {
        new Thread(() -> {
            List<SOSAlert> localAlerts = alertDao.getActiveAlerts(userId);
            if (!localAlerts.isEmpty()) {
                callback.onSuccess(localAlerts);
            }

            // Fetch from server
            ApiClient.getClient().getAlerts(userId, "active").enqueue(new Callback<ApiResponse<List<SOSAlert>>>() {
                @Override
                public void onResponse(Call<ApiResponse<List<SOSAlert>>> call, Response<ApiResponse<List<SOSAlert>>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        List<SOSAlert> alerts = response.body().getData();
                        new Thread(() -> {
                            for (SOSAlert alert : alerts) {
                                alertDao.insert(alert);
                            }
                            callback.onSuccess(alerts);
                        }).start();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<List<SOSAlert>>> call, Throwable t) {
                    if (localAlerts.isEmpty()) {
                        callback.onError(t.getMessage());
                    }
                }
            });
        }).start();
    }

    public void getAlertsByDateRange(int userId, String startDate, String endDate, AlertListCallback callback) {
        ApiClient.getClient().getAlertsByDateRange(userId, startDate, endDate)
            .enqueue(new Callback<ApiResponse<List<SOSAlert>>>() {
                @Override
                public void onResponse(Call<ApiResponse<List<SOSAlert>>> call, Response<ApiResponse<List<SOSAlert>>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        List<SOSAlert> alerts = response.body().getData();
                        new Thread(() -> {
                            for (SOSAlert alert : alerts) {
                                alertDao.insert(alert);
                            }
                            callback.onSuccess(alerts);
                        }).start();
                    } else {
                        callback.onError("Failed to fetch alerts");
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<List<SOSAlert>>> call, Throwable t) {
                    callback.onError(t.getMessage());
                }
            });
    }
} 