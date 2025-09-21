package com.safewomen.app.data.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.safewomen.app.data.database.entity.SOSAlert;

import java.util.List;

@Dao
public interface SOSAlertDao {
    @Query("SELECT * FROM sos_alerts WHERE user_id = :userId ORDER BY created_at DESC")
    List<SOSAlert> getAllForUser(int userId);

    @Query("SELECT * FROM sos_alerts WHERE id = :id")
    SOSAlert getById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SOSAlert alert);

    @Update
    void update(SOSAlert alert);

    @Delete
    void delete(SOSAlert alert);

    @Query("SELECT * FROM sos_alerts WHERE user_id = :userId AND status = 'ACTIVE' ORDER BY created_at DESC")
    List<SOSAlert> getActiveAlerts(int userId);

    @Query("UPDATE sos_alerts SET status = :status, updated_at = datetime('now') WHERE id = :alertId")
    void updateAlertStatus(int alertId, String status);

    @Query("SELECT * FROM sos_alerts WHERE user_id = :userId AND created_at BETWEEN :startDate AND :endDate ORDER BY created_at DESC")
    List<SOSAlert> getAlertsByDateRange(int userId, String startDate, String endDate);

    @Query("SELECT * FROM sos_alerts WHERE user_id = :userId AND date(created_at) = date(:date) ORDER BY created_at DESC")
    List<SOSAlert> getAlertsByDate(int userId, String date);

    @Query("SELECT COUNT(*) FROM sos_alerts WHERE user_id = :userId")
    int getAlertCount(int userId);

    @Query("SELECT COUNT(*) FROM sos_alerts WHERE user_id = :userId AND status = 'ACTIVE'")
    int getActiveAlertCount(int userId);
} 