package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayEvent
import com.example.localization.LocalAppStrings
import com.example.ui.DayBellUiState
import com.example.ui.components.AddEditNoteDialog
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.components.NoteItemCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SpecialDayCard
import com.example.ui.theme.AlarmAmber

@Composable
fun PersonDetailScreen(
    person: PersonProfile?,
    uiState: DayBellUiState,
    onToggleLanguage: () -> Unit,
    onNavigateBack: () -> Unit,
    onEditPerson: (PersonProfile) -> Unit,
    onDeletePerson: (Long) -> Unit,
    onToggleFavorite: (PersonProfile) -> Unit,
    onAddSpecialDayForPerson: (Long) -> Unit,
    onEventClick: (SpecialDayEvent) -> Unit,
    onToggleEventAlarm: (SpecialDayEvent, Boolean) -> Unit,
    onSaveNote: (MemoryNote) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    if (person == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onNavigateBack) {
                Text(strings.cancel)
            }
        }
        return
    }

    val personEvents = uiState.eventsForPerson(person.id)
    val personNotes = uiState.notesForPerson(person.id)

    var editingNote by remember { mutableStateOf<MemoryNote?>(null) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var notePendingDelete by remember { mutableStateOf<MemoryNote?>(null) }
    var showDeletePersonConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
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
                            modifier = Modifier.testTag("person_detail_back")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.cancel)
                        }
                        Text(
                            text = person.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleFavorite(person) },
                            modifier = Modifier.testTag("person_detail_favorite")
                        ) {
                            Icon(
                                imageVector = if (person.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = strings.favoriteToggleLabel,
                                tint = if (person.isFavorite) AlarmAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LanguageSwitchChip(onClick = onToggleLanguage)
                    }
                }
            }

            // Hero Profile Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PersonAvatar(
                            name = person.name,
                            photoPath = person.photoPath,
                            size = 92.dp
                        )
                        Text(
                            text = person.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.relationshipDisplay(person),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Text(
                            text = "${strings.specialDaysCountFormat.replace("{n}", strings.formatNumber(personEvents.size))} · ${strings.notesCountFormat.replace("{n}", strings.formatNumber(personNotes.size))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onEditPerson(person) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("person_detail_edit")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.edit)
                            }
                            FilledTonalButton(
                                onClick = { onAddSpecialDayForPerson(person.id) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("person_detail_add_event")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.addSpecialDay, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Multiple Special Days Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.personSpecialDaysTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = strings.formatNumber(personEvents.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (personEvents.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.noPersonSpecialDays,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(personEvents, key = { "pe_${it.id}" }) { event ->
                    SpecialDayCard(
                        event = event,
                        linkedPerson = person,
                        onClick = { onEventClick(event) },
                        onToggleAlarm = { enabled -> onToggleEventAlarm(event, enabled) }
                    )
                }
            }

            // Unlimited Personal Notes Section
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
                        modifier = Modifier.testTag("person_add_note_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addNote)
                    }
                }
            }

            if (personNotes.isEmpty()) {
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
                items(personNotes, key = { "pnote_${it.id}" }) { note ->
                    NoteItemCard(
                        note = note,
                        onEdit = { editingNote = note },
                        onDelete = { notePendingDelete = note }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = { showDeletePersonConfirm = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.deletePerson)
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
                onSaveNote(MemoryNote(personId = person.id, content = content))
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

    if (showDeletePersonConfirm) {
        AlertDialog(
            onDismissRequest = { showDeletePersonConfirm = false },
            title = { Text(strings.deletePersonConfirmTitle) },
            text = { Text(strings.deletePersonConfirmMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeletePersonConfirm = false
                        onDeletePerson(person.id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.confirmDelete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePersonConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
