package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "memory_notes",
    foreignKeys = [
        ForeignKey(
            entity = PersonProfile::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SpecialDayEvent::class,
            parentColumns = ["id"],
            childColumns = ["specialDayId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("personId"),
        Index("specialDayId")
    ]
)
data class MemoryNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uuid: String = UUID.randomUUID().toString(),
    val personId: Long? = null,
    val specialDayId: Long? = null,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
