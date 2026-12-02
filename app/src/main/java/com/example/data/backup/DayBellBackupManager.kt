package com.example.data.backup

import com.example.data.local.UserPreferences
import com.example.data.model.AdvanceReminder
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
import com.example.domain.DateCalculator
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object DayBellBackupManager {
    private const val APP_IDENTIFIER = "DayBell"
    private const val CURRENT_BACKUP_VERSION = 1

    data class ParsedBackup(
        val preferences: UserPreferences?,
        val people: List<PersonProfile>,
        val events: List<SpecialDayEvent>,
        val reminders: List<SpecialDayReminder>,
        val customAlarms: List<CustomAlarm>,
        val notes: List<MemoryNote>
    )

    fun serializeToJson(
        snapshot: DayBellBackupSnapshot,
        preferences: UserPreferences
    ): String {
        val root = JSONObject()
        root.put("app", APP_IDENTIFIER)
        root.put("schemaVersion", CURRENT_BACKUP_VERSION)
        root.put("dataVersion", snapshot.schemaVersion)
        root.put("exportedAtMillis", snapshot.exportedAt)
        root.put("includesMediaFiles", false)

        root.put("preferences", JSONObject().apply {
            put("language", preferences.language.code)
            put("themeMode", preferences.themeMode.code)
            put("alarmCallMode", preferences.alarmCallMode)
            put("fullScreenAlarmEnabled", preferences.fullScreenAlarmEnabled)
            put("snoozeMinutes", preferences.snoozeMinutes)
            put("vibrateOnAlarm", preferences.vibrateOnAlarm)
            put("defaultBuiltInSound", preferences.defaultBuiltInSound.name)
            put("defaultVideoAudioEnabled", preferences.defaultVideoAudioEnabled)
            put("defaultBgMusicSourceType", preferences.defaultBgMusicSourceType.name)
            put("defaultBuiltInMusic", preferences.defaultBuiltInMusic.name)
        })

        root.put("people", JSONArray().apply {
            snapshot.people.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("uuid", p.uuid)
                    put("name", p.name)
                    put("relationshipPreset", p.relationshipPreset.name)
                    put("customRelationship", p.customRelationship)
                    if (!p.photoPath.isNullOrBlank()) put("photoPath", p.photoPath)
                    put("hadPhoto", !p.photoPath.isNullOrBlank())
                    put("isFavorite", p.isFavorite)
                    put("createdAt", p.createdAt)
                    put("updatedAt", p.updatedAt)
                })
            }
        })

        root.put("events", JSONArray().apply {
            snapshot.specialDays.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    if (!e.builtInKey.isNullOrBlank()) put("builtInKey", e.builtInKey)
                    put("title", e.title)
                    put("titleBn", e.titleBn)
                    put("description", e.description)
                    put("descriptionBn", e.descriptionBn)
                    put("month", e.month)
                    put("dayOfMonth", e.dayOfMonth)
                    put("year", e.year)
                    put("category", e.category.name)
                    put("alarmHour", e.alarmHour)
                    put("alarmMinute", e.alarmMinute)
                    put("isAlarmEnabled", e.isAlarmEnabled)
                    put("isBuiltInActive", e.isBuiltInActive)
                    put("repeatRule", e.repeatRule.name)
                    put("customRepeatDays", e.customRepeatDays)
                    put("advanceReminder", e.advanceReminder.name)
                    put("customAdvanceDays", e.customAdvanceDays)
                    put("createdAt", e.createdAt)
                    put("alarmMode", e.alarmMode.name)
                    put("builtInSound", e.builtInSound.name)
                    if (!e.customAudioUri.isNullOrBlank()) put("customAudioUri", e.customAudioUri)
                    if (!e.customAudioName.isNullOrBlank()) put("customAudioName", e.customAudioName)
                    if (!e.videoUri.isNullOrBlank()) put("videoUri", e.videoUri)
                    if (!e.videoName.isNullOrBlank()) put("videoName", e.videoName)
                    put("videoAudioEnabled", e.videoAudioEnabled)
                    put("bgMusicSourceType", e.bgMusicSourceType.name)
                    put("builtInMusic", e.builtInMusic.name)
                    if (!e.bgMusicUri.isNullOrBlank()) put("bgMusicUri", e.bgMusicUri)
                    if (!e.bgMusicName.isNullOrBlank()) put("bgMusicName", e.bgMusicName)
                    put("snoozeMinutes", e.snoozeMinutes)
                    if (e.personId != null) put("personId", e.personId)
                    put("customCategoryName", e.customCategoryName)
                    put("isFavorite", e.isFavorite)
                    put("uuid", e.uuid)
                })
            }
        })

        root.put("reminders", JSONArray().apply {
            snapshot.reminders.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("specialDayId", r.specialDayId)
                    put("label", r.label)
                    put("daysBefore", r.daysBefore)
                    put("hour", r.hour)
                    put("minute", r.minute)
                    put("isEnabled", r.isEnabled)
                    put("alarmMode", r.alarmMode.name)
                    put("builtInSound", r.builtInSound.name)
                    if (!r.customAudioUri.isNullOrBlank()) put("customAudioUri", r.customAudioUri)
                    if (!r.customAudioName.isNullOrBlank()) put("customAudioName", r.customAudioName)
                    if (!r.videoUri.isNullOrBlank()) put("videoUri", r.videoUri)
                    if (!r.videoName.isNullOrBlank()) put("videoName", r.videoName)
                    put("videoAudioEnabled", r.videoAudioEnabled)
                    put("bgMusicSourceType", r.bgMusicSourceType.name)
                    put("builtInMusic", r.builtInMusic.name)
                    if (!r.bgMusicUri.isNullOrBlank()) put("bgMusicUri", r.bgMusicUri)
                    if (!r.bgMusicName.isNullOrBlank()) put("bgMusicName", r.bgMusicName)
                    put("snoozeMinutes", r.snoozeMinutes)
                })
            }
        })

        root.put("customAlarms", JSONArray().apply {
            snapshot.customAlarms.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("year", a.year)
                    put("month", a.month)
                    put("dayOfMonth", a.dayOfMonth)
                    put("hour", a.hour)
                    put("minute", a.minute)
                    put("repeatType", a.repeatType.name)
                    put("selectedWeekdaysCsv", a.selectedWeekdaysCsv)
                    put("isEnabled", a.isEnabled)
                    put("snoozeMinutes", a.snoozeMinutes)
                    put("soundSourceType", a.soundSourceType.name)
                    put("builtInSound", a.builtInSound.name)
                    if (!a.customAudioUri.isNullOrBlank()) put("customAudioUri", a.customAudioUri)
                    if (!a.customAudioName.isNullOrBlank()) put("customAudioName", a.customAudioName)
                    put("isVideoAlarm", a.isVideoAlarm)
                    if (!a.videoUri.isNullOrBlank()) put("videoUri", a.videoUri)
                    if (!a.videoName.isNullOrBlank()) put("videoName", a.videoName)
                    put("videoAudioEnabled", a.videoAudioEnabled)
                    put("bgMusicSourceType", a.bgMusicSourceType.name)
                    put("builtInMusic", a.builtInMusic.name)
                    if (!a.bgMusicUri.isNullOrBlank()) put("bgMusicUri", a.bgMusicUri)
                    if (!a.bgMusicName.isNullOrBlank()) put("bgMusicName", a.bgMusicName)
                    put("createdAt", a.createdAt)
                })
            }
        })

        root.put("notes", JSONArray().apply {
            snapshot.notes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("uuid", n.uuid)
                    if (n.personId != null) put("personId", n.personId)
                    if (n.specialDayId != null) put("specialDayId", n.specialDayId)
                    put("content", n.content)
                    put("createdAt", n.createdAt)
                    put("updatedAt", n.updatedAt)
                })
            }
        })

        return root.toString(2)
    }

    fun parseFromJson(rawJson: String): ParsedBackup? {
        if (rawJson.isBlank()) return null
        return runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("app") != APP_IDENTIFIER) return null
            val version = root.optInt("schemaVersion", -1)
            if (version !in 1..CURRENT_BACKUP_VERSION) return null

            val prefsObj = root.optJSONObject("preferences")
            val parsedPrefs = prefsObj?.let { obj ->
                UserPreferences(
                    language = AppLanguage.fromCode(obj.optString("language")),
                    themeMode = ThemeMode.fromCode(obj.optString("themeMode")),
                    alarmCallMode = obj.optBoolean("alarmCallMode", false),
                    fullScreenAlarmEnabled = obj.optBoolean("fullScreenAlarmEnabled", true),
                    snoozeMinutes = obj.optInt("snoozeMinutes", 10).coerceIn(1, 60),
                    vibrateOnAlarm = obj.optBoolean("vibrateOnAlarm", true),
                    defaultBuiltInSound = enumOrDefault(obj.optString("defaultBuiltInSound"), BuiltInSound.MORNING_BELL),
                    defaultVideoAudioEnabled = obj.optBoolean("defaultVideoAudioEnabled", true),
                    defaultBgMusicSourceType = enumOrDefault(obj.optString("defaultBgMusicSourceType"), SoundSourceType.NONE),
                    defaultBuiltInMusic = enumOrDefault(obj.optString("defaultBuiltInMusic"), BuiltInMusic.WARM_CELEBRATION),
                    hasCompletedOnboarding = true
                )
            }

            val peopleArray = root.optJSONArray("people") ?: JSONArray()
            val people = buildList {
                for (i in 0 until peopleArray.length()) {
                    val o = peopleArray.optJSONObject(i) ?: continue
                    val name = o.optString("name").trim()
                    if (name.isEmpty()) continue
                    add(
                        PersonProfile(
                            id = o.optLong("id", 0L),
                            uuid = o.optString("uuid").ifBlank { UUID.randomUUID().toString() },
                            name = name,
                            relationshipPreset = enumOrDefault(o.optString("relationshipPreset"), RelationshipPreset.OTHER),
                            customRelationship = o.optString("customRelationship", ""),
                            photoPath = o.optStringOrNull("photoPath"),
                            isFavorite = o.optBoolean("isFavorite", false),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val eventsArray = root.optJSONArray("events") ?: JSONArray()
            val events = buildList {
                for (i in 0 until eventsArray.length()) {
                    val o = eventsArray.optJSONObject(i) ?: continue
                    val title = o.optString("title").trim()
                    if (title.isEmpty()) continue
                    val year = o.optInt("year", 2026).coerceIn(1900, 2200)
                    val month = o.optInt("month", 1).coerceIn(1, 12)
                    val day = DateCalculator.clampDayForYearMonth(year, month, o.optInt("dayOfMonth", 1))
                    add(
                        SpecialDayEvent(
                            id = o.optLong("id", 0L),
                            builtInKey = o.optStringOrNull("builtInKey"),
                            title = title,
                            titleBn = o.optString("titleBn", ""),
                            description = o.optString("description", ""),
                            descriptionBn = o.optString("descriptionBn", ""),
                            month = month,
                            dayOfMonth = day,
                            year = year,
                            category = enumOrDefault(o.optString("category"), EventCategory.PERSONAL),
                            alarmHour = o.optInt("alarmHour", 8).coerceIn(0, 23),
                            alarmMinute = o.optInt("alarmMinute", 0).coerceIn(0, 59),
                            isAlarmEnabled = o.optBoolean("isAlarmEnabled", true),
                            isBuiltInActive = o.optBoolean("isBuiltInActive", true),
                            repeatRule = enumOrDefault(o.optString("repeatRule"), RepeatRule.YEARLY),
                            customRepeatDays = o.optInt("customRepeatDays", 30).coerceIn(1, 3650),
                            advanceReminder = enumOrDefault(o.optString("advanceReminder"), AdvanceReminder.NONE),
                            customAdvanceDays = o.optInt("customAdvanceDays", 2).coerceIn(1, 365),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            alarmMode = enumOrDefault(o.optString("alarmMode"), SpecialDayAlarmMode.BUILT_IN_ALARM),
                            builtInSound = enumOrDefault(o.optString("builtInSound"), BuiltInSound.MORNING_BELL),
                            customAudioUri = o.optStringOrNull("customAudioUri"),
                            customAudioName = o.optStringOrNull("customAudioName"),
                            videoUri = o.optStringOrNull("videoUri"),
                            videoName = o.optStringOrNull("videoName"),
                            videoAudioEnabled = o.optBoolean("videoAudioEnabled", true),
                            bgMusicSourceType = enumOrDefault(o.optString("bgMusicSourceType"), SoundSourceType.NONE),
                            builtInMusic = enumOrDefault(o.optString("builtInMusic"), BuiltInMusic.WARM_CELEBRATION),
                            bgMusicUri = o.optStringOrNull("bgMusicUri"),
                            bgMusicName = o.optStringOrNull("bgMusicName"),
                            snoozeMinutes = o.optInt("snoozeMinutes", 10).coerceIn(1, 60),
                            personId = if (o.has("personId") && !o.isNull("personId")) o.optLong("personId") else null,
                            customCategoryName = o.optString("customCategoryName", ""),
                            isFavorite = o.optBoolean("isFavorite", false),
                            uuid = o.optString("uuid").ifBlank { UUID.randomUUID().toString() }
                        )
                    )
                }
            }

            val remindersArray = root.optJSONArray("reminders") ?: JSONArray()
            val reminders = buildList {
                for (i in 0 until remindersArray.length()) {
                    val o = remindersArray.optJSONObject(i) ?: continue
                    val specialDayId = o.optLong("specialDayId", -1L)
                    if (specialDayId <= 0L) continue
                    add(
                        SpecialDayReminder(
                            id = o.optLong("id", 0L),
                            specialDayId = specialDayId,
                            label = o.optString("label", ""),
                            daysBefore = o.optInt("daysBefore", 0).coerceIn(0, 365),
                            hour = o.optInt("hour", 8).coerceIn(0, 23),
                            minute = o.optInt("minute", 0).coerceIn(0, 59),
                            isEnabled = o.optBoolean("isEnabled", true),
                            alarmMode = enumOrDefault(o.optString("alarmMode"), SpecialDayAlarmMode.BUILT_IN_ALARM),
                            builtInSound = enumOrDefault(o.optString("builtInSound"), BuiltInSound.MORNING_BELL),
                            customAudioUri = o.optStringOrNull("customAudioUri"),
                            customAudioName = o.optStringOrNull("customAudioName"),
                            videoUri = o.optStringOrNull("videoUri"),
                            videoName = o.optStringOrNull("videoName"),
                            videoAudioEnabled = o.optBoolean("videoAudioEnabled", true),
                            bgMusicSourceType = enumOrDefault(o.optString("bgMusicSourceType"), SoundSourceType.NONE),
                            builtInMusic = enumOrDefault(o.optString("builtInMusic"), BuiltInMusic.WARM_CELEBRATION),
                            bgMusicUri = o.optStringOrNull("bgMusicUri"),
                            bgMusicName = o.optStringOrNull("bgMusicName"),
                            snoozeMinutes = o.optInt("snoozeMinutes", 10).coerceIn(1, 60)
                        )
                    )
                }
            }

            val alarmsArray = root.optJSONArray("customAlarms") ?: JSONArray()
            val customAlarms = buildList {
                for (i in 0 until alarmsArray.length()) {
                    val o = alarmsArray.optJSONObject(i) ?: continue
                    val name = o.optString("name").trim()
                    if (name.isEmpty()) continue
                    val year = o.optInt("year", 2026).coerceIn(1900, 2200)
                    val month = o.optInt("month", 1).coerceIn(1, 12)
                    val day = DateCalculator.clampDayForYearMonth(year, month, o.optInt("dayOfMonth", 1))
                    add(
                        CustomAlarm(
                            id = o.optLong("id", 0L),
                            name = name,
                            year = year,
                            month = month,
                            dayOfMonth = day,
                            hour = o.optInt("hour", 7).coerceIn(0, 23),
                            minute = o.optInt("minute", 0).coerceIn(0, 59),
                            repeatType = enumOrDefault(o.optString("repeatType"), AlarmRepeatType.EVERY_DAY),
                            selectedWeekdaysCsv = o.optString("selectedWeekdaysCsv", "2,3,4,5,6"),
                            isEnabled = o.optBoolean("isEnabled", true),
                            snoozeMinutes = o.optInt("snoozeMinutes", 5).coerceIn(1, 60),
                            soundSourceType = enumOrDefault(o.optString("soundSourceType"), SoundSourceType.BUILT_IN),
                            builtInSound = enumOrDefault(o.optString("builtInSound"), BuiltInSound.MORNING_BELL),
                            customAudioUri = o.optStringOrNull("customAudioUri"),
                            customAudioName = o.optStringOrNull("customAudioName"),
                            isVideoAlarm = o.optBoolean("isVideoAlarm", false),
                            videoUri = o.optStringOrNull("videoUri"),
                            videoName = o.optStringOrNull("videoName"),
                            videoAudioEnabled = o.optBoolean("videoAudioEnabled", true),
                            bgMusicSourceType = enumOrDefault(o.optString("bgMusicSourceType"), SoundSourceType.NONE),
                            builtInMusic = enumOrDefault(o.optString("builtInMusic"), BuiltInMusic.WARM_CELEBRATION),
                            bgMusicUri = o.optStringOrNull("bgMusicUri"),
                            bgMusicName = o.optStringOrNull("bgMusicName"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val notesArray = root.optJSONArray("notes") ?: JSONArray()
            val notes = buildList {
                for (i in 0 until notesArray.length()) {
                    val o = notesArray.optJSONObject(i) ?: continue
                    val content = o.optString("content").trim()
                    if (content.isEmpty()) continue
                    add(
                        MemoryNote(
                            id = o.optLong("id", 0L),
                            uuid = o.optString("uuid").ifBlank { UUID.randomUUID().toString() },
                            personId = if (o.has("personId") && !o.isNull("personId")) o.optLong("personId") else null,
                            specialDayId = if (o.has("specialDayId") && !o.isNull("specialDayId")) o.optLong("specialDayId") else null,
                            content = content,
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            ParsedBackup(
                preferences = parsedPrefs,
                people = people,
                events = events,
                reminders = reminders,
                customAlarms = customAlarms,
                notes = notes
            )
        }.getOrNull()
    }

    private fun JSONObject.optStringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key).takeIf { it.isNotBlank() }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name == raw } ?: default
    }
}
