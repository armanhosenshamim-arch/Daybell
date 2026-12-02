package com.example

import android.app.AlarmManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AlarmMediaManager
import com.example.alarm.AlarmScheduler
import com.example.alarm.AlarmTriggerKind
import com.example.data.local.DayBellDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AlarmRepeatType
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.CustomAlarm
import com.example.data.model.EventCategory
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.RepeatRule
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.data.model.ThemeMode
import com.example.data.repository.LocalSpecialDayRepository
import com.example.domain.DateCalculator
import com.example.domain.DayDate
import com.example.localization.AppStrings
import com.example.ui.DayBellUiState
import com.example.ui.UpcomingEventEntry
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
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase5ReliabilityTest {

    private lateinit var context: Context
    private lateinit var db: DayBellDatabase
    private lateinit var alarmScheduler: AlarmScheduler

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DayBellDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        alarmScheduler = AlarmScheduler(context)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `theme mode and Phase 5 alarm and video defaults persist in PreferencesManager`() = runBlocking {
        val prefsManager = PreferencesManager(context)
        prefsManager.setThemeMode(ThemeMode.DARK)
        prefsManager.setFullScreenAlarmEnabled(false)
        prefsManager.setDefaultBuiltInSound(BuiltInSound.STRONG_ALARM)
        prefsManager.setDefaultVideoAudioEnabled(false)
        prefsManager.setDefaultBgMusicSourceType(SoundSourceType.BUILT_IN)
        prefsManager.setDefaultBuiltInMusic(BuiltInMusic.PEACEFUL_SUNRISE)

        val stored = prefsManager.preferencesFlow.first()
        assertEquals(ThemeMode.DARK, stored.themeMode)
        assertFalse(stored.fullScreenAlarmEnabled)
        assertEquals(BuiltInSound.STRONG_ALARM, stored.defaultBuiltInSound)
        assertFalse(stored.defaultVideoAudioEnabled)
        assertEquals(SoundSourceType.BUILT_IN, stored.defaultBgMusicSourceType)
        assertEquals(BuiltInMusic.PEACEFUL_SUNRISE, stored.defaultBuiltInMusic)

        // Restore System Default
        prefsManager.setThemeMode(ThemeMode.SYSTEM)
        assertEquals(ThemeMode.SYSTEM, prefsManager.preferencesFlow.first().themeMode)
    }

    @Test
    fun `DateCalculator clamps out-of-range dates safely and skips current minute on repeating rollover`() {
        val leapEnd = DayDate(2025, 2, 31)
        assertTrue(leapEnd.toEpochMillis(25, 99) > 0L)
        val shifted = leapEnd.plusDays(1)
        assertEquals(DayDate(2025, 3, 1), shifted)

        // Every-day alarm scheduled at the current minute should roll forward by 1 day when +61s rollover is used
        val cal = Calendar.getInstance()
        val nowHour = cal.get(Calendar.HOUR_OF_DAY)
        val nowMinute = cal.get(Calendar.MINUTE)
        val nowMillis = cal.timeInMillis

        val dailyAlarm = CustomAlarm(
            id = 42L,
            name = "Morning",
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            hour = nowHour,
            minute = nowMinute,
            repeatType = AlarmRepeatType.EVERY_DAY,
            isEnabled = true
        )

        val nextMillis = DateCalculator.nextCustomAlarmMillis(dailyAlarm, nowMillis + 61_000L)
        assertNotNull(nextMillis)
        assertTrue(nextMillis!! > nowMillis + 61_000L)
    }

    @Test
    fun `request codes remain distinct across events, advance reminders, extra reminders, custom alarms, and snooze`() {
        val seen = mutableSetOf<Int>()
        for (id in 1L..50L) {
            assertTrue(seen.add(AlarmScheduler.eventMainRequestCode(id)))
            assertTrue(seen.add(AlarmScheduler.eventAdvanceRequestCode(id)))
            assertTrue(seen.add(AlarmScheduler.reminderRequestCode(id)))
            assertTrue(seen.add(AlarmScheduler.customAlarmRequestCode(id)))
            for (kind in AlarmTriggerKind.entries) {
                assertTrue(seen.add(AlarmScheduler.snoozeRequestCode(kind, id)))
            }
        }
        assertEquals(50 * (4 + AlarmTriggerKind.entries.size), seen.size)
    }

    @Test
    fun `syncAllAlarms schedules active special days, reminders, and custom alarms cleanly`() = runBlocking {
        val repository = LocalSpecialDayRepository(
            dao = db.specialDayDao(),
            customAlarmDao = db.customAlarmDao(),
            reminderDao = db.specialDayReminderDao(),
            personDao = db.personProfileDao(),
            noteDao = db.memoryNoteDao(),
            alarmScheduler = alarmScheduler
        )

        val futureCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 10) }
        val eventId = db.specialDayDao().insertEvent(
            SpecialDayEvent(
                title = "Birthday",
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                year = futureCal.get(Calendar.YEAR),
                repeatRule = RepeatRule.YEARLY,
                isAlarmEnabled = true,
                alarmMode = SpecialDayAlarmMode.VIDEO_ALARM,
                videoUri = "content://media/video/1"
            )
        )
        db.specialDayReminderDao().insertReminder(
            SpecialDayReminder(
                specialDayId = eventId,
                daysBefore = 3,
                hour = 9,
                minute = 0,
                isEnabled = true
            )
        )
        db.customAlarmDao().insertAlarm(
            CustomAlarm(
                name = "Wake Up",
                year = futureCal.get(Calendar.YEAR),
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                hour = 7,
                minute = 0,
                repeatType = AlarmRepeatType.EVERY_DAY,
                isEnabled = true
            )
        )
        db.customAlarmDao().insertAlarm(
            CustomAlarm(
                name = "Disabled",
                year = futureCal.get(Calendar.YEAR),
                month = futureCal.get(Calendar.MONTH) + 1,
                dayOfMonth = futureCal.get(Calendar.DAY_OF_MONTH),
                hour = 8,
                minute = 0,
                repeatType = AlarmRepeatType.ONCE,
                isEnabled = false
            )
        )

        val summary = repository.syncAllAlarms()
        assertEquals(3, summary.scheduledCount)
        assertEquals(0, summary.failedCount)

        val shadowAlarmManager = Shadows.shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
        assertEquals(3, shadowAlarmManager.scheduledAlarms.size)
    }

    @Test
    fun `isMediaUriReadable handles empty, invalid, and missing URIs gracefully`() {
        assertFalse(AlarmMediaManager.isMediaUriReadable(context, null))
        assertFalse(AlarmMediaManager.isMediaUriReadable(context, ""))
        assertFalse(AlarmMediaManager.isMediaUriReadable(context, "file:///nonexistent/daybell/missing_media.mp4"))
        assertFalse(AlarmMediaManager.isMediaUriReadable(context, "content://com.invalid.provider/video/999"))
    }

    @Test
    fun `DayBellUiState O(1) lookup maps and EN-BN Phase 5 strings work accurately`() {
        val person = PersonProfile(id = 1L, name = "Afra", isFavorite = true)
        val todayEvent = SpecialDayEvent(
            id = 10L,
            title = "Today Event",
            month = 12,
            dayOfMonth = 1,
            year = 2026,
            personId = 1L,
            category = EventCategory.BIRTHDAY
        )
        val futureEvent = SpecialDayEvent(
            id = 11L,
            title = "Anniversary",
            month = 12,
            dayOfMonth = 13,
            year = 2026,
            personId = 1L,
            category = EventCategory.ANNIVERSARY
        )
        val note = MemoryNote(id = 5L, personId = 1L, specialDayId = 11L, content = "Gift idea")
        val reminder = SpecialDayReminder(id = 7L, specialDayId = 11L, daysBefore = 2, hour = 9, minute = 0)

        val state = DayBellUiState(
            people = listOf(person),
            peopleById = mapOf(1L to person),
            eventsByPersonId = mapOf(1L to listOf(todayEvent, futureEvent)),
            notesByPersonId = mapOf(1L to listOf(note)),
            notesByEventId = mapOf(11L to listOf(note)),
            remindersByEventId = mapOf(11L to listOf(reminder)),
            upcomingEntries = listOf(
                UpcomingEventEntry(todayEvent, 0),
                UpcomingEventEntry(futureEvent, 12)
            ),
            activeAlarmCount = 4
        )

        assertEquals(person, state.personById(1L))
        assertEquals(2, state.eventsForPerson(1L).size)
        assertEquals(1, state.notesForPerson(1L).size)
        assertEquals(1, state.notesForEvent(11L).size)
        assertEquals(1, state.remindersForEvent(11L).size)
        assertEquals(futureEvent, state.nextUpcomingSpecialDay?.event)
        assertEquals(4, state.activeAlarmCount)

        val en = AppStrings.forLanguage(AppLanguage.ENGLISH)
        val bn = AppStrings.forLanguage(AppLanguage.BANGLA)
        assertEquals("12 days remaining", en.formatDaysRemaining(12))
        assertEquals("১২ দিন বাকি", bn.formatDaysRemaining(12))
        assertEquals("Light Mode", en.themeModeLabel(ThemeMode.LIGHT))
        assertEquals("ডার্ক মোড", bn.themeModeLabel(ThemeMode.DARK))
    }
}
