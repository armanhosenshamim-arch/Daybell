package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DayBellDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.EventCategory
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.RelationshipPreset
import com.example.data.model.SpecialDayEvent
import com.example.domain.SearchMatcher
import com.example.localization.AppStrings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase4LogicTest {

    private lateinit var context: Context
    private lateinit var db: DayBellDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DayBellDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `person profile supports multiple special days and unlimited notes while preserving events on person delete`() = runBlocking {
        val personId = db.personProfileDao().insertPerson(
            PersonProfile(
                name = "Afra",
                relationshipPreset = RelationshipPreset.CUSTOM,
                customRelationship = "My Best Person ❤️",
                isFavorite = true
            )
        )

        val birthdayId = db.specialDayDao().insertEvent(
            SpecialDayEvent(
                title = "Afra's Birthday",
                month = 12,
                dayOfMonth = 15,
                year = 2026,
                category = EventCategory.BIRTHDAY,
                personId = personId,
                isFavorite = true
            )
        )
        val firstMetId = db.specialDayDao().insertEvent(
            SpecialDayEvent(
                title = "First Meeting",
                month = 3,
                dayOfMonth = 10,
                year = 2026,
                category = EventCategory.CUSTOM,
                customCategoryName = "Memory",
                personId = personId
            )
        )

        db.memoryNoteDao().insertNote(MemoryNote(personId = personId, content = "Loves lavender flowers"))
        db.memoryNoteDao().insertNote(MemoryNote(personId = personId, specialDayId = birthdayId, content = "Get handwritten card"))

        val linkedEvents = db.specialDayDao().getEventsForPersonSync(personId)
        assertEquals(2, linkedEvents.size)

        val allNotes = db.memoryNoteDao().observeAllNotes().first()
        assertEquals(2, allNotes.size)

        // Deleting person cascades MemoryNotes with personId, but sets SpecialDayEvent.personId to NULL
        db.personProfileDao().deletePersonById(personId)

        val remainingBirthday = db.specialDayDao().getEventById(birthdayId)
        val remainingFirstMet = db.specialDayDao().getEventById(firstMetId)
        assertNotNull(remainingBirthday)
        assertNotNull(remainingFirstMet)
        assertNull(remainingBirthday!!.personId)
        assertEquals(0, db.memoryNoteDao().observeAllNotes().first().size)
    }

    @Test
    fun `global search matches person name, relationship, notes, custom category, and dates in EN and BN`() {
        val person = PersonProfile(
            id = 7L,
            name = "Afra",
            relationshipPreset = RelationshipPreset.PARTNER,
            isFavorite = true
        )
        val event = SpecialDayEvent(
            id = 21L,
            title = "Anniversary",
            description = "Our special trip",
            month = 7,
            dayOfMonth = 20,
            year = 2026,
            category = EventCategory.CUSTOM,
            customCategoryName = "Milestone",
            personId = 7L
        )
        val note = MemoryNote(
            id = 5L,
            personId = 7L,
            specialDayId = 21L,
            content = "Dinner by the lake"
        )

        assertTrue(SearchMatcher.matchesEvent(event, "Afra", person, listOf(note)))
        assertTrue(SearchMatcher.matchesEvent(event, "সঙ্গী", person, listOf(note)))
        assertTrue(SearchMatcher.matchesEvent(event, "lake", person, listOf(note)))
        assertTrue(SearchMatcher.matchesEvent(event, "Milestone", person, listOf(note)))
        assertTrue(SearchMatcher.matchesEvent(event, "20 Jul", person, listOf(note)))
        assertTrue(SearchMatcher.matchesEvent(event, "জুলাই", person, listOf(note)))
        assertFalse(SearchMatcher.matchesEvent(event, "Graduation", person, listOf(note)))

        assertTrue(SearchMatcher.matchesPerson(person, "Milestone", listOf(event), listOf(note)))
        assertTrue(SearchMatcher.matchesPerson(person, "lake", listOf(event), listOf(note)))
    }

    @Test
    fun `upcoming bucket labels format correctly in English and Bangla`() {
        val en = AppStrings.forLanguage(AppLanguage.ENGLISH)
        val bn = AppStrings.forLanguage(AppLanguage.BANGLA)

        assertEquals("Today", en.formatUpcomingBucket(0))
        assertEquals("Tomorrow", en.formatUpcomingBucket(1))
        assertEquals("In 5 Days", en.formatUpcomingBucket(5))

        assertEquals("আজ", bn.formatUpcomingBucket(0))
        assertEquals("আগামীকাল", bn.formatUpcomingBucket(1))
        assertEquals("৫ দিন পর", bn.formatUpcomingBucket(5))
    }

    @Test
    fun `migration 2 to 3 preserves existing special_days rows cleanly`() {
        val dbName = "migration_test_v2_v3"
        context.deleteDatabase(dbName)

        val callback = object : SupportSQLiteOpenHelper.Callback(2) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS special_days (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        builtInKey TEXT,
                        title TEXT NOT NULL,
                        titleBn TEXT NOT NULL,
                        description TEXT NOT NULL,
                        descriptionBn TEXT NOT NULL,
                        month INTEGER NOT NULL,
                        dayOfMonth INTEGER NOT NULL,
                        year INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        alarmHour INTEGER NOT NULL,
                        alarmMinute INTEGER NOT NULL,
                        isAlarmEnabled INTEGER NOT NULL,
                        isBuiltInActive INTEGER NOT NULL,
                        repeatRule TEXT NOT NULL,
                        customRepeatDays INTEGER NOT NULL,
                        advanceReminder TEXT NOT NULL,
                        customAdvanceDays INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        alarmMode TEXT NOT NULL,
                        builtInSound TEXT NOT NULL,
                        customAudioUri TEXT,
                        customAudioName TEXT,
                        videoUri TEXT,
                        videoName TEXT,
                        videoAudioEnabled INTEGER NOT NULL,
                        bgMusicSourceType TEXT NOT NULL,
                        builtInMusic TEXT NOT NULL,
                        bgMusicUri TEXT,
                        bgMusicName TEXT,
                        snoozeMinutes INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_alarms (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        year INTEGER NOT NULL,
                        month INTEGER NOT NULL,
                        dayOfMonth INTEGER NOT NULL,
                        hour INTEGER NOT NULL,
                        minute INTEGER NOT NULL,
                        repeatType TEXT NOT NULL,
                        selectedWeekdaysCsv TEXT NOT NULL,
                        isEnabled INTEGER NOT NULL,
                        snoozeMinutes INTEGER NOT NULL,
                        soundSourceType TEXT NOT NULL,
                        builtInSound TEXT NOT NULL,
                        customAudioUri TEXT,
                        customAudioName TEXT,
                        isVideoAlarm INTEGER NOT NULL,
                        videoUri TEXT,
                        videoName TEXT,
                        videoAudioEnabled INTEGER NOT NULL,
                        bgMusicSourceType TEXT NOT NULL,
                        builtInMusic TEXT NOT NULL,
                        bgMusicUri TEXT,
                        bgMusicName TEXT,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS special_day_reminders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        specialDayId INTEGER NOT NULL,
                        label TEXT NOT NULL,
                        daysBefore INTEGER NOT NULL,
                        hour INTEGER NOT NULL,
                        minute INTEGER NOT NULL,
                        isEnabled INTEGER NOT NULL,
                        alarmMode TEXT NOT NULL,
                        builtInSound TEXT NOT NULL,
                        customAudioUri TEXT,
                        customAudioName TEXT,
                        videoUri TEXT,
                        videoName TEXT,
                        videoAudioEnabled INTEGER NOT NULL,
                        bgMusicSourceType TEXT NOT NULL,
                        builtInMusic TEXT NOT NULL,
                        bgMusicUri TEXT,
                        bgMusicName TEXT,
                        snoozeMinutes INTEGER NOT NULL,
                        FOREIGN KEY(specialDayId) REFERENCES special_days(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_special_day_reminders_specialDayId ON special_day_reminders(specialDayId)"
                )
                db.execSQL(
                    """
                    INSERT INTO special_days (
                        title, titleBn, description, descriptionBn, month, dayOfMonth, year, category,
                        alarmHour, alarmMinute, isAlarmEnabled, isBuiltInActive, repeatRule, customRepeatDays,
                        advanceReminder, customAdvanceDays, createdAt, alarmMode, builtInSound,
                        videoAudioEnabled, bgMusicSourceType, builtInMusic, snoozeMinutes
                    ) VALUES (
                        'Legacy Birthday', '', 'Old note', '', 12, 15, 2025, 'BIRTHDAY',
                        8, 0, 1, 1, 'YEARLY', 30, 'NONE', 2, 1000, 'BUILT_IN_ALARM', 'MORNING_BELL',
                        1, 'NONE', 'WARM_CELEBRATION', 10
                    )
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(callback)
                .build()
        )
        helper.writableDatabase.close()

        val migratedDb = Room.databaseBuilder(context, DayBellDatabase::class.java, dbName)
            .addMigrations(DayBellDatabase.MIGRATION_1_2, DayBellDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        runBlocking {
            val events = migratedDb.specialDayDao().getAllEventsSync()
            assertEquals(1, events.size)
            assertEquals("Legacy Birthday", events.first().title)
            assertNull(events.first().personId)
            assertFalse(events.first().isFavorite)
        }
        migratedDb.close()
        context.deleteDatabase(dbName)
    }
}
