package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alarm.ScheduleOutcome
import com.example.data.backup.ImportBackupResult
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.CustomAlarm
import com.example.data.model.EventCategory
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.data.model.ThemeMode
import com.example.data.repository.SpecialDayRepository
import com.example.domain.DateCalculator
import com.example.domain.DayDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiNotice {
    data object ExactAlarmFallback : UiNotice
    data object PhotoSaveError : UiNotice
    data class DiagnosticsPassed(val scheduledCount: Int) : UiNotice
    data object DiagnosticsFallback : UiNotice
    data object BackupExported : UiNotice
    data object BackupExportFailed : UiNotice
    data object BackupInvalidFile : UiNotice
    data object BackupReadFailed : UiNotice
    data object DataResetComplete : UiNotice
    data object GenericError : UiNotice
}

data class UpcomingEventEntry(
    val event: SpecialDayEvent,
    val daysUntil: Int
)

data class DayBellUiState(
    val preferencesLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val allEvents: List<SpecialDayEvent> = emptyList(),
    val activeEvents: List<SpecialDayEvent> = emptyList(),
    val todaysEvents: List<SpecialDayEvent> = emptyList(),
    val upcomingEvents: List<SpecialDayEvent> = emptyList(),
    val upcomingEntries: List<UpcomingEventEntry> = emptyList(),
    val builtInEvents: List<SpecialDayEvent> = emptyList(),
    val customAlarms: List<CustomAlarm> = emptyList(),
    val allReminders: List<SpecialDayReminder> = emptyList(),
    val people: List<PersonProfile> = emptyList(),
    val allNotes: List<MemoryNote> = emptyList(),
    val displayedYear: Int = DayDate.today().year,
    val displayedMonth: Int = DayDate.today().month,
    val selectedDate: DayDate = DayDate.today(),
    val eventsOnSelectedDate: List<SpecialDayEvent> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryFilter: EventCategory? = null,
    val favoritesOnlyFilter: Boolean = false,
    val peopleById: Map<Long, PersonProfile> = emptyMap(),
    val eventsByPersonId: Map<Long, List<SpecialDayEvent>> = emptyMap(),
    val notesByPersonId: Map<Long, List<MemoryNote>> = emptyMap(),
    val notesByEventId: Map<Long, List<MemoryNote>> = emptyMap(),
    val remindersByEventId: Map<Long, List<SpecialDayReminder>> = emptyMap(),
    val activeAlarmCount: Int = 0
) {
    val favoritePeople: List<PersonProfile>
        get() = people.filter { it.isFavorite }

    val favoriteEvents: List<SpecialDayEvent>
        get() = upcomingEvents.filter { it.isFavorite }

    val nextUpcomingSpecialDay: UpcomingEventEntry?
        get() = upcomingEntries.firstOrNull { it.daysUntil > 0 } ?: upcomingEntries.firstOrNull()

    fun personById(personId: Long?): PersonProfile? =
        personId?.let { peopleById[it] }

    fun eventsForPerson(personId: Long): List<SpecialDayEvent> =
        eventsByPersonId[personId].orEmpty()

    fun notesForPerson(personId: Long): List<MemoryNote> =
        notesByPersonId[personId].orEmpty()

    fun notesForEvent(eventId: Long): List<MemoryNote> =
        notesByEventId[eventId].orEmpty()

    fun remindersForEvent(eventId: Long): List<SpecialDayReminder> =
        remindersByEventId[eventId].orEmpty()
}

private data class CalendarUiSelection(
    val displayedYear: Int,
    val displayedMonth: Int,
    val selectedDate: DayDate,
    val searchQuery: String,
    val categoryFilter: EventCategory?,
    val favoritesOnlyFilter: Boolean
)

private data class CoreRecordsBundle(
    val prefs: UserPreferences,
    val events: List<SpecialDayEvent>,
    val customAlarms: List<CustomAlarm>,
    val reminders: List<SpecialDayReminder>
)

private data class MemoryRecordsBundle(
    val people: List<PersonProfile>,
    val notes: List<MemoryNote>
)

