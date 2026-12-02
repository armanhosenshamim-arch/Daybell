package com.example.data.model

import com.example.R

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BANGLA("bn", "বাংলা");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class ThemeMode(val code: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class EventCategory {
    BIRTHDAY,
    LOVE_RELATIONSHIP,
    ANNIVERSARY,
    FAMILY,
    CELEBRATION,
    NATIONAL,
    RELIGIOUS,
    PERSONAL,
    CUSTOM
}

enum class RelationshipPreset {
    MOTHER,
    FATHER,
    BROTHER,
    SISTER,
    FRIEND,
    PARTNER,
    WIFE,
    HUSBAND,
    RELATIVE,
    OTHER,
    CUSTOM
}

enum class RepeatRule {
    NONE,
    YEARLY,
    CUSTOM_DAYS
}

enum class AdvanceReminder(val daysBefore: Int) {
    NONE(0),
    ONE_DAY(1),
    THREE_DAYS(3),
    SEVEN_DAYS(7),
    CUSTOM_DAYS(-1)
}

enum class AlarmRepeatType {
    ONCE,
    EVERY_DAY,
    SELECTED_DAYS,
    EVERY_WEEK,
    EVERY_MONTH,
    EVERY_YEAR
}

enum class BuiltInSound(val rawResId: Int) {
    CLASSIC_ALARM(R.raw.sound_classic_alarm),
    GENTLE_WAKE_UP(R.raw.sound_gentle_wake),
    DIGITAL_ALARM(R.raw.sound_digital_alarm),
    MORNING_BELL(R.raw.sound_morning_bell),
    SOFT_BELL(R.raw.sound_soft_bell),
    STRONG_ALARM(R.raw.sound_strong_alarm)
}

enum class BuiltInMusic(val rawResId: Int) {
    WARM_CELEBRATION(R.raw.music_warm_celebration),
    PEACEFUL_SUNRISE(R.raw.music_peaceful_sunrise)
}

enum class SoundSourceType {
    NONE,
    BUILT_IN,
    CUSTOM_AUDIO
}

enum class SpecialDayAlarmMode {
    NO_ALARM,
    BUILT_IN_ALARM,
    CUSTOM_AUDIO_ALARM,
    VIDEO_ALARM
}
