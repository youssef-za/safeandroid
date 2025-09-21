package com.safewomen.app.data.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.safewomen.app.data.database.entity.User;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId AND is_active = 1")
    User getUserById(int userId);

    @Query("SELECT * FROM users WHERE email = :email AND is_active = 1 LIMIT 1")
    User getUserByEmail(String email);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("UPDATE users SET is_active = 0 WHERE id = :userId")
    void deactivateUser(int userId);

    @Query("SELECT * FROM users WHERE auth_token IS NOT NULL AND is_active = 1 LIMIT 1")
    User getLoggedInUser();

    @Query("UPDATE users SET auth_token = :token, updated_at = datetime('now') WHERE id = :userId")
    void updateAuthToken(int userId, String token);

    @Query("UPDATE users SET auth_token = NULL, updated_at = datetime('now') WHERE id = :userId")
    void clearAuthToken(int userId);

    @Query("UPDATE users SET password = :newPassword, updated_at = datetime('now') WHERE id = :userId")
    void updatePassword(int userId, String newPassword);

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email AND is_active = 1)")
    boolean isEmailRegistered(String email);

    @Query("DELETE FROM users")
    void deleteAll();
} 