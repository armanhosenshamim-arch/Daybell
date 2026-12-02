package com.example.data.backup

import com.example.data.local.UserPreferences
import com.example.data.model.CustomAlarm
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder

/**
 * Clean, structured snapshot of all locally persisted DayBell records.
 * Keeps UUIDs and normalized relationships intact so local JSON export/import
 * works reliably without embedding large binary media files.
 */
data class DayBellBackupSnapshot(
    val schemaVersion: Int = 3,
    val exportedAt: Long = System.currentTimeMillis(),
    val people: List<PersonProfile>,
    val specialDays: List<SpecialDayEvent>,
    val reminders: List<SpecialDayReminder>,
    val customAlarms: List<CustomAlarm>,
    val notes: List<MemoryNote>,
    val preferences: UserPreferences = UserPreferences()
)

sealed interface ImportBackupResult {
    data class Success(
        val peopleCount: Int,
        val eventsCount: Int,
        val remindersCount: Int,
        val alarmsCount: Int,
        val notesCount: Int,
        val unavailableMediaCount: Int
    ) : ImportBackupResult

    data object InvalidFile : ImportBackupResult
    data object ReadError : ImportBackupResult
}
