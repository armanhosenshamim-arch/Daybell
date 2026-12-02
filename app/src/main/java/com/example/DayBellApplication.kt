package com.example

import android.app.Application
import androidx.room.withTransaction
import com.example.alarm.AlarmMediaManager
import com.example.alarm.AlarmNotifications
import com.example.alarm.AlarmScheduler
import com.example.data.local.DayBellDatabase
import com.example.data.local.LocalPhotoStorage
import com.example.data.local.PreferencesManager
import com.example.data.repository.LocalSpecialDayRepository
import com.example.data.repository.SpecialDayRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DayBellApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: DayBellDatabase by lazy { DayBellDatabase.getInstance(this) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
    val alarmScheduler: AlarmScheduler by lazy { AlarmScheduler(this) }
    val repository: SpecialDayRepository by lazy {
        LocalSpecialDayRepository(
            dao = database.specialDayDao(),
            customAlarmDao = database.customAlarmDao(),
            reminderDao = database.specialDayReminderDao(),
            personDao = database.personProfileDao(),
            noteDao = database.memoryNoteDao(),
            alarmScheduler = alarmScheduler,
            clearAllPhotos = { LocalPhotoStorage.clearAllPhotos(this) },
            isMediaUriReadable = { uri -> AlarmMediaManager.isMediaUriReadable(this, uri) },
            runInTransaction = { block -> database.withTransaction { block() } }
        )
    }

    override fun onCreate() {
        super.onCreate()
        AlarmNotifications.ensureChannel(this)
        appScope.launch {
            runCatching {
                database.ensureBuiltInSeeded()
                repository.syncAllAlarms()
            }
        }
    }
}
