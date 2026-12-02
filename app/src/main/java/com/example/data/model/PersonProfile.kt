package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "people_profiles")
data class PersonProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val relationshipPreset: RelationshipPreset = RelationshipPreset.OTHER,
    val customRelationship: String = "",
    val photoPath: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
