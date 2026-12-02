package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "special_days",
    foreignKeys = [
        ForeignKey(
            entity = PersonProfile::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("personId")]
)
data class SpecialDayEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val builtInKey: String? = null,
    val title: String,
    val titleBn: String = "",
    val description: String = "",
    val descriptionBn: String = "",
    val month: Int, // 1..12
    val dayOfMonth: Int, // 1..31
    val year: Int,
    val category: EventCategory = EventCategory.PERSONAL,
    val alarmHour: Int = 8,
    val alarmMinute: Int = 0,
    val isAlarmEnabled: Boolean = true,
    val isBuiltInActive: Boolean = true,
    val repeatRule: RepeatRule = RepeatRule.YEARLY,
    val customRepeatDays: Int = 30,
    val advanceReminder: AdvanceReminder = AdvanceReminder.NONE,
    val customAdvanceDays: Int = 2,
    val createdAt: Long = System.currentTimeMillis(),
    // Phase 2 Special Day -> Smart/Video Alarm integration
    val alarmMode: SpecialDayAlarmMode = SpecialDayAlarmMode.BUILT_IN_ALARM,
    val builtInSound: BuiltInSound = BuiltInSound.MORNING_BELL,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val videoUri: String? = null,
    val videoName: String? = null,
    val videoAudioEnabled: Boolean = true,
    val bgMusicSourceType: SoundSourceType = SoundSourceType.NONE,
    val builtInMusic: BuiltInMusic = BuiltInMusic.WARM_CELEBRATION,
    val bgMusicUri: String? = null,
    val bgMusicName: String? = null,
    val snoozeMinutes: Int = 10,
    // Phase 4 Personal Memory & Management fields
    val personId: Long? = null,
    val customCategoryName: String = "",
    val isFavorite: Boolean = false,
    val uuid: String = UUID.randomUUID().toString()
) {
    val isBuiltIn: Boolean get() = builtInKey != null

    val hasActiveMainAlarm: Boolean
        get() = isBuiltInActive && isAlarmEnabled && alarmMode != SpecialDayAlarmMode.NO_ALARM

    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> titleBn.ifBlank { title }
        AppLanguage.ENGLISH -> title
    }

    fun localizedDescription(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> descriptionBn.ifBlank { description }
        AppLanguage.ENGLISH -> description
    }

    fun effectiveAdvanceDays(): Int = when (advanceReminder) {
        AdvanceReminder.NONE -> 0
        AdvanceReminder.ONE_DAY -> 1
        AdvanceReminder.THREE_DAYS -> 3
        AdvanceReminder.SEVEN_DAYS -> 7
        AdvanceReminder.CUSTOM_DAYS -> customAdvanceDays.coerceAtLeast(1)
    }
}
