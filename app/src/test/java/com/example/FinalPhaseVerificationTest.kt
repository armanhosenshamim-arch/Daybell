package com.example

import android.app.AlarmManager
import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AlarmScheduler
import com.example.data.backup.DayBellBackupManager
import com.example.data.backup.ImportBackupResult
import com.example.data.local.BuiltInSpecialDays
import com.example.data.local.DayBellDatabase
import com.example.data.local.LocalPhotoStorage
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.model.AlarmRepeatType
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.CustomAlarm
import com.example.data.model.EventCategory
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.RelationshipPreset
import com.example.data.model.RepeatRule
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.data.model.ThemeMode
import com.example.data.repository.LocalSpecialDayRepository
import com.example.domain.DayDate
import com.example.localization.AppStrings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FinalPhaseVerificationTest {

    private lateinit var context: Context
    private lateinit var db: DayBellDatabase
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var repository: LocalSpecialDayRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DayBellDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        alarmScheduler = AlarmScheduler(context)
        repository = LocalSpecialDayRepository(
            dao = db.specialDayDao(),
            customAlarmDao = db.customAlarmDao(),
            reminderDao = db.specialDayReminderDao(),
            personDao = db.personProfileDao(),
            noteDao = db.memoryNoteDao(),
            alarmScheduler = alarmScheduler,
            clearAllPhotos = { LocalPhotoStorage.clearAllPhotos(context) },
            isMediaUriReadable = { uri -> uri == "content://valid/media.mp4" },
            runInTransaction = { block -> db.withTransaction { block() } }
        )
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `daysUntil is accurate across leap years, month lengths, year boundary, and DST transitions`() {
        // Leap year vs non-leap year February
        assertEquals(29, DayDate(2024, 2, 1).daysUntil(DayDate(2024, 3, 1)))
        assertEquals(28, DayDate(2025, 2, 1).daysUntil(DayDate(2025, 3, 1)))
        assertEquals(1, DayDate(2024, 2, 29).daysUntil(DayDate(2024, 3, 1)))

        // Year boundary
        assertEquals(1, DayDate(2026, 12, 31).daysUntil(DayDate(2027, 1, 1)))
        assertEquals(365, DayDate(2026, 1, 1).daysUntil(DayDate(2027, 1, 1)))
        assertEquals(366, DayDate(2024, 1, 1).daysUntil(DayDate(2025, 1, 1)))

        // DST transitions in America/New_York (spring-forward 23h day & fall-back 25h day)
        val originalTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            assertEquals(1, DayDate(2026, 3, 8).daysUntil(DayDate(2026, 3, 9)))
            assertEquals(2, DayDate(2026, 3, 7).daysUntil(DayDate(2026, 3, 9)))
            assertEquals(1, DayDate(2026, 11, 1).daysUntil(DayDate(2026, 11, 2)))
            assertEquals(2, DayDate(2026, 10, 31).daysUntil(DayDate(2026, 11, 2)))
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun `missed one-time custom alarm is disabled gracefully while repeating alarms schedule once for next valid time`() = runBlocking {
        val pastCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -2) }
        val missedOnceId = repository.saveCustomAlarm(
            CustomAlarm(
                name = "Missed Once",
                year = pastCal.get(Calendar.YEAR),
                month = pastCal.get(Calendar.MONTH) + 1,
                dayOfMonth = pastCal.get(Calendar.DAY_OF_MONTH),
                hour = 6,
                minute = 0,
                repeatType = AlarmRepeatType.ONCE,
                isEnabled = true
            )
        )

        val futureCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 5) }
        repository.saveCustomAlarm(
            CustomAlarm(
                name = "Daily Wake",
                year = pastCal.get(Calendar.YEAR),
                month = pastCal.get(Calendar.MONTH) + 1,
                dayOfMonth = pastCal.get(Calendar.DAY_OF_MONTH),
                hour = 7,
                minute = 30,
                repeatType = AlarmRepeatType.EVERY_DAY,
                isEnabled = true
            )
        )
        repository.saveEvent(
            SpecialDayEvent(
                title = "Yearly Birthday",
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                year = futureCal.get(Calendar.YEAR),
                repeatRule = RepeatRule.YEARLY,
                isAlarmEnabled = true,
                alarmMode = SpecialDayAlarmMode.BUILT_IN_ALARM
            )
        )

        val summary = repository.syncAllAlarms()
        val storedMissed = repository.getCustomAlarmById(missedOnceId)
        assertNotNull(storedMissed)
        assertFalse(storedMissed!!.isEnabled)

        // Only Daily Wake + Yearly Birthday should be scheduled (no duplicate alarms)
        assertEquals(2, summary.scheduledCount)
        val shadowAlarmManager = Shadows.shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
        assertEquals(2, shadowAlarmManager.scheduledAlarms.size)
    }

    @Test
    fun `backup export and import restores records, remaps relations, preserves built-ins, and counts unavailable media`() = runBlocking {
        // Seed built-ins initially
        db.specialDayDao().insertAll(BuiltInSpecialDays.defaults())

        val photoDir = File(context.filesDir, "person_photos").apply { mkdirs() }
        val existingPhoto = File(photoDir, "existing_afra.jpg").apply { writeText("photo") }

        val personId = repository.savePerson(
            PersonProfile(
                name = "Afra",
                relationshipPreset = RelationshipPreset.PARTNER,
                photoPath = existingPhoto.absolutePath,
                isFavorite = true
            )
        )
        val missingPhotoPersonId = repository.savePerson(
            PersonProfile(
                name = "Friend Missing Photo",
                relationshipPreset = RelationshipPreset.FRIEND,
                photoPath = File(photoDir, "deleted_photo.jpg").absolutePath
            )
        )

        val futureCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 14) }
        val eventId = repository.saveEvent(
            SpecialDayEvent(
                title = "Afra's Birthday",
                description = "My special person",
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                year = futureCal.get(Calendar.YEAR),
                category = EventCategory.BIRTHDAY,
                personId = personId,
                isAlarmEnabled = true,
                alarmMode = SpecialDayAlarmMode.VIDEO_ALARM,
                videoUri = "content://missing/video.mp4",
                videoName = "missing_vid.mp4",
                isFavorite = true
            )
        )
        repository.saveReminder(
            SpecialDayReminder(
                specialDayId = eventId,
                daysBefore = 3,
                hour = 9,
                minute = 15,
                isEnabled = true
            )
        )
        repository.saveCustomAlarm(
            CustomAlarm(
                name = "Workout",
                year = futureCal.get(Calendar.YEAR),
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                hour = 6,
                minute = 45,
                repeatType = AlarmRepeatType.EVERY_DAY,
                soundSourceType = SoundSourceType.CUSTOM_AUDIO,
                customAudioUri = "content://valid/media.mp4",
                isEnabled = true
            )
        )
        repository.saveNote(
            MemoryNote(
                personId = personId,
                specialDayId = eventId,
                content = "Buy white flowers"
            )
        )

        val exportedPrefs = UserPreferences(
            language = AppLanguage.BANGLA,
            themeMode = ThemeMode.DARK,
            alarmCallMode = true,
            snoozeMinutes = 15,
            defaultBuiltInSound = BuiltInSound.GENTLE_WAKE_UP,
            defaultBuiltInMusic = BuiltInMusic.PEACEFUL_SUNRISE,
            hasCompletedOnboarding = true
        )
        val exportedJson = repository.exportBackupJson(exportedPrefs)
        assertTrue(DayBellBackupManager.parseFromJson(exportedJson) != null)

        // Wipe database completely before importing into fresh state
        db.memoryNoteDao().deleteAllNotes()
        db.specialDayReminderDao().deleteAllReminders()
        db.specialDayDao().deleteAllEvents()
        db.customAlarmDao().deleteAllAlarms()
        db.personProfileDao().deleteAllPeople()

        var restoredPrefsCaptured: UserPreferences? = null
        val importResult = repository.importBackupJson(exportedJson) { prefs ->
            restoredPrefsCaptured = prefs
        }

        assertTrue(importResult is ImportBackupResult.Success)
        val success = importResult as ImportBackupResult.Success
        assertEquals(2, success.peopleCount)
        assertEquals(1, success.eventsCount)
        assertEquals(1, success.remindersCount)
        assertEquals(1, success.alarmsCount)
        assertEquals(1, success.notesCount)
        // 1 missing person photo + 1 unreadable video URI = 2 unavailable media items; valid custom audio is readable
        assertEquals(2, success.unavailableMediaCount)

        assertEquals(AppLanguage.BANGLA, restoredPrefsCaptured?.language)
        assertEquals(ThemeMode.DARK, restoredPrefsCaptured?.themeMode)
        assertEquals(15, restoredPrefsCaptured?.snoozeMinutes)

        val restoredPeople = db.personProfileDao().getAllPeopleSync()
        val restoredAfra = restoredPeople.first { it.name == "Afra" }
        val restoredFriend = restoredPeople.first { it.name == "Friend Missing Photo" }
        assertNotNull(restoredAfra.photoPath)
        assertEquals(null, restoredFriend.photoPath)

        val restoredEvents = db.specialDayDao().getAllEventsSync()
        // Built-in defaults must stay present without duplicates
        assertEquals(BuiltInSpecialDays.defaults().size + 1, restoredEvents.size)
        val restoredBirthday = restoredEvents.first { it.title == "Afra's Birthday" }
        assertEquals(restoredAfra.id, restoredBirthday.personId)

        val restoredReminders = db.specialDayReminderDao().getRemindersForEventSync(restoredBirthday.id)
        assertEquals(1, restoredReminders.size)
        assertEquals(3, restoredReminders.first().daysBefore)

        val restoredNotes = db.memoryNoteDao().getAllNotesSync()
        assertEquals(1, restoredNotes.size)
        assertEquals(restoredAfra.id, restoredNotes.first().personId)
        assertEquals(restoredBirthday.id, restoredNotes.first().specialDayId)
        assertEquals("Buy white flowers", restoredNotes.first().content)
        assertTrue(missingPhotoPersonId > 0L)
    }

    @Test
    fun `invalid or corrupt JSON backup is rejected cleanly`() = runBlocking {
        val prefs = PreferencesManager(context)
        val invalid1 = repository.importBackupJson("{not valid json") { }
        val invalid2 = repository.importBackupJson("""{"app":"OtherApp","schemaVersion":1}""") { }
        val invalid3 = repository.importBackupJson("""{"app":"DayBell","schemaVersion":999}""") { }

        assertEquals(ImportBackupResult.InvalidFile, invalid1)
        assertEquals(ImportBackupResult.InvalidFile, invalid2)
        assertEquals(ImportBackupResult.InvalidFile, invalid3)
        assertNotNull(prefs)
    }

    @Test
    fun `resetAllAppData clears user records, deletes photos, cancels alarms, and restores clean defaults`() = runBlocking {
        val photoDir = File(context.filesDir, "person_photos").apply { mkdirs() }
        val savedPhoto = File(photoDir, "reset_test.jpg").apply { writeText("img") }

        val personId = repository.savePerson(PersonProfile(name = "Test", photoPath = savedPhoto.absolutePath))
        val futureCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 3) }
        val eventId = repository.saveEvent(
            SpecialDayEvent(
                title = "Event",
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                year = futureCal.get(Calendar.YEAR),
                personId = personId,
                isAlarmEnabled = true
            )
        )
        repository.saveCustomAlarm(
            CustomAlarm(
                name = "Alarm",
                year = futureCal.get(Calendar.YEAR),
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                hour = 8,
                minute = 0,
                isEnabled = true
            )
        )
        repository.saveNote(MemoryNote(personId = personId, specialDayId = eventId, content = "Note"))

        val prefsManager = PreferencesManager(context)
        prefsManager.setLanguage(AppLanguage.BANGLA)
        prefsManager.setThemeMode(ThemeMode.DARK)
        prefsManager.setOnboardingCompleted(true)

        repository.resetAllAppData {
            prefsManager.resetToDefaults(keepOnboardingCompleted = true)
        }

        assertTrue(db.personProfileDao().getAllPeopleSync().isEmpty())
        assertTrue(db.customAlarmDao().getAllAlarmsSync().isEmpty())
        assertTrue(db.memoryNoteDao().getAllNotesSync().isEmpty())
        assertTrue(db.specialDayReminderDao().getAllRemindersSync().isEmpty())

        val eventsAfterReset = db.specialDayDao().getAllEventsSync()
        assertEquals(BuiltInSpecialDays.defaults().size, eventsAfterReset.size)
        assertTrue(eventsAfterReset.all { it.isBuiltIn && !it.isBuiltInActive })
        assertFalse(savedPhoto.exists())

        val shadowAlarmManager = Shadows.shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
        assertEquals(0, shadowAlarmManager.scheduledAlarms.size)

        val prefsAfterReset = prefsManager.preferencesFlow.first()
        assertEquals(AppLanguage.ENGLISH, prefsAfterReset.language)
        assertEquals(ThemeMode.SYSTEM, prefsAfterReset.themeMode)
        assertTrue(prefsAfterReset.hasCompletedOnboarding)
    }

    @Test
    fun `onboarding completion flag defaults to false and persists`() = runBlocking {
        val prefsManager = PreferencesManager(context)
        prefsManager.resetToDefaults(keepOnboardingCompleted = false)
        assertFalse(prefsManager.preferencesFlow.first().hasCompletedOnboarding)

        prefsManager.setOnboardingCompleted(true)
        assertTrue(prefsManager.preferencesFlow.first().hasCompletedOnboarding)
    }

    @Test
    fun `EN and BN Final Phase strings are complete and properly localized`() {
        val en = AppStrings.forLanguage(AppLanguage.ENGLISH)
        val bn = AppStrings.forLanguage(AppLanguage.BANGLA)

        val bnFinalStrings = listOf(
            bn.noPeopleSubtitle,
            bn.noAlarmsSubtitle,
            bn.noSpecialDaysYet,
            bn.noSpecialDaysSubtitle,
            bn.genericErrorNotice,
            bn.onboardingNext,
            bn.onboardingSkip,
            bn.onboardingStart,
            bn.onboardingLangTitle,
            bn.onboardingNotifTitle,
            bn.onboardingAlarmTitle,
            bn.onboardingReadyTitle,
            bn.alarmSectionTitle,
            bn.videoAlarmSectionTitle,
            bn.backupSectionTitle,
            bn.exportBackupButton,
            bn.importBackupButton,
            bn.resetAppDataButton,
            bn.privacyButtonTitle,
            bn.privacyDialogTitle,
            bn.privacyPointLocalTitle,
            bn.privacyPointMediaTitle,
            bn.privacyPointPermsTitle,
            bn.closeButton
        )
        bnFinalStrings.forEach { value ->
            assertTrue("Expected non-blank Bangla string", value.isNotBlank())
        }

        // Verify Bangla UI strings don't fall back to raw English section titles
        assertFalse(bn.navSettings.equals("Settings", ignoreCase = true))
        assertFalse(bn.backupSectionTitle.contains("Backup", ignoreCase = true))
        assertFalse(bn.privacyButtonTitle.contains("Privacy", ignoreCase = true))
        assertTrue(en.backupSectionTitle.isNotBlank())
    }
}