class DayBellViewModel(
    private val repository: SpecialDayRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val today = DayDate.today()
    private val selectionState = MutableStateFlow(
        CalendarUiSelection(
            displayedYear = today.year,
            displayedMonth = today.month,
            selectedDate = today,
            searchQuery = "",
            categoryFilter = null,
            favoritesOnlyFilter = false
        )
    )

    private val _notices = MutableSharedFlow<UiNotice>(extraBufferCapacity = 8)
    val notices: SharedFlow<UiNotice> = _notices.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.scheduleOutcomes.collect { outcome ->
                if (outcome == ScheduleOutcome.INEXACT_FALLBACK || outcome == ScheduleOutcome.FAILED) {
                    _notices.tryEmit(UiNotice.ExactAlarmFallback)
                }
            }
        }
    }

    private val coreRecordsFlow = combine(
        preferencesManager.preferencesFlow,
        repository.observeAllEvents(),
        repository.observeAllCustomAlarms(),
        repository.observeAllReminders()
    ) { prefs, events, customAlarms, reminders ->
        CoreRecordsBundle(prefs, events, customAlarms, reminders)
    }

    private val memoryRecordsFlow = combine(
        repository.observeAllPeople(),
        repository.observeAllNotes()
    ) { people, notes ->
        MemoryRecordsBundle(people, notes)
    }

    val uiState: StateFlow<DayBellUiState> = combine(
        coreRecordsFlow,
        memoryRecordsFlow,
        selectionState
    ) { core, memory, sel ->
        val currentToday = DayDate.today()
        val active = core.events.filter { it.isBuiltInActive }
        val todays = active.filter { DateCalculator.occursOnDate(it, currentToday) }
            .sortedWith(compareBy({ it.alarmHour }, { it.alarmMinute }))

        val upcomingPairs = active
            .mapNotNull { event ->
                val days = DateCalculator.daysUntilNextOccurrence(event, currentToday)
                if (days != null) UpcomingEventEntry(event, days) else null
            }
            .sortedWith(compareBy({ it.daysUntil }, { it.event.alarmHour }, { it.event.alarmMinute }))

        val upcoming = upcomingPairs.map { it.event }
        val builtIns = core.events.filter { it.isBuiltIn }
        val onSelected = active.filter { DateCalculator.occursOnDate(it, sel.selectedDate) }

        val daysMap = upcomingPairs.associate { it.event.id to it.daysUntil }
        val peopleById = memory.people.associateBy { it.id }
        val eventsByPersonId = active
            .filter { it.personId != null }
            .groupBy { it.personId!! }
            .mapValues { (_, list) ->
                list.sortedWith(
                    compareBy(
                        { daysMap[it.id] ?: Int.MAX_VALUE },
                        { it.month },
                        { it.dayOfMonth }
                    )
                )
            }
        val notesByPersonId = memory.notes.filter { it.personId != null }.groupBy { it.personId!! }
        val notesByEventId = memory.notes.filter { it.specialDayId != null }.groupBy { it.specialDayId!! }
        val remindersByEventId = core.reminders.groupBy { it.specialDayId }

        val activeCustomAlarmsCount = core.customAlarms.count { it.isEnabled }
        val activeSpecialAlarmsCount = active.count { it.hasActiveMainAlarm }
        val activeExtraRemindersCount = core.reminders.count { rem ->
            rem.isEnabled && active.any { ev -> ev.id == rem.specialDayId }
        }

        DayBellUiState(
            preferencesLoaded = true,
            preferences = core.prefs,
            allEvents = core.events,
            activeEvents = active,
            todaysEvents = todays,
            upcomingEvents = upcoming,
            upcomingEntries = upcomingPairs,
            builtInEvents = builtIns,
            customAlarms = core.customAlarms,
            allReminders = core.reminders,
            people = memory.people,
            allNotes = memory.notes,
            displayedYear = sel.displayedYear,
            displayedMonth = sel.displayedMonth,
            selectedDate = sel.selectedDate,
            eventsOnSelectedDate = onSelected,
            searchQuery = sel.searchQuery,
            selectedCategoryFilter = sel.categoryFilter,
            favoritesOnlyFilter = sel.favoritesOnlyFilter,
            peopleById = peopleById,
            eventsByPersonId = eventsByPersonId,
            notesByPersonId = notesByPersonId,
            notesByEventId = notesByEventId,
            remindersByEventId = remindersByEventId,
            activeAlarmCount = activeCustomAlarmsCount + activeSpecialAlarmsCount + activeExtraRemindersCount
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DayBellUiState()
        )

    fun toggleLanguage() {
        viewModelScope.launch {
            preferencesManager.toggleLanguage()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesManager.setLanguage(language)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesManager.setThemeMode(mode)
        }
    }

    fun setAlarmCallMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setAlarmCallMode(enabled)
        }
    }

    fun setFullScreenAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setFullScreenAlarmEnabled(enabled)
        }
    }

    fun setSnoozeMinutes(minutes: Int) {
        viewModelScope.launch {
            preferencesManager.setSnoozeMinutes(minutes)
        }
    }

    fun setVibrateOnAlarm(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setVibrateOnAlarm(enabled)
        }
    }

    fun setDefaultBuiltInSound(sound: BuiltInSound) {
        viewModelScope.launch {
            preferencesManager.setDefaultBuiltInSound(sound)
        }
    }

    fun setDefaultVideoAudioEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setDefaultVideoAudioEnabled(enabled)
        }
    }

    fun setDefaultBgMusicSourceType(type: SoundSourceType) {
        viewModelScope.launch {
            preferencesManager.setDefaultBgMusicSourceType(type)
        }
    }

    fun setDefaultBuiltInMusic(music: BuiltInMusic) {
        viewModelScope.launch {
            preferencesManager.setDefaultBuiltInMusic(music)
        }
    }

    fun runAlarmDiagnostics() {
        viewModelScope.launch {
            val summary = repository.syncAllAlarms()
            if (summary.fallbackCount > 0 || summary.failedCount > 0) {
                _notices.tryEmit(UiNotice.DiagnosticsFallback)
            } else {
                _notices.tryEmit(UiNotice.DiagnosticsPassed(summary.scheduledCount))
            }
        }
    }

    fun reportPhotoSaveError() {
        _notices.tryEmit(UiNotice.PhotoSaveError)
    }

    fun reportBackupExported() {
        _notices.tryEmit(UiNotice.BackupExported)
    }

    fun reportBackupExportFailed() {
        _notices.tryEmit(UiNotice.BackupExportFailed)
    }

    fun reportBackupReadFailed() {
        _notices.tryEmit(UiNotice.BackupReadFailed)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesManager.setOnboardingCompleted(true)
        }
    }

    fun exportBackupJson(
        onReady: (String) -> Unit,
        onError: () -> Unit = {}
    ) {
        viewModelScope.launch {
            runCatching {
                val prefs = preferencesManager.getPreferencesSync()
                repository.exportBackupJson(prefs)
            }.onSuccess { json ->
                onReady(json)
            }.onFailure {
                _notices.tryEmit(UiNotice.BackupExportFailed)
                onError()
            }
        }
    }

    fun importBackupJson(
        rawJson: String,
        onResult: (ImportBackupResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = runCatching {
                repository.importBackupJson(rawJson) { restoredPrefs ->
                    preferencesManager.restoreFromBackup(restoredPrefs, keepOnboardingCompleted = true)
                }
            }.getOrElse { ImportBackupResult.ReadError }

            when (result) {
                ImportBackupResult.InvalidFile -> _notices.tryEmit(UiNotice.BackupInvalidFile)
                ImportBackupResult.ReadError -> _notices.tryEmit(UiNotice.BackupReadFailed)
                is ImportBackupResult.Success -> {}
            }
            onResult(result)
        }
    }

    fun resetAllAppData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            runCatching {
                repository.resetAllAppData {
                    preferencesManager.resetToDefaults(keepOnboardingCompleted = true)
                }
            }.onSuccess {
                _notices.tryEmit(UiNotice.DataResetComplete)
                onComplete()
            }.onFailure {
                _notices.tryEmit(UiNotice.GenericError)
            }
        }
    }

    fun previousMonth() {
        selectionState.update { s ->
            if (s.displayedMonth == 1) {
                s.copy(displayedYear = s.displayedYear - 1, displayedMonth = 12)
            } else {
                s.copy(displayedMonth = s.displayedMonth - 1)
            }
        }
    }

    fun nextMonth() {
        selectionState.update { s ->
            if (s.displayedMonth == 12) {
                s.copy(displayedYear = s.displayedYear + 1, displayedMonth = 1)
            } else {
                s.copy(displayedMonth = s.displayedMonth + 1)
            }
        }
    }

    fun jumpToToday() {
        val now = DayDate.today()
        selectionState.update {
            it.copy(
                displayedYear = now.year,
                displayedMonth = now.month,
                selectedDate = now
            )
        }
    }

    fun selectDate(date: DayDate) {
        selectionState.update {
            it.copy(
                displayedYear = date.year,
                displayedMonth = date.month,
                selectedDate = date
            )
        }
    }

    fun updateSearchQuery(query: String) {
        selectionState.update { it.copy(searchQuery = query) }
    }

    fun selectCategoryFilter(category: EventCategory?) {
        selectionState.update { it.copy(categoryFilter = category) }
    }

    fun toggleFavoritesOnlyFilter() {
        selectionState.update { it.copy(favoritesOnlyFilter = !it.favoritesOnlyFilter) }
    }

    fun toggleEventAlarm(event: SpecialDayEvent, enabled: Boolean) {
        viewModelScope.launch {
            repository.setAlarmEnabled(event, enabled)
        }
    }

    fun toggleEventFavorite(event: SpecialDayEvent) {
        viewModelScope.launch {
            repository.setEventFavorite(event.id, !event.isFavorite)
        }
    }

    fun toggleBuiltInSelected(event: SpecialDayEvent, selected: Boolean) {
        viewModelScope.launch {
            repository.setBuiltInSelected(event, selected)
        }
    }

    fun saveEventWithReminders(
        event: SpecialDayEvent,
        pendingReminders: List<SpecialDayReminder>,
        deletedReminderIds: List<Long>,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val savedId = repository.saveEvent(event)
            deletedReminderIds.forEach { id ->
                if (id > 0L) repository.deleteReminder(id)
            }
            pendingReminders.forEach { reminder ->
                repository.saveReminder(reminder.copy(specialDayId = savedId))
            }
            onSaved()
        }
    }

    fun deleteEvent(eventId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteEvent(eventId)
            onDeleted()
        }
    }

    fun saveCustomAlarm(alarm: CustomAlarm, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCustomAlarm(alarm)
            onSaved()
        }
    }

    fun deleteCustomAlarm(alarmId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCustomAlarm(alarmId)
            onDeleted()
        }
    }

    fun toggleCustomAlarm(alarm: CustomAlarm, enabled: Boolean) {
        viewModelScope.launch {
            repository.setCustomAlarmEnabled(alarm, enabled)
        }
    }

    fun toggleReminder(reminder: SpecialDayReminder, enabled: Boolean) {
        viewModelScope.launch {
            repository.setReminderEnabled(reminder, enabled)
        }
    }

    fun savePerson(person: PersonProfile, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.savePerson(person)
            onSaved(savedId)
        }
    }

    fun deletePerson(personId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deletePerson(personId)
            onDeleted()
        }
    }

    fun togglePersonFavorite(person: PersonProfile) {
        viewModelScope.launch {
            repository.setPersonFavorite(person.id, !person.isFavorite)
        }
    }

    fun saveNote(note: MemoryNote, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveNote(note)
            onSaved()
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }

    class Factory(
        private val repository: SpecialDayRepository,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DayBellViewModel(repository, preferencesManager) as T
        }
    }
}
