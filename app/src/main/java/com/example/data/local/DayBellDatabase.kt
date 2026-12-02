package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CustomAlarm
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder

@Database(
    entities = [
        SpecialDayEvent::class,
        CustomAlarm::class,
        SpecialDayReminder::class,
        PersonProfile::class,
        MemoryNote::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DayBellDatabase : RoomDatabase() {
    abstract fun specialDayDao(): SpecialDayDao
    abstract fun customAlarmDao(): CustomAlarmDao
    abstract fun specialDayReminderDao(): SpecialDayReminderDao
    abstract fun personProfileDao(): PersonProfileDao
    abstract fun memoryNoteDao(): MemoryNoteDao

    suspend fun ensureBuiltInSeeded() {
        val dao = specialDayDao()
        if (dao.countBuiltInEvents() == 0) {
            dao.insertAll(BuiltInSpecialDays.defaults())
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: DayBellDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE special_days ADD COLUMN alarmMode TEXT NOT NULL DEFAULT 'BUILT_IN_ALARM'")
                db.execSQL("ALTER TABLE special_days ADD COLUMN builtInSound TEXT NOT NULL DEFAULT 'MORNING_BELL'")
                db.execSQL("ALTER TABLE special_days ADD COLUMN customAudioUri TEXT")
                db.execSQL("ALTER TABLE special_days ADD COLUMN customAudioName TEXT")
                db.execSQL("ALTER TABLE special_days ADD COLUMN videoUri TEXT")
                db.execSQL("ALTER TABLE special_days ADD COLUMN videoName TEXT")
                db.execSQL("ALTER TABLE special_days ADD COLUMN videoAudioEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE special_days ADD COLUMN bgMusicSourceType TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE special_days ADD COLUMN builtInMusic TEXT NOT NULL DEFAULT 'WARM_CELEBRATION'")
                db.execSQL("ALTER TABLE special_days ADD COLUMN bgMusicUri TEXT")
                db.execSQL("ALTER TABLE special_days ADD COLUMN bgMusicName TEXT")
                db.execSQL("ALTER TABLE special_days ADD COLUMN snoozeMinutes INTEGER NOT NULL DEFAULT 10")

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
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS people_profiles (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        uuid TEXT NOT NULL,
                        name TEXT NOT NULL,
                        relationshipPreset TEXT NOT NULL,
                        customRelationship TEXT NOT NULL,
                        photoPath TEXT,
                        isFavorite INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "ALTER TABLE special_days ADD COLUMN personId INTEGER REFERENCES people_profiles(id) ON DELETE SET NULL"
                )
                db.execSQL(
                    "ALTER TABLE special_days ADD COLUMN customCategoryName TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE special_days ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE special_days ADD COLUMN uuid TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_special_days_personId ON special_days(personId)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS memory_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        uuid TEXT NOT NULL,
                        personId INTEGER,
                        specialDayId INTEGER,
                        content TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(personId) REFERENCES people_profiles(id) ON DELETE CASCADE,
                        FOREIGN KEY(specialDayId) REFERENCES special_days(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_memory_notes_personId ON memory_notes(personId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_memory_notes_specialDayId ON memory_notes(specialDayId)"
                )
            }
        }

        fun getInstance(context: Context): DayBellDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DayBellDatabase::class.java,
                    "daybell_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
