package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.AdvanceReminder
import com.example.data.model.AlarmRepeatType
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.EventCategory
import com.example.data.model.RelationshipPreset
import com.example.data.model.RepeatRule
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode

class Converters {
    @TypeConverter
    fun fromCategory(value: EventCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): EventCategory =
        runCatching { EventCategory.valueOf(value) }.getOrDefault(EventCategory.PERSONAL)

    @TypeConverter
    fun fromRelationshipPreset(value: RelationshipPreset): String = value.name

    @TypeConverter
    fun toRelationshipPreset(value: String): RelationshipPreset =
        runCatching { RelationshipPreset.valueOf(value) }.getOrDefault(RelationshipPreset.OTHER)

    @TypeConverter
    fun fromRepeatRule(value: RepeatRule): String = value.name

    @TypeConverter
    fun toRepeatRule(value: String): RepeatRule =
        runCatching { RepeatRule.valueOf(value) }.getOrDefault(RepeatRule.YEARLY)

    @TypeConverter
    fun fromAdvanceReminder(value: AdvanceReminder): String = value.name

    @TypeConverter
    fun toAdvanceReminder(value: String): AdvanceReminder =
        runCatching { AdvanceReminder.valueOf(value) }.getOrDefault(AdvanceReminder.NONE)

    @TypeConverter
    fun fromAlarmRepeatType(value: AlarmRepeatType): String = value.name

    @TypeConverter
    fun toAlarmRepeatType(value: String): AlarmRepeatType =
        runCatching { AlarmRepeatType.valueOf(value) }.getOrDefault(AlarmRepeatType.EVERY_DAY)

    @TypeConverter
    fun fromBuiltInSound(value: BuiltInSound): String = value.name

    @TypeConverter
    fun toBuiltInSound(value: String): BuiltInSound =
        runCatching { BuiltInSound.valueOf(value) }.getOrDefault(BuiltInSound.MORNING_BELL)

    @TypeConverter
    fun fromBuiltInMusic(value: BuiltInMusic): String = value.name

    @TypeConverter
    fun toBuiltInMusic(value: String): BuiltInMusic =
        runCatching { BuiltInMusic.valueOf(value) }.getOrDefault(BuiltInMusic.WARM_CELEBRATION)

    @TypeConverter
    fun fromSoundSourceType(value: SoundSourceType): String = value.name

    @TypeConverter
    fun toSoundSourceType(value: String): SoundSourceType =
        runCatching { SoundSourceType.valueOf(value) }.getOrDefault(SoundSourceType.NONE)

    @TypeConverter
    fun fromSpecialDayAlarmMode(value: SpecialDayAlarmMode): String = value.name

    @TypeConverter
    fun toSpecialDayAlarmMode(value: String): SpecialDayAlarmMode =
        runCatching { SpecialDayAlarmMode.valueOf(value) }.getOrDefault(SpecialDayAlarmMode.BUILT_IN_ALARM)
}
