package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_alarms")
data class CustomAlarm(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int, // 1..31
    val hour: Int, // 0..23
    val minute: Int, // 0..59
    val repeatType: AlarmRepeatType = AlarmRepeatType.EVERY_DAY,
    /** Comma-separated Calendar.DAY_OF_WEEK values (1=Sun .. 7=Sat) for SELECTED_DAYS */
    val selectedWeekdaysCsv: String = "2,3,4,5,6",
    val isEnabled: Boolean = true,
    val snoozeMinutes: Int = 5,
    val soundSourceType: SoundSourceType = SoundSourceType.BUILT_IN,
    val builtInSound: BuiltInSound = BuiltInSound.MORNING_BELL,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val isVideoAlarm: Boolean = false,
    val videoUri: String? = null,
    val videoName: String? = null,
    val videoAudioEnabled: Boolean = true,
    val bgMusicSourceType: SoundSourceType = SoundSourceType.NONE,
    val builtInMusic: BuiltInMusic = BuiltInMusic.WARM_CELEBRATION,
    val bgMusicUri: String? = null,
    val bgMusicName: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun selectedWeekdaysSet(): Set<Int> =
        selectedWeekdaysCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
}
