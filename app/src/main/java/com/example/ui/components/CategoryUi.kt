package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.EventCategory
import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayEvent
import com.example.domain.DateCalculator
import com.example.localization.LocalAppStrings
import com.example.ui.theme.AlarmAmber
import com.example.ui.theme.AnniversaryPurple
import com.example.ui.theme.AnniversaryPurpleBg
import com.example.ui.theme.AnniversaryPurpleBgDark
import com.example.ui.theme.BirthdayRose
import com.example.ui.theme.BirthdayRoseBg
import com.example.ui.theme.BirthdayRoseBgDark
import com.example.ui.theme.CelebrationOrange
import com.example.ui.theme.CelebrationOrangeBg
import com.example.ui.theme.CelebrationOrangeBgDark
import com.example.ui.theme.CustomViolet
import com.example.ui.theme.CustomVioletBg
import com.example.ui.theme.CustomVioletBgDark
import com.example.ui.theme.FamilyTeal
import com.example.ui.theme.FamilyTealBg
import com.example.ui.theme.FamilyTealBgDark
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LovePink
import com.example.ui.theme.LovePinkBg
import com.example.ui.theme.LovePinkBgDark
import com.example.ui.theme.NationalEmerald
import com.example.ui.theme.NationalEmeraldBg
import com.example.ui.theme.NationalEmeraldBgDark
import com.example.ui.theme.PersonalBlue
import com.example.ui.theme.PersonalBlueBg
import com.example.ui.theme.PersonalBlueBgDark
import com.example.ui.theme.ReligiousAmber
import com.example.ui.theme.ReligiousAmberBg
import com.example.ui.theme.ReligiousAmberBgDark
import java.io.File

fun categoryIcon(category: EventCategory): ImageVector = when (category) {
    EventCategory.BIRTHDAY -> Icons.Rounded.Cake
    EventCategory.LOVE_RELATIONSHIP -> Icons.Rounded.Favorite
    EventCategory.ANNIVERSARY -> Icons.Rounded.VolunteerActivism
    EventCategory.FAMILY -> Icons.Rounded.Groups
    EventCategory.CELEBRATION -> Icons.Rounded.Celebration
    EventCategory.NATIONAL -> Icons.Rounded.Flag
    EventCategory.RELIGIOUS -> Icons.Rounded.AutoAwesome
    EventCategory.PERSONAL -> Icons.Rounded.Star
    EventCategory.CUSTOM -> Icons.Rounded.Event
}

fun categoryColor(category: EventCategory): Color = when (category) {
    EventCategory.BIRTHDAY -> BirthdayRose
    EventCategory.LOVE_RELATIONSHIP -> LovePink
    EventCategory.ANNIVERSARY -> AnniversaryPurple
    EventCategory.FAMILY -> FamilyTeal
    EventCategory.CELEBRATION -> CelebrationOrange
    EventCategory.NATIONAL -> NationalEmerald
    EventCategory.RELIGIOUS -> ReligiousAmber
    EventCategory.PERSONAL -> PersonalBlue
    EventCategory.CUSTOM -> CustomViolet
}

@Composable
fun categoryContainerColor(category: EventCategory): Color {
    val isDark = LocalIsDarkTheme.current
    return when (category) {
        EventCategory.BIRTHDAY -> if (isDark) BirthdayRoseBgDark else BirthdayRoseBg
        EventCategory.LOVE_RELATIONSHIP -> if (isDark) LovePinkBgDark else LovePinkBg
        EventCategory.ANNIVERSARY -> if (isDark) AnniversaryPurpleBgDark else AnniversaryPurpleBg
        EventCategory.FAMILY -> if (isDark) FamilyTealBgDark else FamilyTealBg
        EventCategory.CELEBRATION -> if (isDark) CelebrationOrangeBgDark else CelebrationOrangeBg
        EventCategory.NATIONAL -> if (isDark) NationalEmeraldBgDark else NationalEmeraldBg
        EventCategory.RELIGIOUS -> if (isDark) ReligiousAmberBgDark else ReligiousAmberBg
        EventCategory.PERSONAL -> if (isDark) PersonalBlueBgDark else PersonalBlueBg
        EventCategory.CUSTOM -> if (isDark) CustomVioletBgDark else CustomVioletBg
    }
}

