package com.safewomen.app.api;

import com.safewomen.app.models.EmergencyContact;
import com.safewomen.app.models.SOSAlert;
import com.safewomen.app.models.User;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {
    // Base URL
    String BASE_URL = " http://localhost/safebackend/api/";

    // Auth Endpoints
    @POST("auth.php?action=register")
    Call<ApiResponse<User>> register(@Body Map<String, String> userData);

    @POST("auth.php?action=login")
    Call<ApiResponse<Map<String, Object>>> login(@Body Map<String, String> loginData);

    // User Endpoints
    @GET("users.php")
    Call<ApiResponse<User>> getUserProfile(@Query("id") int userId, @Query("action") String action);

    @PUT("users.php")
    Call<ApiResponse<User>> updateUserProfile(
        @Body Map<String, Object> updateData
    );

    @PUT("users.php")
    Call<ApiResponse<Void>> changePassword(
        @Body Map<String, String> passwordData
    );

    // Emergency Contacts Endpoints
    @GET("contacts.php")
    Call<ApiResponse<List<EmergencyContact>>> getEmergencyContacts(@Query("user_id") int userId);

    @POST("contacts.php")
    Call<ApiResponse<EmergencyContact>> addEmergencyContact(@Body Map<String, Object> contactData);

    @PUT("contacts.php")
    Call<ApiResponse<EmergencyContact>> updateEmergencyContact(
        @Query("id") int contactId,
        @Body Map<String, Object> contactData
    );

    @DELETE("contacts.php")
    Call<ApiResponse<Void>> deleteEmergencyContact(@Query("id") int contactId);

    // SOS Alert Endpoints
    @POST("sos.php")
    Call<ApiResponse<SOSAlert>> createSOSAlert(@Body Map<String, Object> alertData);

    @Multipart
    @POST("sos.php")
    Call<ApiResponse<SOSAlert>> createSOSAlertWithAudio(
        @Part("user_id") RequestBody userId,
        @Part("latitude") RequestBody latitude,
        @Part("longitude") RequestBody longitude,
        @Part MultipartBody.Part audioFile
    );

    @PUT("sos.php")
    Call<ApiResponse<SOSAlert>> updateAlertStatus(
        @Query("id") int alertId,
        @Body Map<String, Object> statusData
    );

    @GET("sos.php")
    Call<ApiResponse<List<SOSAlert>>> getAlerts(
        @Query("user_id") int userId,
        @Query("action") String action
    );

    @GET("sos.php")
    Call<ApiResponse<List<SOSAlert>>> getAlertsByDateRange(
        @Query("user_id") int userId,
        @Query("start_date") String startDate,
        @Query("end_date") String endDate
    );

    @GET("sos.php")
    Call<ApiResponse<List<SOSAlert>>> getAlertsByDate(
        @Query("user_id") int userId,
        @Query("date") String date
    );
} 