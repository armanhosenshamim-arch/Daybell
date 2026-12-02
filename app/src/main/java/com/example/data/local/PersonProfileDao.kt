package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PersonProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonProfileDao {
    @Query("SELECT * FROM people_profiles ORDER BY isFavorite DESC, name COLLATE NOCASE ASC, id ASC")
    fun observeAllPeople(): Flow<List<PersonProfile>>

    @Query("SELECT * FROM people_profiles ORDER BY isFavorite DESC, name COLLATE NOCASE ASC, id ASC")
    suspend fun getAllPeopleSync(): List<PersonProfile>

    @Query("SELECT * FROM people_profiles WHERE id = :id LIMIT 1")
    suspend fun getPersonById(id: Long): PersonProfile?

    @Query("SELECT * FROM people_profiles WHERE id = :id LIMIT 1")
    fun observePersonById(id: Long): Flow<PersonProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonProfile): Long

    @Update
    suspend fun updatePerson(person: PersonProfile)

    @Query("DELETE FROM people_profiles WHERE id = :id")
    suspend fun deletePersonById(id: Long)

    @Query("UPDATE people_profiles SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM people_profiles")
    suspend fun deleteAllPeople()
}
