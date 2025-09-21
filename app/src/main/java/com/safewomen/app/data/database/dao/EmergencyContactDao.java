package com.safewomen.app.data.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.safewomen.app.data.database.entity.EmergencyContact;
import com.safewomen.app.data.database.entity.UserEmergencyContact;

import java.util.List;

@Dao
public interface EmergencyContactDao {
    @Query("SELECT ec.* FROM emergency_contacts ec " +
           "INNER JOIN user_emergency_contacts uec ON ec.id = uec.contactId " +
           "WHERE uec.userId = :userId AND ec.is_active = 1")
    List<EmergencyContact> getAllForUser(int userId);

    @Query("SELECT * FROM emergency_contacts WHERE id = :id AND is_active = 1")
    EmergencyContact getById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(EmergencyContact contact);

    @Update
    void update(EmergencyContact contact);

    @Delete
    void delete(EmergencyContact contact);

    @Query("UPDATE emergency_contacts SET is_active = 0 WHERE id = :contactId")
    void deactivateContact(int contactId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserContact(UserEmergencyContact userContact);

    @Query("DELETE FROM user_emergency_contacts WHERE userId = :userId AND contactId = :contactId")
    void removeUserContact(int userId, int contactId);

    @Transaction
    @Query("SELECT COUNT(*) FROM user_emergency_contacts WHERE userId = :userId")
    int getUserContactCount(int userId);

    @Query("SELECT EXISTS(SELECT 1 FROM user_emergency_contacts WHERE userId = :userId AND contactId = :contactId)")
    boolean isContactAssignedToUser(int userId, int contactId);
} 