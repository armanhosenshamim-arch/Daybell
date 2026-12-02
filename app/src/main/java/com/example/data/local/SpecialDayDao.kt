package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SpecialDayEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialDayDao {
    @Query("SELECT * FROM special_days ORDER BY month ASC, dayOfMonth ASC, id ASC")
    fun observeAllEvents(): Flow<List<SpecialDayEvent>>

    @Query("SELECT * FROM special_days")
    suspend fun getAllEventsSync(): List<SpecialDayEvent>

    @Query("SELECT * FROM special_days WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: Long): SpecialDayEvent?

    @Query("SELECT * FROM special_days WHERE id = :id LIMIT 1")
    fun observeEventById(id: Long): Flow<SpecialDayEvent?>

    @Query("SELECT COUNT(*) FROM special_days WHERE builtInKey IS NOT NULL")
    suspend fun countBuiltInEvents(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SpecialDayEvent): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<SpecialDayEvent>)

    @Update
    suspend fun updateEvent(event: SpecialDayEvent)

    @Query("DELETE FROM special_days WHERE id = :id")
    suspend fun deleteEventById(id: Long)

    @Query("UPDATE special_days SET isAlarmEnabled = :enabled WHERE id = :id")
    suspend fun setAlarmEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE special_days SET isBuiltInActive = :active, isAlarmEnabled = :alarmEnabled WHERE id = :id")
    suspend fun setBuiltInState(id: Long, active: Boolean, alarmEnabled: Boolean)

    @Query("UPDATE special_days SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("SELECT * FROM special_days WHERE personId = :personId ORDER BY month ASC, dayOfMonth ASC")
    suspend fun getEventsForPersonSync(personId: Long): List<SpecialDayEvent>

    @Query("DELETE FROM special_days")
    suspend fun deleteAllEvents()
}
