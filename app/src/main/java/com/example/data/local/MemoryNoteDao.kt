package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MemoryNote
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryNoteDao {
    @Query("SELECT * FROM memory_notes ORDER BY updatedAt DESC, id DESC")
    fun observeAllNotes(): Flow<List<MemoryNote>>

    @Query("SELECT * FROM memory_notes ORDER BY updatedAt DESC, id DESC")
    suspend fun getAllNotesSync(): List<MemoryNote>

    @Query("SELECT * FROM memory_notes WHERE personId = :personId ORDER BY updatedAt DESC, id DESC")
    fun observeNotesForPerson(personId: Long): Flow<List<MemoryNote>>

    @Query("SELECT * FROM memory_notes WHERE specialDayId = :specialDayId ORDER BY updatedAt DESC, id DESC")
    fun observeNotesForSpecialDay(specialDayId: Long): Flow<List<MemoryNote>>

    @Query("SELECT * FROM memory_notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): MemoryNote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: MemoryNote): Long

    @Update
    suspend fun updateNote(note: MemoryNote)

    @Query("DELETE FROM memory_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM memory_notes")
    suspend fun deleteAllNotes()
}
