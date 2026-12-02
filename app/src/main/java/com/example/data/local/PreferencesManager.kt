package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.SoundSourceType
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dayBellDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "daybell_preferences"
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val alarmCallMode: Boolean = false,
    val fullScreenAlarmEnabled: Boolean = true,
    val snoozeMinutes: Int = 10,
    val vibrateOnAlarm: Boolean = true,
    val defaultBuiltInSound: BuiltInSound = BuiltInSound.MORNING_BELL,
    val defaultVideoAudioEnabled: Boolean = true,
    val defaultBgMusicSourceType: SoundSourceType = SoundSourceType.NONE,
    val defaultBuiltInMusic: BuiltInMusic = BuiltInMusic.WARM_CELEBRATION,
    val hasCompletedOnboarding: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ALARM_CALL_MODE = booleanPreferencesKey("alarm_call_mode")
        val FULL_SCREEN_ALARM = booleanPreferencesKey("full_screen_alarm_enabled")
        val SNOOZE_MINUTES = intPreferencesKey("snooze_minutes")
        val VIBRATE_ON_ALARM = booleanPreferencesKey("vibrate_on_alarm")
        val DEFAULT_SOUND = stringPreferencesKey("default_built_in_sound")
        val DEFAULT_VIDEO_AUDIO = booleanPreferencesKey("default_video_audio_enabled")
        val DEFAULT_BG_MUSIC_TYPE = stringPreferencesKey("default_bg_music_type")
        val DEFAULT_BG_MUSIC = stringPreferencesKey("default_built_in_music")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dayBellDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            alarmCallMode = prefs[Keys.ALARM_CALL_MODE] ?: false,
            fullScreenAlarmEnabled = prefs[Keys.FULL_SCREEN_ALARM] ?: true,
            snoozeMinutes = (prefs[Keys.SNOOZE_MINUTES] ?: 10).coerceIn(1, 60),
            vibrateOnAlarm = prefs[Keys.VIBRATE_ON_ALARM] ?: true,
            defaultBuiltInSound = prefs[Keys.DEFAULT_SOUND]
                ?.let { raw -> BuiltInSound.entries.firstOrNull { it.name == raw } }
                ?: BuiltInSound.MORNING_BELL,
            defaultVideoAudioEnabled = prefs[Keys.DEFAULT_VIDEO_AUDIO] ?: true,
            defaultBgMusicSourceType = prefs[Keys.DEFAULT_BG_MUSIC_TYPE]
                ?.let { raw -> SoundSourceType.entries.firstOrNull { it.name == raw } }
                ?: SoundSourceType.NONE,
            defaultBuiltInMusic = prefs[Keys.DEFAULT_BG_MUSIC]
                ?.let { raw -> BuiltInMusic.entries.firstOrNull { it.name == raw } }
                ?: BuiltInMusic.WARM_CELEBRATION,
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun getPreferencesSync(): UserPreferences = preferencesFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun toggleLanguage(): AppLanguage {
        var next = AppLanguage.ENGLISH
        context.dayBellDataStore.edit { prefs ->
            val current = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
            next = if (current == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
            prefs[Keys.LANGUAGE] = next.code
        }
        return next
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.code
        }
    }

    suspend fun setAlarmCallMode(enabled: Boolean) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.ALARM_CALL_MODE] = enabled
        }
    }

    suspend fun setFullScreenAlarmEnabled(enabled: Boolean) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.FULL_SCREEN_ALARM] = enabled
        }
    }

    suspend fun setSnoozeMinutes(minutes: Int) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.SNOOZE_MINUTES] = minutes.coerceIn(1, 60)
        }
    }

    suspend fun setVibrateOnAlarm(enabled: Boolean) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.VIBRATE_ON_ALARM] = enabled
        }
    }

    suspend fun setDefaultBuiltInSound(sound: BuiltInSound) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_SOUND] = sound.name
        }
    }

    suspend fun setDefaultVideoAudioEnabled(enabled: Boolean) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_VIDEO_AUDIO] = enabled
        }
    }

    suspend fun setDefaultBgMusicSourceType(type: SoundSourceType) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_BG_MUSIC_TYPE] = type.name
        }
    }

    suspend fun setDefaultBuiltInMusic(music: BuiltInMusic) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_BG_MUSIC] = music.name
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun restoreFromBackup(restored: UserPreferences, keepOnboardingCompleted: Boolean = true) {
        context.dayBellDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = restored.language.code
            prefs[Keys.THEME_MODE] = restored.themeMode.code
            prefs[Keys.ALARM_CALL_MODE] = restored.alarmCallMode
            prefs[Keys.FULL_SCREEN_ALARM] = restored.fullScreenAlarmEnabled
            prefs[Keys.SNOOZE_MINUTES] = restored.snoozeMinutes.coerceIn(1, 60)
            prefs[Keys.VIBRATE_ON_ALARM] = restored.vibrateOnAlarm
            prefs[Keys.DEFAULT_SOUND] = restored.defaultBuiltInSound.name
            prefs[Keys.DEFAULT_VIDEO_AUDIO] = restored.defaultVideoAudioEnabled
            prefs[Keys.DEFAULT_BG_MUSIC_TYPE] = restored.defaultBgMusicSourceType.name
            prefs[Keys.DEFAULT_BG_MUSIC] = restored.defaultBuiltInMusic.name
            if (keepOnboardingCompleted) {
                prefs[Keys.ONBOARDING_COMPLETED] = true
            }
        }
    }

    suspend fun resetToDefaults(keepOnboardingCompleted: Boolean = true) {
        context.dayBellDataStore.edit { prefs ->
            prefs.clear()
            if (keepOnboardingCompleted) {
                prefs[Keys.ONBOARDING_COMPLETED] = true
            }
        }
    }
}
