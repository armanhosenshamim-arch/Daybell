package com.example.alarm

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.DayBellApplication
import com.example.MainActivity
import com.example.data.local.UserPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.EventCategory
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode
import com.example.localization.AppStrings
import com.example.ui.components.PersonAvatar
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlarmAcceptGreen
import com.example.ui.theme.AlarmAmber
import com.example.ui.theme.AlarmDeepNight
import com.example.ui.theme.AlarmDismissRed
import com.example.ui.theme.AlarmPlum
import com.example.ui.theme.DayBellTheme
import com.example.ui.theme.SoftPurplePrimary
import com.example.ui.theme.resolveIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

data class ActiveAlarmPayload(
    val kind: AlarmTriggerKind,
    val targetId: Long,
    val linkedSpecialDayId: Long?,
    val alarmName: String,
    val specialDayName: String?,
    val description: String,
    val category: EventCategory,
    val defaultSnoozeMinutes: Int,
    val isAdvance: Boolean,
    val soundSourceType: SoundSourceType,
    val builtInSound: BuiltInSound,
    val customAudioUri: String?,
    val isVideoAlarm: Boolean,
    val videoUri: String?,
    val videoName: String?,
    val videoAudioEnabled: Boolean,
    val bgMusicSourceType: SoundSourceType,
    val builtInMusic: BuiltInMusic,
    val bgMusicUri: String?,
    val personName: String? = null,
    val personRelationship: String? = null,
    val personPhotoPath: String? = null
)

class AlarmActivity : ComponentActivity() {

    private val audioManager = AlarmMediaManager()
    private var vibrator: Vibrator? = null
    private var exoPlayerState by mutableStateOf<ExoPlayer?>(null)
    private var mediaFallbackNoticeState by mutableStateOf<String?>(null)
    private var isMutedState by mutableStateOf(false)
    private var currentPayload: ActiveAlarmPayload? = null
    private var activeIsPreview: Boolean = false
    private var stateReceiverRegistered = false

