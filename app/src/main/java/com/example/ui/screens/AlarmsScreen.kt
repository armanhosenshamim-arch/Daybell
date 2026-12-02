package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AlarmRepeatType
import com.example.data.model.CustomAlarm
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.localization.LocalAppStrings
import com.example.ui.DayBellUiState
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.components.TopSettingsIconButton
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.categoryIcon

@Composable
fun AlarmsScreen(
    uiState: DayBellUiState,
    onToggleLanguage: () -> Unit,
    onCreateAlarm: () -> Unit,
    onEditCustomAlarm: (CustomAlarm) -> Unit,
    onToggleCustomAlarm: (CustomAlarm, Boolean) -> Unit,
    onPreviewCustomAlarm: (CustomAlarm) -> Unit,
    onEditSpecialDay: (SpecialDayEvent) -> Unit,
    onToggleSpecialDayAlarm: (SpecialDayEvent, Boolean) -> Unit,
    onPreviewSpecialDayAlarm: (SpecialDayEvent) -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val specialDayAlarms = uiState.activeEvents.filter { it.alarmMode != SpecialDayAlarmMode.NO_ALARM }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.alarmsTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.alarmsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (onOpenSettings != null) {
                            TopSettingsIconButton(onClick = onOpenSettings)
                        }
                        LanguageSwitchChip(onClick = onToggleLanguage)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.customAlarmsSection,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = strings.formatNumber(uiState.customAlarms.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (uiState.customAlarms.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = strings.noAlarmsYet,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.noAlarmsSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            FilledTonalButton(
                                onClick = onCreateAlarm,
                                modifier = Modifier.testTag("empty_create_alarm_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.createAlarm)
                            }
                        }
                    }
                }
            } else {
                items(uiState.customAlarms, key = { "calarm_${it.id}" }) { alarm ->
                    CustomAlarmCard(
                        alarm = alarm,
                        onClick = { onEditCustomAlarm(alarm) },
                        onToggle = { enabled -> onToggleCustomAlarm(alarm, enabled) },
                        onPreview = { onPreviewCustomAlarm(alarm) }
                    )
                }
            }

            if (specialDayAlarms.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.specialDayAlarmsSection,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = strings.formatNumber(specialDayAlarms.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                items(specialDayAlarms, key = { "sd_alarm_${it.id}" }) { event ->
                    val extraCount = uiState.remindersForEvent(event.id).size
                    SpecialDayAlarmCard(
                        event = event,
                        extraReminderCount = extraCount,
                        onClick = { onEditSpecialDay(event) },
                        onToggle = { enabled -> onToggleSpecialDayAlarm(event, enabled) },
                        onPreview = { onPreviewSpecialDayAlarm(event) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomAlarmCard(
    alarm: CustomAlarm,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onPreview: () -> Unit
) {
    val strings = LocalAppStrings.current
    val hasVideo = alarm.isVideoAlarm && !alarm.videoUri.isNullOrBlank()
    val hasCustomAudio = alarm.soundSourceType == SoundSourceType.CUSTOM_AUDIO && !alarm.customAudioUri.isNullOrBlank()

    val mediaSummary = when {
        hasVideo -> alarm.videoName?.takeIf { it.isNotBlank() }?.let { "${strings.videoAlarmBadge}: $it" }
            ?: strings.videoAlarmBadge
        hasCustomAudio -> alarm.customAudioName?.takeIf { it.isNotBlank() } ?: strings.customAudioBadge
        else -> "${strings.soundLabelPrefix} ${strings.builtInSoundLabel(alarm.builtInSound)}"
    }

    val scheduleSummary = buildString {
        append(strings.formatTime(alarm.hour, alarm.minute))
        append(" • ")
        if (alarm.repeatType == AlarmRepeatType.ONCE) {
            append(strings.formatDate(alarm.month, alarm.dayOfMonth, alarm.year))
        } else {
            append(strings.alarmRepeatLabel(alarm.repeatType, alarm.selectedWeekdaysSet()))
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (alarm.isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("custom_alarm_card_${alarm.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (hasVideo) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        hasVideo -> Icons.Rounded.Videocam
                        hasCustomAudio -> Icons.Rounded.AudioFile
                        else -> Icons.Rounded.NotificationsActive
                    },
                    contentDescription = alarm.name,
                    tint = if (hasVideo) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alarm.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = scheduleSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = mediaSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onPreview,
                modifier = Modifier.testTag("preview_custom_alarm_${alarm.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = strings.previewAlarm,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("custom_alarm_switch_${alarm.id}")
            )
        }
    }
}

@Composable
private fun SpecialDayAlarmCard(
    event: SpecialDayEvent,
    extraReminderCount: Int,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onPreview: () -> Unit
) {
    val strings = LocalAppStrings.current
    val catColor = categoryColor(event.category)
    val catBg = categoryContainerColor(event.category)
    val isVideo = event.alarmMode == SpecialDayAlarmMode.VIDEO_ALARM
    val isCustomAudio = event.alarmMode == SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM

    val mediaLabel = when {
        isVideo -> event.videoName?.takeIf { it.isNotBlank() }?.let { "${strings.videoAlarmBadge}: $it" }
            ?: strings.videoAlarmBadge
        isCustomAudio -> event.customAudioName?.takeIf { it.isNotBlank() } ?: strings.customAudioBadge
        else -> "${strings.soundLabelPrefix} ${strings.builtInSoundLabel(event.builtInSound)}"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(catBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVideo) Icons.Rounded.Videocam else categoryIcon(event.category),
                    contentDescription = null,
                    tint = catColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.localizedTitle(strings.language),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${strings.formatTime(event.alarmHour, event.alarmMinute)} • ${strings.repeatLabel(event.repeatRule, event.customRepeatDays)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val extraSuffix = if (extraReminderCount > 0) {
                    " (+${strings.formatNumber(extraReminderCount)})"
                } else ""
                Text(
                    text = "$mediaLabel$extraSuffix",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onPreview) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = strings.previewAlarm,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Switch(
                checked = event.isAlarmEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