@Composable
fun TopSettingsIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .testTag("nav_settings")
    ) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = strings.navSettings,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LanguageSwitchChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier.testTag("language_switch_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = strings.languageSectionTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = strings.switchLanguageLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun PersonAvatar(
    name: String,
    photoPath: String?,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val hasValidPhoto = remember(photoPath) {
        !photoPath.isNullOrBlank() && File(photoPath).exists()
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (hasValidPhoto && photoPath != null) {
            AsyncImage(
                model = File(photoPath),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString()
            if (!initial.isNullOrBlank()) {
                Text(
                    text = initial,
                    style = if (size >= 72.dp) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = name,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(size * 0.55f)
                )
            }
        }
    }
}

@Composable
fun SpecialDayCard(
    event: SpecialDayEvent,
    onClick: () -> Unit,
    onToggleAlarm: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    highlightToday: Boolean = false,
    linkedPerson: PersonProfile? = null
) {
    val strings = LocalAppStrings.current
    val nextDate = DateCalculator.nextOccurrenceDate(event)
    val daysUntil = DateCalculator.daysUntilNextOccurrence(event)
    val catColor = categoryColor(event.category)
    val catBg = categoryContainerColor(event.category)
    val hasPersonPhoto = remember(linkedPerson?.photoPath) {
        !linkedPerson?.photoPath.isNullOrBlank() && File(linkedPerson!!.photoPath!!).exists()
    }

    val containerColor by animateColorAsState(
        targetValue = if (highlightToday) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "card_bg"
    )

    val borderColor = if (highlightToday) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (highlightToday) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (linkedPerson != null && hasPersonPhoto) {
                Box(modifier = Modifier.size(50.dp)) {
                    PersonAvatar(
                        name = linkedPerson.name,
                        photoPath = linkedPerson.photoPath,
                        size = 48.dp
                    )
                    Surface(
                        shape = CircleShape,
                        color = catBg,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIcon(event.category),
                                contentDescription = null,
                                tint = catColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(catBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(event.category),
                        contentDescription = strings.categoryLabel(event.category, event.customCategoryName),
                        tint = catColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = event.localizedTitle(strings.language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (event.isFavorite) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = strings.favoritesFilterLabel,
                            tint = AlarmAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                val subtitle = buildString {
                    if (linkedPerson != null) {
                        append(linkedPerson.name)
                        val desc = event.localizedDescription(strings.language)
                        if (desc.isNotBlank()) {
                            append(" · ")
                            append(desc)
                        }
                    } else {
                        append(event.localizedDescription(strings.language))
                    }
                }
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (daysUntil == 0) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    val dateText = if (nextDate != null) {
                        strings.formatDate(nextDate, includeYear = false)
                    } else {
                        strings.formatDate(event.month, event.dayOfMonth, null)
                    }

                    Text(
                        text = "$dateText · ${strings.formatTime(event.alarmHour, event.alarmMinute)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = event.isAlarmEnabled,
                    onCheckedChange = onToggleAlarm,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("alarm_switch_${event.id}")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (event.isAlarmEnabled) Icons.Rounded.Alarm else Icons.Rounded.AlarmOff,
                        contentDescription = null,
                        tint = if (event.isAlarmEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (event.isAlarmEnabled) strings.alarmOn else strings.alarmOff,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (event.isAlarmEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteItemCard(
    note: MemoryNote,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.StickyNote2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = strings.editNote,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.delete,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddEditNoteDialog(
    initialContent: String,
    isEditing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var text by remember(initialContent) { mutableStateOf(initialContent) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) strings.editNote else strings.addNote) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    if (showError && it.isNotBlank()) showError = false
                },
                placeholder = { Text(strings.notePlaceholder) },
                isError = showError,
                supportingText = if (showError) {
                    { Text(strings.noteRequiredError) }
                } else null,
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_editor_input")
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = text.trim()
                    if (trimmed.isEmpty()) {
                        showError = true
                    } else {
                        onConfirm(trimmed)
                    }
                },
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text(strings.saveNote)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
