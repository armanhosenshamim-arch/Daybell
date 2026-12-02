package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "special_day_reminders",
    foreignKeys = [
        ForeignKey(
            entity = SpecialDayEvent::class,
            parentColumns = ["id"],
            childColumns = ["specialDayId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("specialDayId")]
)
data class SpecialDayReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val specialDayId: Long,
    val label: String = "",
    val daysBefore: Int = 0, // 0 = same day, 1 = 1 day before, 7 = 7 days before, etc.
    val hour: Int = 8,
    val minute: Int = 0,
    val isEnabled: Boolean = true,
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
    val snoozeMinutes: Int = 10
)
