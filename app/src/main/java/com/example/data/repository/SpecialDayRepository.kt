package com.example.data.repository

import com.example.alarm.AlarmScheduler
import com.example.alarm.RescheduleSummary
import com.example.alarm.ScheduleOutcome
import com.example.data.backup.DayBellBackupManager
import com.example.data.backup.DayBellBackupSnapshot
import com.example.data.backup.ImportBackupResult
import com.example.data.local.BuiltInSpecialDays
import com.example.data.local.CustomAlarmDao
import com.example.data.local.LocalPhotoStorage
import com.example.data.local.MemoryNoteDao
import com.example.data.local.PersonProfileDao
import com.example.data.local.SpecialDayDao
import com.example.data.local.SpecialDayReminderDao
import com.example.data.local.UserPreferences
import com.example.data.model.AlarmRepeatType
import com.example.data.model.CustomAlarm
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.domain.DateCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.io.File

interface SpecialDayRepository {
    val scheduleOutcomes: SharedFlow<ScheduleOutcome>

    fun observeAllEvents(): Flow<List<SpecialDayEvent>>
    fun observeEventById(id: Long): Flow<SpecialDayEvent?>
    suspend fun getEventById(id: Long): SpecialDayEvent?
    suspend fun saveEvent(event: SpecialDayEvent): Long
    suspend fun deleteEvent(id: Long)
    suspend fun setAlarmEnabled(event: SpecialDayEvent, enabled: Boolean)
    suspend fun setBuiltInSelected(event: SpecialDayEvent, selected: Boolean)
    suspend fun setEventFavorite(eventId: Long, favorite: Boolean)

    // Special Day Multiple Reminders
    fun observeAllReminders(): Flow<List<SpecialDayReminder>>
    fun observeRemindersForEvent(specialDayId: Long): Flow<List<SpecialDayReminder>>
    suspend fun getReminderById(id: Long): SpecialDayReminder?
    suspend fun saveReminder(reminder: SpecialDayReminder): Long
    suspend fun deleteReminder(reminderId: Long)
    suspend fun setReminderEnabled(reminder: SpecialDayReminder, enabled: Boolean)

    // Custom Alarms
    fun observeAllCustomAlarms(): Flow<List<CustomAlarm>>
    suspend fun getCustomAlarmById(id: Long): CustomAlarm?
    suspend fun saveCustomAlarm(alarm: CustomAlarm): Long
    suspend fun deleteCustomAlarm(alarmId: Long)
    suspend fun setCustomAlarmEnabled(alarm: CustomAlarm, enabled: Boolean)

    // People Profiles
    fun observeAllPeople(): Flow<List<PersonProfile>>
    fun observePersonById(id: Long): Flow<PersonProfile?>
    suspend fun getPersonById(id: Long): PersonProfile?
    suspend fun savePerson(person: PersonProfile): Long
    suspend fun deletePerson(personId: Long)
    suspend fun setPersonFavorite(personId: Long, favorite: Boolean)

    // Personal Memory Notes
    fun observeAllNotes(): Flow<List<MemoryNote>>
    suspend fun saveNote(note: MemoryNote): Long
    suspend fun deleteNote(noteId: Long)

    // Backup & Restore / Reset
    suspend fun createLocalBackupSnapshot(preferences: UserPreferences = UserPreferences()): DayBellBackupSnapshot
    suspend fun exportBackupJson(preferences: UserPreferences): String
    suspend fun importBackupJson(
        rawJson: String,
        onRestorePreferences: suspend (UserPreferences) -> Unit
    ): ImportBackupResult
    suspend fun resetAllAppData(onResetPreferences: suspend () -> Unit)

    suspend fun syncAllAlarms(): RescheduleSummary
}

