package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CustomAlarm
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomAlarmDao {
    @Query("SELECT * FROM custom_alarms ORDER BY hour ASC, minute ASC, id ASC")
    fun observeAllAlarms(): Flow<List<CustomAlarm>>

    @Query("SELECT * FROM custom_alarms")
    suspend fun getAllAlarmsSync(): List<CustomAlarm>

    @Query("SELECT * FROM custom_alarms WHERE id = :id LIMIT 1")
    suspend fun getAlarmById(id: Long): CustomAlarm?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: CustomAlarm): Long

    @Update
    suspend fun updateAlarm(alarm: CustomAlarm)

    @Query("DELETE FROM custom_alarms WHERE id = :id")
    suspend fun deleteAlarmById(id: Long)

    @Query("UPDATE custom_alarms SET isEnabled = :enabled WHERE id = :id")
    suspend fun setAlarmEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM custom_alarms")
    suspend fun deleteAllAlarms()
}
