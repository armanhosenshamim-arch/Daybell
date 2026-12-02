package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SpecialDayReminder
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialDayReminderDao {
    @Query("SELECT * FROM special_day_reminders ORDER BY daysBefore DESC, hour ASC, minute ASC")
    fun observeAllReminders(): Flow<List<SpecialDayReminder>>

    @Query("SELECT * FROM special_day_reminders WHERE specialDayId = :specialDayId ORDER BY daysBefore DESC, hour ASC, minute ASC")
    fun observeRemindersForEvent(specialDayId: Long): Flow<List<SpecialDayReminder>>

    @Query("SELECT * FROM special_day_reminders WHERE specialDayId = :specialDayId")
    suspend fun getRemindersForEventSync(specialDayId: Long): List<SpecialDayReminder>

    @Query("SELECT * FROM special_day_reminders")
    suspend fun getAllRemindersSync(): List<SpecialDayReminder>

    @Query("SELECT * FROM special_day_reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: Long): SpecialDayReminder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: SpecialDayReminder): Long

    @Update
    suspend fun updateReminder(reminder: SpecialDayReminder)

    @Query("DELETE FROM special_day_reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM special_day_reminders WHERE specialDayId = :specialDayId")
    suspend fun deleteRemindersForEvent(specialDayId: Long)

    @Query("DELETE FROM special_day_reminders")
    suspend fun deleteAllReminders()
}
