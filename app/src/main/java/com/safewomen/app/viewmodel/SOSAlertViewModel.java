package com.safewomen.app.viewmodel;

import android.app.Application;
import android.location.Location;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.safewomen.app.data.database.entity.SOSAlert;
import com.safewomen.app.data.repository.SOSAlertRepository;

import java.util.ArrayList;
import java.util.List;

public class SOSAlertViewModel extends AndroidViewModel {
    private final SOSAlertRepository repository;
    private final MutableLiveData<List<SOSAlert>> alerts = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<SOSAlert> currentAlert = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public SOSAlertViewModel(Application application) {
        super(application);
        repository = new SOSAlertRepository(application);
    }

    public LiveData<List<SOSAlert>> getAlerts() {
        return alerts;
    }

    public LiveData<SOSAlert> getCurrentAlert() {
        return currentAlert;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void createAlert(int userId, Location location, String audioPath) {
        isLoading.setValue(true);
        repository.createAlert(
            userId,
            location.getLatitude(),
            location.getLongitude(),
            audioPath,
            new SOSAlertRepository.AlertCallback() {
                @Override
                public void onSuccess(SOSAlert alert) {
                    currentAlert.postValue(alert);
                    isLoading.postValue(false);
                }

                @Override
                public void onError(String message) {
                    error.postValue(message);
                    isLoading.postValue(false);
                }
            }
        );
    }

    public void updateAlertStatus(int alertId, String status) {
        isLoading.setValue(true);
        repository.updateAlertStatus(alertId, status, new SOSAlertRepository.AlertCallback() {
            @Override
            public void onSuccess(SOSAlert alert) {
                SOSAlert current = currentAlert.getValue();
                if (current != null && current.getId() == alertId) {
                    currentAlert.postValue(alert);
                }
                loadActiveAlerts(alert.getUserId());
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void loadActiveAlerts(int userId) {
        isLoading.setValue(true);
        repository.getActiveAlerts(userId, new SOSAlertRepository.AlertListCallback() {
            @Override
            public void onSuccess(List<SOSAlert> alertList) {
                alerts.postValue(alertList);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void loadAlertHistory(int userId, String startDate, String endDate) {
        isLoading.setValue(true);
        repository.getAlertsByDateRange(userId, startDate, endDate, new SOSAlertRepository.AlertListCallback() {
            @Override
            public void onSuccess(List<SOSAlert> alertList) {
                alerts.postValue(alertList);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
} 