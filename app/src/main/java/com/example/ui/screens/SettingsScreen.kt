package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.alarm.AlarmMediaManager
import com.example.alarm.AlarmNotifications
import com.example.alarm.AlarmScheduler
import com.example.data.backup.ImportBackupResult
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.SoundSourceType
import com.example.data.model.ThemeMode
import com.example.domain.DayDate
import com.example.localization.LocalAppStrings
import com.example.ui.DayBellUiState
import com.example.ui.theme.NationalEmerald
import com.example.ui.theme.ReligiousAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: DayBellUiState,
    alarmScheduler: AlarmScheduler,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetAlarmCallMode: (Boolean) -> Unit,
    onSetFullScreenAlarm: (Boolean) -> Unit,
    onSetSnoozeMinutes: (Int) -> Unit,
    onSetVibrate: (Boolean) -> Unit,
    onSetDefaultBuiltInSound: (BuiltInSound) -> Unit,
    onSetDefaultVideoAudio: (Boolean) -> Unit,
    onSetDefaultBgMusicType: (SoundSourceType) -> Unit,
    onSetDefaultBuiltInMusic: (BuiltInMusic) -> Unit,
    onPreviewAlarm: (forceCallMode: Boolean, previewVideo: Boolean, previewCustomSound: Boolean) -> Unit,
    onTestNotificationAlarm: () -> Unit,
    onRunDiagnostics: () -> Unit,
    onOpenBuiltIn: () -> Unit = {},
    onExportBackupJson: (onReady: (String) -> Unit) -> Unit = {},
    onBackupExportSuccess: () -> Unit = {},
    onBackupExportFailed: () -> Unit = {},
    onBackupReadFailed: () -> Unit = {},
    onImportBackupJson: (rawJson: String, onResult: (ImportBackupResult) -> Unit) -> Unit = { _, _ -> },
    onResetAppData: (onComplete: () -> Unit) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mediaManager = remember { AlarmMediaManager() }
    var playingSound by remember { mutableStateOf<BuiltInSound?>(null) }

    var hasNotifPerm by remember { mutableStateOf(AlarmNotifications.hasNotificationPermission(context)) }
    var canExactAlarm by remember { mutableStateOf(alarmScheduler.canScheduleExactAlarms()) }
    var canFullScreen by remember { mutableStateOf(AlarmNotifications.canUseFullScreenIntent(context)) }
    var ignoringBatteryOpt by remember { mutableStateOf(AlarmNotifications.isIgnoringBatteryOptimizations(context)) }

    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var importSummaryResult by remember { mutableStateOf<ImportBackupResult.Success?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var resetAcknowledgeChecked by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { mediaManager.stop() }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPerm = AlarmNotifications.hasNotificationPermission(context)
                canExactAlarm = alarmScheduler.canScheduleExactAlarms()
                canFullScreen = AlarmNotifications.canUseFullScreenIntent(context)
                ignoringBatteryOpt = AlarmNotifications.isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted || AlarmNotifications.hasNotificationPermission(context)
    }

    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val jsonToWrite = pendingExportJson
        pendingExportJson = null
        if (uri != null && jsonToWrite != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(jsonToWrite.toByteArray(Charsets.UTF_8))
                    stream.flush()
                } ?: error("Null output stream")
            }.onSuccess {
                onBackupExportSuccess()
            }.onFailure {
                onBackupExportFailed()
            }
        }
    }

    val importDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val readResult = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readBytes()
                    if (bytes.size > 10 * 1024 * 1024) error("File too large")
                    bytes.toString(Charsets.UTF_8)
                } ?: error("Null input stream")
            }
            readResult.onSuccess { text ->
                pendingImportJson = text
            }.onFailure {
                onBackupReadFailed()
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 1. Appearance (Light / Dark / System Default)
            item {
                SettingsCard {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.SettingsBrightness,
                        title = strings.appearanceSectionTitle
                    )
                    Text(
                        text = strings.appearanceSectionDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf(
                            Triple(ThemeMode.LIGHT, Icons.Rounded.LightMode, "settings_theme_light"),
                            Triple(ThemeMode.DARK, Icons.Rounded.DarkMode, "settings_theme_dark"),
                            Triple(ThemeMode.SYSTEM, Icons.Rounded.SettingsBrightness, "settings_theme_system")
                        )
                        modes.forEach { (mode, icon, tag) ->
                            val selected = uiState.preferences.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectThemeMode(mode) }
                                    .testTag(tag)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.themeModeLabel(mode),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Language
            item {
                SettingsCard {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Translate,
                        title = strings.languageSectionTitle
                    )
                    Text(
                        text = strings.languageSectionDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LanguageOptionCard(
                            label = strings.englishLabel,
                            selected = uiState.preferences.language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_lang_en")
                        )
                        LanguageOptionCard(
                            label = strings.banglaLabel,
                            selected = uiState.preferences.language == AppLanguage.BANGLA,
                            onClick = { onSelectLanguage(AppLanguage.BANGLA) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_lang_bn")
                        )
                    }
                }
            }

            // 3. Alarm (Behavior, Sound, Snooze & Reliability Permissions)
            item {
                SettingsCard {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Alarm,
                        title = strings.alarmSectionTitle
                    )

                    SettingsSwitchRow(
                        icon = Icons.Rounded.PhoneInTalk,
                        title = strings.alarmCallModeTitle,
                        subtitle = strings.alarmCallModeDesc,
                        checked = uiState.preferences.alarmCallMode,
                        onCheckedChange = onSetAlarmCallMode,
                        testTag = "settings_alarm_call_mode_switch"
                    )

                    SettingsSwitchRow(
                        icon = Icons.Rounded.Fullscreen,
                        title = strings.fullScreenAlarmTitle,
                        subtitle = strings.fullScreenAlarmDesc,
                        checked = uiState.preferences.fullScreenAlarmEnabled,
                        onCheckedChange = onSetFullScreenAlarm,
                        testTag = "settings_fullscreen_alarm_switch"
                    )

                    SettingsSwitchRow(
                        icon = Icons.Rounded.Vibration,
                        title = strings.vibrateTitle,
                        subtitle = strings.vibrateDesc,
                        checked = uiState.preferences.vibrateOnAlarm,
                        onCheckedChange = onSetVibrate
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onPreviewAlarm(false, false, false) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("preview_standard_alarm_button")
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.testAlarmButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = { onPreviewAlarm(true, false, false) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("preview_call_mode_button")
                        ) {
                            Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.testCallAlarmButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Snooze,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.snoozeDurationTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 30).forEach { mins ->
                                FilterChip(
                                    selected = uiState.preferences.snoozeMinutes == mins,
                                    onClick = { onSetSnoozeMinutes(mins) },
                                    label = { Text("${strings.formatNumber(mins)} ${strings.minutesShort}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.defaultSoundTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BuiltInSound.entries.forEach { sound ->
                                val selected = uiState.preferences.defaultBuiltInSound == sound
                                val isPlaying = playingSound == sound
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSetDefaultBuiltInSound(sound) },
                                    label = { Text(strings.builtInSoundLabel(sound)) },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = {
                                                if (isPlaying) {
                                                    mediaManager.stop()
                                                    playingSound = null
                                                } else {
                                                    playingSound = sound
                                                    mediaManager.playBuiltInSound(context, sound, loop = false) {
                                                        playingSound = null
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                contentDescription = strings.previewAlarm,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = strings.permissionsSubSectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    PermissionStatusRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = strings.notifPermTitle,
                        granted = hasNotifPerm,
                        grantedLabel = strings.grantedLabel,
                        neededLabel = strings.neededLabel,
                        grantButtonLabel = strings.grantButton,
                        onGrantClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )

                    PermissionStatusRow(
                        icon = Icons.Rounded.Alarm,
                        title = strings.exactAlarmPermTitle,
                        granted = canExactAlarm,
                        grantedLabel = strings.grantedLabel,
                        neededLabel = strings.neededLabel,
                        grantButtonLabel = strings.grantButton,
                        onGrantClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                    )
                                }
                            }
                        }
                    )

                    PermissionStatusRow(
                        icon = Icons.Rounded.Fullscreen,
                        title = strings.fullScreenPermTitle,
                        granted = canFullScreen,
                        grantedLabel = strings.grantedLabel,
                        neededLabel = strings.neededLabel,
                        grantButtonLabel = strings.grantButton,
                        onGrantClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                    )
                                }
                            }
                        }
                    )

                    // Battery Optimization guidance (uses ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS — Play compliant)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = if (ignoringBatteryOpt) NationalEmerald else ReligiousAmber
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = strings.batteryOptTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = if (ignoringBatteryOpt) strings.grantedLabel else strings.batteryOptRecommended,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ignoringBatteryOpt) NationalEmerald else ReligiousAmber
                                    )
                                }
                            }
                            Text(
                                text = strings.batteryOptDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.batteryOptOpenButton)
                            }
                        }
                    }

                    // Alarm Volume System Shortcut
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(text = strings.alarmVolumeTitle, style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                text = strings.alarmVolumeDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.openSoundSettings)
                            }
                        }
                    }

                    // Reboot Protection & Zero-Permission Media Note
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.rebootSafeTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = strings.rebootSafeDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = strings.mediaPickerNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 4. Video Alarm
            item {
                SettingsCard {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Videocam,
                        title = strings.videoAlarmSectionTitle
                    )

                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = strings.videoAudioTitle,
                        subtitle = if (uiState.preferences.defaultVideoAudioEnabled) {
                            strings.videoAudioOnDesc
                        } else {
                            strings.videoAudioOffDesc
                        },
                        checked = uiState.preferences.defaultVideoAudioEnabled,
                        onCheckedChange = onSetDefaultVideoAudio,
                        testTag = "settings_default_video_audio_switch"
                    )

                    AnimatedVisibility(visible = !uiState.preferences.defaultVideoAudioEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = strings.bgMusicTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    SoundSourceType.NONE to strings.bgMusicNone,
                                    SoundSourceType.BUILT_IN to strings.bgMusicBuiltIn
                                ).forEach { (type, label) ->
                                    FilterChip(
                                        selected = uiState.preferences.defaultBgMusicSourceType == type,
                                        onClick = { onSetDefaultBgMusicType(type) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                            if (uiState.preferences.defaultBgMusicSourceType == SoundSourceType.BUILT_IN) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BuiltInMusic.entries.forEach { music ->
                                        FilterChip(
                                            selected = uiState.preferences.defaultBuiltInMusic == music,
                                            onClick = { onSetDefaultBuiltInMusic(music) },
                                            label = { Text(strings.builtInMusicLabel(music)) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Backup & Restore + Reset App Data
            item {
                SettingsCard {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Backup,
                        title = strings.backupSectionTitle
                    )
                    Text(
                        text = strings.backupSectionDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.backupIncludedNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                onExportBackupJson { json ->
                                    pendingExportJson = json
                                    val today = DayDate.today()
                                    val filename = "daybell_backup_%04d-%02d-%02d.json".format(
                                        today.year,
                                        today.month,
                                        today.dayOfMonth
                                    )
                                    exportDocumentLauncher.launch(filename)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_export_backup_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.exportBackupButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = {
                                importDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_import_backup_button")
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.importBackupButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedButton(
                        onClick = {
                            resetAcknowledgeChecked = false
                            showResetConfirmDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_reset_data_button")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.resetAppDataButton)
                    }
                }
            }

            // 6. About & Privacy & Built-in Special Days
            item {
                SettingsCard {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Info,
                        title = strings.aboutSectionTitle
                    )
                    Text(
                        text = "${strings.appName} · ${strings.appVersionLabel} ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.aboutDayBellDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.privacyLocalDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_privacy_button")
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.privacyButtonTitle)
                    }
                    FilledTonalButton(
                        onClick = onOpenBuiltIn,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_open_builtin_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.builtInTitle)
                    }
                }
            }

            // 7. Debug-only "Test All Alarms" & Reliability Self-Check
            if (BuildConfig.DEBUG) {
                item {
                    SettingsCard {
                        SettingsSectionHeader(
                            icon = Icons.Rounded.BugReport,
                            title = strings.testAllAlarmsTitle
                        )
                        Text(
                            text = strings.testAllAlarmsDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onPreviewAlarm(false, false, false) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.testNormalAlarmBtn)
                            }
                            OutlinedButton(
                                onClick = { onPreviewAlarm(true, false, false) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.testRepeatingAlarmBtn)
                            }
                            OutlinedButton(
                                onClick = { onPreviewAlarm(false, true, false) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.testVideoAlarmBtn)
                            }
                            OutlinedButton(
                                onClick = { onPreviewAlarm(false, false, true) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.testCustomSoundAlarmBtn)
                            }
                            OutlinedButton(
                                onClick = onTestNotificationAlarm,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.testNotificationAlarmBtn)
                            }
                            FilledTonalButton(
                                onClick = onRunDiagnostics,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("settings_run_diagnostics_button")
                            ) {
                                Text(strings.testDiagnosticsBtn)
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirm Import Backup Dialog
    if (pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            icon = { Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(strings.importConfirmTitle) },
            text = {
                Text(
                    text = strings.importConfirmMessage,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val json = pendingImportJson ?: return@Button
                        pendingImportJson = null
                        onImportBackupJson(json) { result ->
                            if (result is ImportBackupResult.Success) {
                                importSummaryResult = result
                            }
                        }
                    }
                ) {
                    Text(strings.importConfirmAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Post-Import Result Summary Dialog
    importSummaryResult?.let { summary ->
        val summaryText = strings.importSuccessSummaryFormat
            .replace("{p}", strings.formatNumber(summary.peopleCount))
            .replace("{e}", strings.formatNumber(summary.eventsCount))
            .replace("{a}", strings.formatNumber(summary.alarmsCount))
            .replace("{n}", strings.formatNumber(summary.notesCount))
        AlertDialog(
            onDismissRequest = { importSummaryResult = null },
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NationalEmerald) },
            title = { Text(strings.importSuccessTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = summaryText, style = MaterialTheme.typography.bodyMedium)
                    if (summary.unavailableMediaCount > 0) {
                        Text(
                            text = strings.importMissingMediaNoteFormat.replace(
                                "{m}",
                                strings.formatNumber(summary.unavailableMediaCount)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ReligiousAmber
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { importSummaryResult = null }) {
                    Text(strings.closeButton)
                }
            }
        )
    }

    // Strong Confirmation Dialog for Reset App Data
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(strings.resetConfirmTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.resetConfirmMessage,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { resetAcknowledgeChecked = !resetAcknowledgeChecked }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = resetAcknowledgeChecked,
                            onCheckedChange = { resetAcknowledgeChecked = it },
                            modifier = Modifier.testTag("reset_acknowledge_checkbox")
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.resetAcknowledgeLabel,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        resetAcknowledgeChecked = false
                        onResetAppData {}
                    },
                    enabled = resetAcknowledgeChecked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("reset_confirm_delete_button")
                ) {
                    Text(strings.resetConfirmAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Privacy & Data Protection Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = { Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(strings.privacyDialogTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrivacyPointBlock(
                        title = strings.privacyPointLocalTitle,
                        body = strings.privacyPointLocalDesc
                    )
                    PrivacyPointBlock(
                        title = strings.privacyPointMediaTitle,
                        body = strings.privacyPointMediaDesc
                    )
                    PrivacyPointBlock(
                        title = strings.privacyPointPermsTitle,
                        body = strings.privacyPointPermsDesc
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(strings.closeButton)
                }
            }
        )
    }
}

@Composable
private fun PrivacyPointBlock(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsCard(
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
private fun LanguageOptionCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    granted: Boolean,
    grantedLabel: String,
    neededLabel: String,
    grantButtonLabel: String,
    onGrantClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = if (granted) NationalEmerald else ReligiousAmber,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (granted) grantedLabel else neededLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (granted) NationalEmerald else ReligiousAmber
                )
            }
        }
        if (!granted) {
            TextButton(onClick = onGrantClick) {
                Text(grantButtonLabel)
            }
        }
    }
}
