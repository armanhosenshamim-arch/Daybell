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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.domain.DateCalculator
import com.example.domain.DayDate
import com.example.localization.LocalAppStrings
import com.example.ui.DayBellUiState
import com.example.ui.components.AddEditNoteDialog
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.components.NoteItemCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlarmAmber
import java.util.Calendar

@Composable
fun EventDetailsScreen(
    event: SpecialDayEvent?,
    uiState: DayBellUiState,
    onToggleLanguage: () -> Unit,
    onNavigateBack: () -> Unit,
    onEdit: (SpecialDayEvent) -> Unit,
    onDelete: (Long) -> Unit,
    onToggleAlarm: (SpecialDayEvent, Boolean) -> Unit,
    onToggleFavorite: (SpecialDayEvent) -> Unit,
    onTestAlarm: (SpecialDayEvent) -> Unit,
    onOpenPerson: (PersonProfile) -> Unit,
    onSaveNote: (MemoryNote) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    if (event == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onNavigateBack) {
                Text(strings.cancel)
            }
        }
        return
    }

    val linkedPerson = uiState.personById(event.personId)
    val eventNotes = uiState.notesForEvent(event.id)
    val extraReminders = uiState.remindersForEvent(event.id)
    val nextDate = DateCalculator.nextOccurrenceDate(event)
    val daysUntil = DateCalculator.daysUntilNextOccurrence(event)
    val catColor = categoryColor(event.category)
    val catBg = categoryContainerColor(event.category)

    val nextReminderText = remember(event, extraReminders, strings.language) {
        val mainMillis = DateCalculator.nextMainAlarmMillis(event)
        val advMillis = DateCalculator.nextAdvanceAlarmMillis(event)
        val extraMillisList = extraReminders.mapNotNull { DateCalculator.nextReminderAlarmMillis(event, it) }
        val earliest = (listOfNotNull(mainMillis, advMillis) + extraMillisList).minOrNull()
        if (earliest == null) {
            strings.noReminderScheduled
        } else {
            val cal = Calendar.getInstance().apply { timeInMillis = earliest }
            val d = DayDate.fromEpochMillis(earliest)
            val h = cal.get(Calendar.HOUR_OF_DAY)
            val m = cal.get(Calendar.MINUTE)
            "${strings.formatDate(d, includeYear = true)} · ${strings.formatTime(h, m)}"
        }
    }

    val mediaDescription = remember(event, strings.language) {
        when (event.alarmMode) {
            SpecialDayAlarmMode.NO_ALARM -> strings.modeNoAlarm
            SpecialDayAlarmMode.BUILT_IN_ALARM -> strings.builtInSoundLabel(event.builtInSound)
            SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM ->
                event.customAudioName?.takeIf { it.isNotBlank() } ?: strings.customAudioBadge
            SpecialDayAlarmMode.VIDEO_ALARM -> buildString {
                append(strings.videoAlarmBadge)
                if (!event.videoName.isNullOrBlank()) {
                    append(": ")
                    append(event.videoName)
                }
                if (!event.videoAudioEnabled && event.bgMusicSourceType != SoundSourceType.NONE) {
                    append(" + ")
                    append(strings.bgMusicTitle)
                }
            }
        }
    }

    var showAddNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<MemoryNote?>(null) }
    var notePendingDelete by remember { mutableStateOf<MemoryNote?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("event_details_back")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.cancel)
                        }
                        Text(
                            text = strings.eventDetailsTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleFavorite(event) },
                            modifier = Modifier.testTag("event_details_favorite")
                        ) {
                            Icon(
                                imageVector = if (event.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = strings.favoriteToggleLabel,
                                tint = if (event.isFavorite) AlarmAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LanguageSwitchChip(onClick = onToggleLanguage)
                    }
                }
            }

            // Hero Event Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(catBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(event.category),
                                    contentDescription = null,
                                    tint = catColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.categoryLabel(event.category, event.customCategoryName),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = catColor
                                )
                                Text(
                                    text = event.localizedTitle(strings.language),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (daysUntil == 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                            ) {
                                Text(
                                    text = strings.formatCountdown(daysUntil),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (daysUntil == 0) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = if (nextDate != null) {
                                    strings.formatDate(nextDate, includeYear = true)
                                } else {
                                    strings.formatDate(event.month, event.dayOfMonth, event.year)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val desc = event.localizedDescription(strings.language)
                        if (desc.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Linked Person Card
            if (linkedPerson != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenPerson(linkedPerson) }
                            .testTag("event_details_person_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PersonAvatar(
                                name = linkedPerson.name,
                                photoPath = linkedPerson.photoPath,
                                size = 54.dp
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.linkedPersonTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = linkedPerson.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.relationshipDisplay(linkedPerson),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Reminder Preview & Alarm Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.reminderPreviewTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = event.isAlarmEnabled,
                                onCheckedChange = { onToggleAlarm(event, it) },
                                modifier = Modifier.testTag("event_details_alarm_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        EventDetailRow(
                            icon = Icons.Rounded.Alarm,
                            label = strings.alarmToggleLabel,
                            value = if (event.hasActiveMainAlarm) strings.alarmOn else strings.alarmOff
                        )
                        EventDetailRow(
                            icon = Icons.Rounded.Schedule,
                            label = strings.reminderTimeLabel,
                            value = strings.formatTime(event.alarmHour, event.alarmMinute)
                        )
                        EventDetailRow(
                            icon = Icons.Rounded.Repeat,
                            label = strings.repeatLabel,
                            value = strings.repeatLabel(event.repeatRule, event.customRepeatDays)
                        )
                        EventDetailRow(
                            icon = if (event.alarmMode == SpecialDayAlarmMode.VIDEO_ALARM) {
                                Icons.Rounded.Videocam
                            } else {
                                Icons.Rounded.MusicNote
                            },
                            label = strings.alarmSoundLabel,
                            value = mediaDescription
                        )
                        EventDetailRow(
                            icon = Icons.Rounded.Snooze,
                            label = strings.snoozeDurationTitle,
                            value = "${strings.formatNumber(event.snoozeMinutes)} ${strings.minutesShort}"
                        )
                        EventDetailRow(
                            icon = Icons.Rounded.NotificationsActive,
                            label = strings.nextReminderLabel,
                            value = nextReminderText
                        )

                        if (extraReminders.isNotEmpty()) {
                            EventDetailRow(
                                icon = Icons.Rounded.Event,
                                label = strings.extraRemindersTitle,
                                value = strings.formatNumber(extraReminders.size)
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        FilledTonalButton(
                            onClick = { onTestAlarm(event) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("event_details_test_alarm")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.testAlarmAction)
                        }
                    }
                }
            }

            // Personal Notes Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.notesTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    FilledTonalButton(
                        onClick = { showAddNoteDialog = true },
                        modifier = Modifier.testTag("event_add_note_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addNote)
                    }
                }
            }

            if (eventNotes.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.noNotesYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(eventNotes, key = { "enote_${it.id}" }) { note ->
                    NoteItemCard(
                        note = note,
                        onEdit = { editingNote = note },
                        onDelete = { notePendingDelete = note }
                    )
                }
            }

            // Edit & Delete Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onEdit(event) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("event_details_edit_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.edit)
                    }

                    if (!event.isBuiltIn) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("event_details_delete_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.delete)
                        }
                    }
                }
            }
        }
    }

    if (showAddNoteDialog) {
        AddEditNoteDialog(
            initialContent = "",
            isEditing = false,
            onDismiss = { showAddNoteDialog = false },
            onConfirm = { content ->
                onSaveNote(
                    MemoryNote(
                        personId = event.personId,
                        specialDayId = event.id,
                        content = content
                    )
                )
                showAddNoteDialog = false
            }
        )
    }

    editingNote?.let { target ->
        AddEditNoteDialog(
            initialContent = target.content,
            isEditing = true,
            onDismiss = { editingNote = null },
            onConfirm = { content ->
                onSaveNote(target.copy(content = content))
                editingNote = null
            }
        )
    }

    notePendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { notePendingDelete = null },
            title = { Text(strings.deleteNoteConfirmTitle) },
            text = { Text(strings.deleteNoteConfirmMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNote(target.id)
                        notePendingDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.confirmDelete)
                }
            },
            dismissButton = {
                TextButton(onClick = { notePendingDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text(strings.deleteConfirmMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(event.id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.confirmDelete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun EventDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
