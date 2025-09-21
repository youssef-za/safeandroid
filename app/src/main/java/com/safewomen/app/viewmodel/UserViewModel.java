package com.safewomen.app.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.safewomen.app.data.database.entity.User;
import com.safewomen.app.data.repository.UserRepository;

public class UserViewModel extends AndroidViewModel {
    private final UserRepository repository;
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public UserViewModel(Application application) {
        super(application);
        repository = new UserRepository(application);
        
        // Check for logged in user
        User user = repository.getLoggedInUser();
        if (user != null) {
            currentUser.setValue(user);
        }
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void login(String email, String password) {
        isLoading.setValue(true);
        repository.login(email, password, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser.postValue(user);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void register(String fullName, String email, String password, String phoneNumber, String address) {
        isLoading.setValue(true);
        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setPhoneNumber(phoneNumber);
        newUser.setAddress(address);

        repository.register(newUser, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser.postValue(user);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void updateProfile(String fullName, String phoneNumber, String address) {
        isLoading.setValue(true);
        User user = currentUser.getValue();
        if (user != null) {
            user.setFullName(fullName);
            user.setPhoneNumber(phoneNumber);
            user.setAddress(address);

            repository.updateProfile(user, new UserRepository.AuthCallback() {
                @Override
                public void onSuccess(User updatedUser) {
                    currentUser.postValue(updatedUser);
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

    public void logout() {
        repository.logout();
        currentUser.setValue(null);
    }
} 