class LocalSpecialDayRepository(
    private val dao: SpecialDayDao,
    private val customAlarmDao: CustomAlarmDao,
    private val reminderDao: SpecialDayReminderDao,
    private val personDao: PersonProfileDao,
    private val noteDao: MemoryNoteDao,
    private val alarmScheduler: AlarmScheduler,
    private val deletePhotoFile: (String?) -> Unit = LocalPhotoStorage::deletePhotoFile,
    private val clearAllPhotos: () -> Unit = {},
    private val isMediaUriReadable: (String?) -> Boolean = { false },
    private val runInTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() }
) : SpecialDayRepository {

    private val _scheduleOutcomes = MutableSharedFlow<ScheduleOutcome>(extraBufferCapacity = 8)
    override val scheduleOutcomes: SharedFlow<ScheduleOutcome> = _scheduleOutcomes.asSharedFlow()

    override fun observeAllEvents(): Flow<List<SpecialDayEvent>> = dao.observeAllEvents()

    override fun observeEventById(id: Long): Flow<SpecialDayEvent?> = dao.observeEventById(id)

    override suspend fun getEventById(id: Long): SpecialDayEvent? = dao.getEventById(id)

    override suspend fun saveEvent(event: SpecialDayEvent): Long {
        val savedId = if (event.id == 0L) {
            dao.insertEvent(event)
        } else {
            dao.updateEvent(event)
            event.id
        }
        val persisted = dao.getEventById(savedId)
        if (persisted != null) {
            val outcome = alarmScheduler.scheduleEventAlarms(persisted)
            emitIfFallbackOrFailed(outcome)
            reminderDao.getRemindersForEventSync(savedId).forEach { reminder ->
                emitIfFallbackOrFailed(alarmScheduler.scheduleReminderAlarm(persisted, reminder))
            }
        }
        return savedId
    }

    override suspend fun deleteEvent(id: Long) {
        reminderDao.getRemindersForEventSync(id).forEach { reminder ->
            alarmScheduler.cancelReminderAlarm(reminder.id)
        }
        alarmScheduler.cancelEventAlarms(id)
        dao.deleteEventById(id)
    }

    override suspend fun setAlarmEnabled(event: SpecialDayEvent, enabled: Boolean) {
        val nextMode = if (enabled && event.alarmMode == SpecialDayAlarmMode.NO_ALARM) {
            SpecialDayAlarmMode.BUILT_IN_ALARM
        } else {
            event.alarmMode
        }
        val updated = if (event.isBuiltIn && enabled && !event.isBuiltInActive) {
            event.copy(isBuiltInActive = true, isAlarmEnabled = true, alarmMode = nextMode)
        } else {
            event.copy(isAlarmEnabled = enabled, alarmMode = nextMode)
        }
        dao.updateEvent(updated)
        emitIfFallbackOrFailed(alarmScheduler.scheduleEventAlarms(updated))
    }

    override suspend fun setBuiltInSelected(event: SpecialDayEvent, selected: Boolean) {
        val nextMode = if (selected && event.alarmMode == SpecialDayAlarmMode.NO_ALARM) {
            SpecialDayAlarmMode.BUILT_IN_ALARM
        } else {
            event.alarmMode
        }
        val updated = event.copy(
            isBuiltInActive = selected,
            isAlarmEnabled = selected,
            alarmMode = nextMode
        )
        dao.updateEvent(updated)
        emitIfFallbackOrFailed(alarmScheduler.scheduleEventAlarms(updated))
        reminderDao.getRemindersForEventSync(updated.id).forEach { reminder ->
            emitIfFallbackOrFailed(alarmScheduler.scheduleReminderAlarm(updated, reminder))
        }
    }

    override suspend fun setEventFavorite(eventId: Long, favorite: Boolean) {
        dao.setFavorite(eventId, favorite)
    }

    override fun observeAllReminders(): Flow<List<SpecialDayReminder>> =
        reminderDao.observeAllReminders()

    override fun observeRemindersForEvent(specialDayId: Long): Flow<List<SpecialDayReminder>> =
        reminderDao.observeRemindersForEvent(specialDayId)

    override suspend fun getReminderById(id: Long): SpecialDayReminder? =
        reminderDao.getReminderById(id)

    override suspend fun saveReminder(reminder: SpecialDayReminder): Long {
        val savedId = if (reminder.id == 0L) {
            reminderDao.insertReminder(reminder)
        } else {
            reminderDao.updateReminder(reminder)
            reminder.id
        }
        val persisted = reminderDao.getReminderById(savedId)
        val parent = dao.getEventById(reminder.specialDayId)
        if (persisted != null && parent != null) {
            emitIfFallbackOrFailed(alarmScheduler.scheduleReminderAlarm(parent, persisted))
        }
        return savedId
    }

    override suspend fun deleteReminder(reminderId: Long) {
        alarmScheduler.cancelReminderAlarm(reminderId)
        reminderDao.deleteReminderById(reminderId)
    }

    override suspend fun setReminderEnabled(reminder: SpecialDayReminder, enabled: Boolean) {
        val updated = reminder.copy(isEnabled = enabled)
        reminderDao.updateReminder(updated)
        val parent = dao.getEventById(updated.specialDayId)
        if (parent != null) {
            emitIfFallbackOrFailed(alarmScheduler.scheduleReminderAlarm(parent, updated))
        }
    }

    override fun observeAllCustomAlarms(): Flow<List<CustomAlarm>> =
        customAlarmDao.observeAllAlarms()

    override suspend fun getCustomAlarmById(id: Long): CustomAlarm? =
        customAlarmDao.getAlarmById(id)

    override suspend fun saveCustomAlarm(alarm: CustomAlarm): Long {
        val savedId = if (alarm.id == 0L) {
            customAlarmDao.insertAlarm(alarm)
        } else {
            customAlarmDao.updateAlarm(alarm)
            alarm.id
        }
        val persisted = customAlarmDao.getAlarmById(savedId)
        if (persisted != null) {
            emitIfFallbackOrFailed(alarmScheduler.scheduleCustomAlarm(persisted))
        }
        return savedId
    }

    override suspend fun deleteCustomAlarm(alarmId: Long) {
        alarmScheduler.cancelCustomAlarm(alarmId)
        customAlarmDao.deleteAlarmById(alarmId)
    }

    override suspend fun setCustomAlarmEnabled(alarm: CustomAlarm, enabled: Boolean) {
        val updated = alarm.copy(isEnabled = enabled)
        customAlarmDao.updateAlarm(updated)
        emitIfFallbackOrFailed(alarmScheduler.scheduleCustomAlarm(updated))
    }

    override fun observeAllPeople(): Flow<List<PersonProfile>> =
        personDao.observeAllPeople()

    override fun observePersonById(id: Long): Flow<PersonProfile?> =
        personDao.observePersonById(id)

    override suspend fun getPersonById(id: Long): PersonProfile? =
        personDao.getPersonById(id)

    override suspend fun savePerson(person: PersonProfile): Long {
        val now = System.currentTimeMillis()
        if (person.id == 0L) {
            return personDao.insertPerson(person.copy(createdAt = now, updatedAt = now))
        } else {
            val previous = personDao.getPersonById(person.id)
            if (previous != null && previous.photoPath != null && previous.photoPath != person.photoPath) {
                deletePhotoFile(previous.photoPath)
            }
            personDao.updatePerson(person.copy(updatedAt = now))
            return person.id
        }
    }

    override suspend fun deletePerson(personId: Long) {
        val existing = personDao.getPersonById(personId)
        if (existing?.photoPath != null) {
            deletePhotoFile(existing.photoPath)
        }
        personDao.deletePersonById(personId)
    }

    override suspend fun setPersonFavorite(personId: Long, favorite: Boolean) {
        personDao.setFavorite(personId, favorite, System.currentTimeMillis())
    }

    override fun observeAllNotes(): Flow<List<MemoryNote>> =
        noteDao.observeAllNotes()

    override suspend fun saveNote(note: MemoryNote): Long {
        val now = System.currentTimeMillis()
        return if (note.id == 0L) {
            noteDao.insertNote(note.copy(createdAt = now, updatedAt = now))
        } else {
            val updated = note.copy(updatedAt = now)
            noteDao.updateNote(updated)
            note.id
        }
    }

    override suspend fun deleteNote(noteId: Long) {
        noteDao.deleteNoteById(noteId)
    }

    override suspend fun createLocalBackupSnapshot(preferences: UserPreferences): DayBellBackupSnapshot {
        return DayBellBackupSnapshot(
            people = personDao.getAllPeopleSync(),
            specialDays = dao.getAllEventsSync(),
            reminders = reminderDao.getAllRemindersSync(),
            customAlarms = customAlarmDao.getAllAlarmsSync(),
            notes = noteDao.getAllNotesSync(),
            preferences = preferences
        )
    }

    override suspend fun exportBackupJson(preferences: UserPreferences): String {
        val snapshot = createLocalBackupSnapshot(preferences)
        return DayBellBackupManager.serializeToJson(snapshot, preferences)
    }

    override suspend fun importBackupJson(
        rawJson: String,
        onRestorePreferences: suspend (UserPreferences) -> Unit
    ): ImportBackupResult {
        val parsed = DayBellBackupManager.parseFromJson(rawJson) ?: return ImportBackupResult.InvalidFile

        cancelAllScheduledAlarms()

        var unavailableMediaCount = 0
        var importedPeopleCount = 0
        var importedEventsCount = 0
        var importedRemindersCount = 0
        var importedAlarmsCount = 0
        var importedNotesCount = 0

        runInTransaction {
            noteDao.deleteAllNotes()
            reminderDao.deleteAllReminders()
            dao.deleteAllEvents()
            customAlarmDao.deleteAllAlarms()
            personDao.deleteAllPeople()

            val personIdMap = mutableMapOf<Long, Long>()
            parsed.people.forEach { person ->
                val validPhotoPath = person.photoPath?.takeIf { path -> File(path).exists() }
                if (!person.photoPath.isNullOrBlank() && validPhotoPath == null) {
                    unavailableMediaCount++
                }
                val newId = personDao.insertPerson(
                    person.copy(
                        id = 0L,
                        photoPath = validPhotoPath
                    )
                )
                if (person.id > 0L) {
                    personIdMap[person.id] = newId
                }
                importedPeopleCount++
            }

            val eventIdMap = mutableMapOf<Long, Long>()
            val importedBuiltInKeys = mutableSetOf<String>()
            parsed.events.forEach { event ->
                event.builtInKey?.let { importedBuiltInKeys.add(it) }
                if (!event.customAudioUri.isNullOrBlank() && !isMediaUriReadable(event.customAudioUri)) {
                    unavailableMediaCount++
                }
                if (!event.videoUri.isNullOrBlank() && !isMediaUriReadable(event.videoUri)) {
                    unavailableMediaCount++
                }
                if (!event.bgMusicUri.isNullOrBlank() && !isMediaUriReadable(event.bgMusicUri)) {
                    unavailableMediaCount++
                }
                val mappedPersonId = event.personId?.let { personIdMap[it] }
                val newId = dao.insertEvent(
                    event.copy(
                        id = 0L,
                        personId = mappedPersonId
                    )
                )
                if (event.id > 0L) {
                    eventIdMap[event.id] = newId
                }
                if (event.isBuiltInActive) {
                    importedEventsCount++
                }
            }

            // Ensure any default built-in holidays missing from the backup remain available (unselected)
            val missingBuiltIns = BuiltInSpecialDays.defaults()
                .filter { it.builtInKey !in importedBuiltInKeys }
            if (missingBuiltIns.isNotEmpty()) {
                dao.insertAll(missingBuiltIns)
            }

            parsed.reminders.forEach { reminder ->
                val mappedEventId = eventIdMap[reminder.specialDayId] ?: return@forEach
                if (!reminder.customAudioUri.isNullOrBlank() && !isMediaUriReadable(reminder.customAudioUri)) {
                    unavailableMediaCount++
                }
                if (!reminder.videoUri.isNullOrBlank() && !isMediaUriReadable(reminder.videoUri)) {
                    unavailableMediaCount++
                }
                if (!reminder.bgMusicUri.isNullOrBlank() && !isMediaUriReadable(reminder.bgMusicUri)) {
                    unavailableMediaCount++
                }
                reminderDao.insertReminder(
                    reminder.copy(
                        id = 0L,
                        specialDayId = mappedEventId
                    )
                )
                importedRemindersCount++
            }

            parsed.customAlarms.forEach { alarm ->
                if (!alarm.customAudioUri.isNullOrBlank() && !isMediaUriReadable(alarm.customAudioUri)) {
                    unavailableMediaCount++
                }
                if (!alarm.videoUri.isNullOrBlank() && !isMediaUriReadable(alarm.videoUri)) {
                    unavailableMediaCount++
                }
                if (!alarm.bgMusicUri.isNullOrBlank() && !isMediaUriReadable(alarm.bgMusicUri)) {
                    unavailableMediaCount++
                }
                customAlarmDao.insertAlarm(alarm.copy(id = 0L))
                importedAlarmsCount++
            }

            parsed.notes.forEach { note ->
                val mappedPersonId = note.personId?.let { personIdMap[it] }
                val mappedEventId = note.specialDayId?.let { eventIdMap[it] }
                if (mappedPersonId != null || mappedEventId != null) {
                    noteDao.insertNote(
                        note.copy(
                            id = 0L,
                            personId = mappedPersonId,
                            specialDayId = mappedEventId
                        )
                    )
                    importedNotesCount++
                }
            }
        }

        if (parsed.preferences != null) {
            onRestorePreferences(parsed.preferences)
        }
        syncAllAlarms()

        return ImportBackupResult.Success(
            peopleCount = importedPeopleCount,
            eventsCount = importedEventsCount,
            remindersCount = importedRemindersCount,
            alarmsCount = importedAlarmsCount,
            notesCount = importedNotesCount,
            unavailableMediaCount = unavailableMediaCount
        )
    }

    override suspend fun resetAllAppData(onResetPreferences: suspend () -> Unit) {
        cancelAllScheduledAlarms()
        runInTransaction {
            noteDao.deleteAllNotes()
            reminderDao.deleteAllReminders()
            dao.deleteAllEvents()
            customAlarmDao.deleteAllAlarms()
            personDao.deleteAllPeople()
            dao.insertAll(BuiltInSpecialDays.defaults())
        }
        clearAllPhotos()
        onResetPreferences()
    }

    private suspend fun cancelAllScheduledAlarms() {
        dao.getAllEventsSync().forEach { alarmScheduler.cancelEventAlarms(it.id) }
        reminderDao.getAllRemindersSync().forEach { alarmScheduler.cancelReminderAlarm(it.id) }
        customAlarmDao.getAllAlarmsSync().forEach { alarmScheduler.cancelCustomAlarm(it.id) }
    }

    override suspend fun syncAllAlarms(): RescheduleSummary {
        val nowMillis = System.currentTimeMillis()
        val events = dao.getAllEventsSync()
        val reminders = reminderDao.getAllRemindersSync()
        val alarms = customAlarmDao.getAllAlarmsSync()

        // Gracefully disable past missed one-time alarms so they never fire late or remain stale ON
        val cleanedAlarms = alarms.map { alarm ->
            if (alarm.isEnabled &&
                alarm.repeatType == AlarmRepeatType.ONCE &&
                DateCalculator.nextCustomAlarmMillis(alarm, nowMillis) == null
            ) {
                alarmScheduler.cancelCustomAlarm(alarm.id)
                customAlarmDao.setAlarmEnabled(alarm.id, false)
                alarm.copy(isEnabled = false)
            } else {
                alarm
            }
        }

        return alarmScheduler.rescheduleAll(events, reminders, cleanedAlarms)
    }

    private fun emitIfFallbackOrFailed(outcome: ScheduleOutcome) {
        if (outcome == ScheduleOutcome.INEXACT_FALLBACK || outcome == ScheduleOutcome.FAILED) {
            _scheduleOutcomes.tryEmit(outcome)
        }
    }
}