    private val alarmStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != AlarmScheduler.ACTION_ALARM_STATE_CHANGED || activeIsPreview) return
            val payload = currentPayload ?: return
            val kind = AlarmTriggerKind.fromString(intent.getStringExtra(AlarmScheduler.EXTRA_TRIGGER_KIND))
            val targetId = intent.getLongExtra(AlarmScheduler.EXTRA_TARGET_ID, -1L)
            if (kind == payload.kind && targetId == payload.targetId) {
                stopAllMediaAndVibration()
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenDisplay()
        registerAlarmStateReceiver()

        val app = application as DayBellApplication
        val kind = AlarmTriggerKind.fromString(intent.getStringExtra(AlarmScheduler.EXTRA_TRIGGER_KIND))
        val targetId = intent.getLongExtra(
            AlarmScheduler.EXTRA_TARGET_ID,
            intent.getLongExtra(AlarmScheduler.EXTRA_EVENT_ID, -1L)
        )
        val isAdvance = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_ADVANCE, false)
        val isPreview = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_PREVIEW, false)
        val previewVideo = intent.getBooleanExtra(AlarmScheduler.EXTRA_PREVIEW_VIDEO, false)
        val previewCustomSound = intent.getBooleanExtra(AlarmScheduler.EXTRA_PREVIEW_CUSTOM_SOUND, false)
        activeIsPreview = isPreview
        val hasForceCallMode = intent.hasExtra(AlarmScheduler.EXTRA_FORCE_CALL_MODE)
        val forceCallMode = intent.getBooleanExtra(AlarmScheduler.EXTRA_FORCE_CALL_MODE, false)

        val payloadState = mutableStateOf<ActiveAlarmPayload?>(null)
        val prefsState = mutableStateOf(UserPreferences())

        lifecycleScope.launch {
            val prefs = app.preferencesManager.getPreferencesSync()
            prefsState.value = prefs
            val strings = AppStrings.forLanguage(prefs.language)

            val resolved = resolvePayload(
                app = app,
                kind = kind,
                targetId = targetId,
                isAdvance = isAdvance,
                previewVideo = previewVideo,
                previewCustomSound = previewCustomSound,
                strings = strings,
                prefs = prefs
            )
            currentPayload = resolved
            payloadState.value = resolved

            startMediaAndVibration(
                payload = resolved,
                strings = strings,
                vibrate = prefs.vibrateOnAlarm && !isPreview
            )
        }

        setContent {
            val prefs = prefsState.value
            val isDark = resolveIsDarkTheme(prefs.themeMode)
            DayBellTheme(darkTheme = isDark) {
                val strings = AppStrings.forLanguage(prefs.language)
                val payload = payloadState.value

                if (payload != null) {
                    val hasActiveVideo = payload.isVideoAlarm && exoPlayerState != null
                    val useCallMode = !hasActiveVideo && if (hasForceCallMode) forceCallMode else prefs.alarmCallMode

                    if (useCallMode) {
                        AlarmCallModeScreen(
                            payload = payload,
                            strings = strings,
                            isMuted = isMutedState,
                            fallbackNotice = mediaFallbackNoticeState,
                            onToggleMute = { toggleMute() },
                            onAnswerView = { openDetails(payload, isPreview) },
                            onDismiss = { dismissAlarm(payload, isPreview) }
                        )
                    } else {
                        FullScreenAlarmContent(
                            payload = payload,
                            strings = strings,
                            isMuted = isMutedState,
                            exoPlayer = exoPlayerState,
                            fallbackNotice = mediaFallbackNoticeState,
                            onToggleMute = { toggleMute() },
                            onDismiss = { dismissAlarm(payload, isPreview) },
                            onSnooze = { minutes -> snoozeAlarm(payload, minutes, strings, isPreview) },
                            onViewDetails = payload.linkedSpecialDayId?.let {
                                { openDetails(payload, isPreview) }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun registerAlarmStateReceiver() {
        if (stateReceiverRegistered) return
        val filter = IntentFilter(AlarmScheduler.ACTION_ALARM_STATE_CHANGED)
        ContextCompat.registerReceiver(
            this,
            alarmStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        stateReceiverRegistered = true
    }

    private suspend fun resolvePayload(
        app: DayBellApplication,
        kind: AlarmTriggerKind,
        targetId: Long,
        isAdvance: Boolean,
        previewVideo: Boolean,
        previewCustomSound: Boolean,
        strings: AppStrings,
        prefs: UserPreferences
    ): ActiveAlarmPayload {
        if (targetId <= 0L) {
            return samplePreviewPayload(
                strings = strings,
                prefs = prefs,
                previewVideo = previewVideo,
                previewCustomSound = previewCustomSound
            )
        }
        return when (kind) {
            AlarmTriggerKind.CUSTOM_ALARM -> {
                val alarm = app.repository.getCustomAlarmById(targetId)
                if (alarm != null) {
                    ActiveAlarmPayload(
                        kind = kind,
                        targetId = alarm.id,
                        linkedSpecialDayId = null,
                        alarmName = alarm.name,
                        specialDayName = null,
                        description = strings.alarmRepeatLabel(alarm.repeatType, alarm.selectedWeekdaysSet()),
                        category = EventCategory.CUSTOM,
                        defaultSnoozeMinutes = alarm.snoozeMinutes,
                        isAdvance = false,
                        soundSourceType = alarm.soundSourceType,
                        builtInSound = alarm.builtInSound,
                        customAudioUri = alarm.customAudioUri,
                        isVideoAlarm = alarm.isVideoAlarm,
                        videoUri = alarm.videoUri,
                        videoName = alarm.videoName,
                        videoAudioEnabled = alarm.videoAudioEnabled,
                        bgMusicSourceType = alarm.bgMusicSourceType,
                        builtInMusic = alarm.builtInMusic,
                        bgMusicUri = alarm.bgMusicUri
                    )
                } else {
                    samplePreviewPayload(strings, prefs, previewVideo, previewCustomSound)
                }
            }
            AlarmTriggerKind.SPECIAL_DAY_REMINDER -> {
                val reminder = app.repository.getReminderById(targetId)
                val event = reminder?.let { app.repository.getEventById(it.specialDayId) }
                if (reminder != null && event != null) {
                    val person = event.personId?.let { app.repository.getPersonById(it) }
                    val isVideo = reminder.alarmMode == SpecialDayAlarmMode.VIDEO_ALARM
                    val sourceType = when (reminder.alarmMode) {
                        SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM -> SoundSourceType.CUSTOM_AUDIO
                        else -> SoundSourceType.BUILT_IN
                    }
                    ActiveAlarmPayload(
                        kind = kind,
                        targetId = reminder.id,
                        linkedSpecialDayId = event.id,
                        alarmName = reminder.label.ifBlank { strings.formatDaysBefore(reminder.daysBefore) },
                        specialDayName = event.localizedTitle(strings.language),
                        description = event.localizedDescription(strings.language),
                        category = event.category,
                        defaultSnoozeMinutes = reminder.snoozeMinutes,
                        isAdvance = reminder.daysBefore > 0,
                        soundSourceType = sourceType,
                        builtInSound = reminder.builtInSound,
                        customAudioUri = reminder.customAudioUri,
                        isVideoAlarm = isVideo,
                        videoUri = reminder.videoUri,
                        videoName = reminder.videoName,
                        videoAudioEnabled = reminder.videoAudioEnabled,
                        bgMusicSourceType = reminder.bgMusicSourceType,
                        builtInMusic = reminder.builtInMusic,
                        bgMusicUri = reminder.bgMusicUri,
                        personName = person?.name,
                        personRelationship = person?.let { strings.relationshipDisplay(it) },
                        personPhotoPath = person?.photoPath
                    )
                } else {
                    samplePreviewPayload(strings, prefs, previewVideo, previewCustomSound)
                }
            }
            AlarmTriggerKind.SPECIAL_DAY -> {
                val event = app.repository.getEventById(targetId)
                if (event != null) {
                    val person = event.personId?.let { app.repository.getPersonById(it) }
                    val isVideo = event.alarmMode == SpecialDayAlarmMode.VIDEO_ALARM
                    val sourceType = when (event.alarmMode) {
                        SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM -> SoundSourceType.CUSTOM_AUDIO
                        else -> SoundSourceType.BUILT_IN
                    }
                    ActiveAlarmPayload(
                        kind = kind,
                        targetId = event.id,
                        linkedSpecialDayId = event.id,
                        alarmName = event.localizedTitle(strings.language),
                        specialDayName = event.localizedTitle(strings.language),
                        description = event.localizedDescription(strings.language),
                        category = event.category,
                        defaultSnoozeMinutes = event.snoozeMinutes,
                        isAdvance = isAdvance,
                        soundSourceType = sourceType,
                        builtInSound = event.builtInSound,
                        customAudioUri = event.customAudioUri,
                        isVideoAlarm = isVideo,
                        videoUri = event.videoUri,
                        videoName = event.videoName,
                        videoAudioEnabled = event.videoAudioEnabled,
                        bgMusicSourceType = event.bgMusicSourceType,
                        builtInMusic = event.builtInMusic,
                        bgMusicUri = event.bgMusicUri,
                        personName = person?.name,
                        personRelationship = person?.let { strings.relationshipDisplay(it) },
                        personPhotoPath = person?.photoPath
                    )
                } else {
                    samplePreviewPayload(strings, prefs, previewVideo, previewCustomSound)
                }
            }
        }
    }

    private fun configureLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            runCatching { keyguardManager?.requestDismissKeyguard(this, null) }
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun startMediaAndVibration(
        payload: ActiveAlarmPayload,
        strings: AppStrings,
        vibrate: Boolean
    ) {
        val hasVideoCandidate = payload.isVideoAlarm && !payload.videoUri.isNullOrBlank()
        if (hasVideoCandidate) {
            val startedVideo = setupVideoPlayer(payload, strings)
            if (startedVideo) {
                if (!payload.videoAudioEnabled) {
                    playSecondaryOrBgAudio(payload, strings)
                }
            } else {
                mediaFallbackNoticeState = strings.videoFallbackNotice
                playPrimaryAlarmAudio(payload, strings)
            }
        } else {
            if (payload.isVideoAlarm && payload.videoUri.isNullOrBlank()) {
                mediaFallbackNoticeState = strings.videoFallbackNotice
            }
            playPrimaryAlarmAudio(payload, strings)
        }

        if (vibrate) {
            startVibration()
        }
    }

    @OptIn(UnstableApi::class)
    private fun setupVideoPlayer(payload: ActiveAlarmPayload, strings: AppStrings): Boolean {
        val uriString = payload.videoUri ?: return false
        if (!AlarmMediaManager.isMediaUriReadable(this, uriString)) {
            return false
        }
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        return try {
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(2500, 6000, 500, 1000)
                .build()

            val player = ExoPlayer.Builder(this)
                .setLoadControl(loadControl)
                .build()
                .apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(C.USAGE_ALARM)
                            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                            .build(),
                        payload.videoAudioEnabled
                    )
                    repeatMode = Player.REPEAT_MODE_ALL
                    volume = if (payload.videoAudioEnabled && !isMutedState) 1f else 0f
                    addListener(object : Player.Listener {
                        override fun onPlayerError(error: PlaybackException) {
                            releaseVideoAndFallback(payload, strings)
                        }
                    })
                    setMediaItem(MediaItem.fromUri(uri))
                    prepare()
                    playWhenReady = true
                }
            exoPlayerState = player
            true
        } catch (_: Exception) {
            runCatching { exoPlayerState?.release() }
            exoPlayerState = null
            false
        }
    }

    private fun releaseVideoAndFallback(payload: ActiveAlarmPayload, strings: AppStrings) {
        runCatching {
            exoPlayerState?.stop()
            exoPlayerState?.release()
        }
        exoPlayerState = null
        mediaFallbackNoticeState = strings.videoFallbackNotice
        if (!isMutedState) {
            playPrimaryAlarmAudio(payload, strings)
        }
    }

    private fun playPrimaryAlarmAudio(payload: ActiveAlarmPayload, strings: AppStrings) {
        when (payload.soundSourceType) {
            SoundSourceType.CUSTOM_AUDIO -> audioManager.playAudioUri(
                context = this,
                uriString = payload.customAudioUri,
                loop = true,
                fallbackRawResId = payload.builtInSound.rawResId,
                onFallback = { mediaFallbackNoticeState = strings.audioFallbackNotice }
            )
            SoundSourceType.BUILT_IN -> audioManager.playBuiltInSound(
                context = this,
                sound = payload.builtInSound,
                loop = true
            )
            SoundSourceType.NONE -> {
                audioManager.playBuiltInSound(this, BuiltInSound.MORNING_BELL, loop = true)
            }
        }
    }

    private fun playSecondaryOrBgAudio(payload: ActiveAlarmPayload, strings: AppStrings) {
        when (payload.bgMusicSourceType) {
            SoundSourceType.BUILT_IN -> audioManager.playBuiltInMusic(
                context = this,
                music = payload.builtInMusic,
                loop = true
            )
            SoundSourceType.CUSTOM_AUDIO -> audioManager.playAudioUri(
                context = this,
                uriString = payload.bgMusicUri,
                loop = true,
                fallbackRawResId = payload.builtInSound.rawResId,
                onFallback = { mediaFallbackNoticeState = strings.audioFallbackNotice }
            )
            SoundSourceType.NONE -> playPrimaryAlarmAudio(payload, strings)
        }
    }

    private fun toggleMute() {
        isMutedState = !isMutedState
        if (isMutedState) {
            audioManager.stop()
            exoPlayerState?.volume = 0f
            runCatching { vibrator?.cancel() }
        } else {
            val payload = currentPayload ?: return
            val strings = AppStrings.forLanguage(
                if (payload.alarmName.any { it in '\u0980'..'\u09FF' }) AppLanguage.BANGLA else AppLanguage.ENGLISH
            )
            val hasActiveVideo = payload.isVideoAlarm && exoPlayerState != null
            if (hasActiveVideo && payload.videoAudioEnabled) {
                exoPlayerState?.volume = 1f
            } else if (hasActiveVideo) {
                playSecondaryOrBgAudio(payload, strings)
            } else {
                playPrimaryAlarmAudio(payload, strings)
            }
        }
    }

    private fun startVibration() {
        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val pattern = longArrayOf(0L, 450L, 350L, 450L, 900L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun stopAllMediaAndVibration() {
        audioManager.stop()
        runCatching {
            exoPlayerState?.stop()
            exoPlayerState?.release()
        }
        exoPlayerState = null

        runCatching { vibrator?.cancel() }
        vibrator = null
    }

    private fun dismissAlarm(payload: ActiveAlarmPayload, isPreview: Boolean) {
        stopAllMediaAndVibration()
        if (!isPreview && payload.targetId > 0L) {
            AlarmNotifications.cancelNotification(this, payload.kind, payload.targetId)
        }
        finish()
    }

    private fun snoozeAlarm(
        payload: ActiveAlarmPayload,
        minutes: Int,
        strings: AppStrings,
        isPreview: Boolean
    ) {
        stopAllMediaAndVibration()
        val clampedMinutes = minutes.coerceIn(1, 120)
        if (!isPreview && payload.targetId > 0L) {
            AlarmNotifications.cancelNotification(this, payload.kind, payload.targetId)
            (application as DayBellApplication).alarmScheduler.scheduleSnooze(
                kind = payload.kind,
                targetId = payload.targetId,
                isAdvance = payload.isAdvance,
                snoozeMinutes = clampedMinutes
            )
        }
        val msg = strings.snoozedToast.replace("{n}", strings.formatNumber(clampedMinutes))
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun openDetails(payload: ActiveAlarmPayload, isPreview: Boolean) {
        stopAllMediaAndVibration()
        if (!isPreview && payload.targetId > 0L) {
            AlarmNotifications.cancelNotification(this, payload.kind, payload.targetId)
        }
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (payload.linkedSpecialDayId != null && payload.linkedSpecialDayId > 0L) {
                putExtra(AlarmScheduler.EXTRA_EVENT_ID, payload.linkedSpecialDayId)
            }
        }
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        if (stateReceiverRegistered) {
            runCatching { unregisterReceiver(alarmStateReceiver) }
            stateReceiverRegistered = false
        }
        stopAllMediaAndVibration()
        super.onDestroy()
    }

    private fun samplePreviewPayload(
        strings: AppStrings,
        prefs: UserPreferences,
        previewVideo: Boolean = false,
        previewCustomSound: Boolean = false
    ): ActiveAlarmPayload {
        val isBn = strings.language == AppLanguage.BANGLA
        return ActiveAlarmPayload(
            kind = AlarmTriggerKind.SPECIAL_DAY,
            targetId = -1L,
            linkedSpecialDayId = null,
            alarmName = if (previewVideo) {
                if (isBn) "ভিডিও অ্যালার্ম প্রিভিউ" else "Video Alarm Preview"
            } else if (previewCustomSound) {
                if (isBn) "কাস্টম সাউন্ড অ্যালার্ম" else "Custom Sound Preview"
            } else {
                if (isBn) "আফরার জন্মদিন ❤️" else "Afra's Birthday ❤️"
            },
            specialDayName = if (isBn) "আফরার জন্মদিন ❤️" else "Afra's Birthday ❤️",
            description = if (previewVideo) {
                if (isBn) "ভিডিও ফাইল না থাকলে স্বয়ংক্রিয়ভাবে অ্যালার্ম সাউন্ড বাজে" else "Plays selected video or falls back safely to alarm sound"
            } else if (isBn) {
                "আমার প্রিয় মানুষের জন্মদিন"
            } else {
                "My special person's birthday"
            },
            category = EventCategory.BIRTHDAY,
            defaultSnoozeMinutes = prefs.snoozeMinutes,
            isAdvance = false,
            soundSourceType = if (previewCustomSound) SoundSourceType.CUSTOM_AUDIO else SoundSourceType.BUILT_IN,
            builtInSound = prefs.defaultBuiltInSound,
            customAudioUri = null,
            isVideoAlarm = previewVideo,
            videoUri = null,
            videoName = null,
            videoAudioEnabled = prefs.defaultVideoAudioEnabled,
            bgMusicSourceType = prefs.defaultBgMusicSourceType,
            builtInMusic = prefs.defaultBuiltInMusic,
            bgMusicUri = null
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun FullScreenAlarmContent(
    payload: ActiveAlarmPayload,
    strings: AppStrings,
    isMuted: Boolean,
    exoPlayer: ExoPlayer?,
    fallbackNotice: String?,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit,
    onSnooze: (Int) -> Unit,
    onViewDetails: (() -> Unit)?
) {
    var currentHour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    var currentMinute by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MINUTE)) }

    LaunchedEffect(Unit) {
        while (true) {
            val cal = Calendar.getInstance()
            currentHour = cal.get(Calendar.HOUR_OF_DAY)
            currentMinute = cal.get(Calendar.MINUTE)
            delay(5000L)
        }
    }

    var selectedSnoozeMinutes by remember(payload.defaultSnoozeMinutes) {
        mutableIntStateOf(payload.defaultSnoozeMinutes)
    }
    var showCustomSnoozeDialog by remember { mutableStateOf(false) }

    val hasVideo = payload.isVideoAlarm && exoPlayer != null
    val accent = categoryColor(payload.category)

    val infiniteTransition = rememberInfiniteTransition(label = "alarm_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(AlarmDeepNight, AlarmPlum, Color(0xFF4F349D))
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Badge + Mute button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = accent.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (hasVideo) Icons.Rounded.Videocam else Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                hasVideo -> strings.videoAlarmBadge
                                payload.isAdvance -> strings.alarmUpcomingBadge
                                else -> strings.alarmTodayBadge
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("alarm_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isMuted) strings.unmuteLabel else strings.muteLabel,
                        tint = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // Center Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.formatTime(currentHour, currentMinute),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = payload.alarmName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                if (!payload.specialDayName.isNullOrBlank() && payload.specialDayName != payload.alarmName) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = payload.specialDayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }

                if (!payload.personName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (hasVideo && !payload.personPhotoPath.isNullOrBlank() && File(payload.personPhotoPath).exists()) {
                                PersonAvatar(
                                    name = payload.personName,
                                    photoPath = payload.personPhotoPath,
                                    size = 24.dp
                                )
                            }
                            val label = if (!payload.personRelationship.isNullOrBlank()) {
                                "${payload.personName} · ${payload.personRelationship}"
                            } else {
                                payload.personName
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }

                if (!fallbackNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = AlarmAmber.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AlarmAmber.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = AlarmAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = fallbackNotice,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val hasPersonPhoto = remember(payload.personPhotoPath) {
                    !payload.personPhotoPath.isNullOrBlank() && File(payload.personPhotoPath).exists()
                }

                if (hasVideo && exoPlayer != null) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Black,
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .testTag("alarm_video_surface")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        useController = false
                                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                        player = exoPlayer
                                    }
                                },
                                update = { view ->
                                    if (view.player !== exoPlayer) {
                                        view.player = exoPlayer
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            if (!payload.videoAudioEnabled && payload.bgMusicSourceType != SoundSourceType.NONE) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = strings.bgMusicTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(SoftPurplePrimary.copy(alpha = 0.28f))
                        )
                        if (hasPersonPhoto && payload.personPhotoPath != null) {
                            Surface(
                                modifier = Modifier.size(112.dp),
                                shape = CircleShape,
                                border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.6f))
                            ) {
                                AsyncImage(
                                    model = File(payload.personPhotoPath),
                                    contentDescription = payload.personName ?: payload.alarmName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else {
                            Surface(
                                modifier = Modifier.size(96.dp),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.4f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = categoryIcon(payload.category),
                                        contentDescription = payload.alarmName,
                                        tint = Color.White,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (payload.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "“${payload.description}”",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Bottom Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15, 30).forEach { mins ->
                        FilterChip(
                            selected = selectedSnoozeMinutes == mins,
                            onClick = { selectedSnoozeMinutes = mins },
                            label = {
                                Text("${strings.formatNumber(mins)} ${strings.minutesShort}")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.12f),
                                labelColor = Color.White,
                                selectedContainerColor = AlarmAmber,
                                selectedLabelColor = Color(0xFF1A1405)
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                        )
                    }
                    FilterChip(
                        selected = selectedSnoozeMinutes !in listOf(5, 10, 15, 30),
                        onClick = { showCustomSnoozeDialog = true },
                        label = {
                            Text(
                                if (selectedSnoozeMinutes !in listOf(5, 10, 15, 30)) {
                                    "${strings.formatNumber(selectedSnoozeMinutes)} ${strings.minutesShort}"
                                } else {
                                    strings.snoozeCustomLabel
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            labelColor = Color.White,
                            selectedContainerColor = AlarmAmber,
                            selectedLabelColor = Color(0xFF1A1405)
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlarmDismissRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("alarm_dismiss_button")
                    ) {
                        Icon(Icons.Rounded.AlarmOff, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.alarmDismiss, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }

                    Button(
                        onClick = { onSnooze(selectedSnoozeMinutes) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlarmAmber,
                            contentColor = Color(0xFF1A1405)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("alarm_snooze_button")
                    ) {
                        Icon(Icons.Rounded.Snooze, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.alarmSnooze, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }

                if (onViewDetails != null) {
                    OutlinedButton(
                        onClick = onViewDetails,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("alarm_view_details_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.alarmViewDetails, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showCustomSnoozeDialog) {
        var inputText by remember { mutableStateOf(selectedSnoozeMinutes.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomSnoozeDialog = false },
            title = { Text(strings.customSnoozeTitle) },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw -> inputText = raw.filter { it.isDigit() }.take(3) },
                    label = { Text(strings.customSnoozeMinutesField) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val mins = inputText.toIntOrNull()?.coerceIn(1, 60) ?: 10
                        selectedSnoozeMinutes = mins
                        showCustomSnoozeDialog = false
                        onSnooze(mins)
                    }
                ) {
                    Text(strings.alarmSnooze)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomSnoozeDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun AlarmCallModeScreen(
    payload: ActiveAlarmPayload,
    strings: AppStrings,
    isMuted: Boolean,
    fallbackNotice: String?,
    onToggleMute: () -> Unit,
    onAnswerView: () -> Unit,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "call_pulse")
    val ring1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring1"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF151029), Color(0xFF2B1C59), Color(0xFF1A1233))
                )
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("call_mode_mute_button")
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isMuted) strings.unmuteLabel else strings.muteLabel,
                tint = Color.White.copy(alpha = 0.85f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 36.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = null,
                            tint = AlarmAcceptGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.callModeTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = strings.callModeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f)
                )

                Spacer(modifier = Modifier.height(36.dp))

                val hasCallPersonPhoto = remember(payload.personPhotoPath) {
                    !payload.personPhotoPath.isNullOrBlank() && File(payload.personPhotoPath).exists()
                }
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(ring1)
                            .clip(CircleShape)
                            .background(SoftPurplePrimary.copy(alpha = ringAlpha))
                    )
                    if (hasCallPersonPhoto && payload.personPhotoPath != null) {
                        Surface(
                            modifier = Modifier.size(120.dp),
                            shape = CircleShape,
                            border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.65f)),
                            shadowElevation = 12.dp
                        ) {
                            AsyncImage(
                                model = File(payload.personPhotoPath),
                                contentDescription = payload.personName ?: payload.alarmName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Surface(
                            modifier = Modifier.size(116.dp),
                            shape = CircleShape,
                            color = SoftPurplePrimary,
                            shadowElevation = 12.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = categoryIcon(payload.category),
                                    contentDescription = payload.alarmName,
                                    tint = Color.White,
                                    modifier = Modifier.size(52.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "“${payload.alarmName}”",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                if (!payload.personName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (!payload.personRelationship.isNullOrBlank()) {
                            "${payload.personName} · ${payload.personRelationship}"
                        } else {
                            payload.personName
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                }

                if (!fallbackNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = fallbackNotice,
                        style = MaterialTheme.typography.labelMedium,
                        color = AlarmAmber,
                        textAlign = TextAlign.Center
                    )
                }

                if (payload.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = payload.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp, start = 20.dp, end = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = AlarmDismissRed,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("call_mode_dismiss_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = strings.callModeDismiss,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.callModeDismiss,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = onAnswerView,
                        shape = CircleShape,
                        color = AlarmAcceptGreen,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("call_mode_answer_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = strings.callModeAnswer,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.callModeAnswer,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
