package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Star
import com.example.data.local.UserPreferences
import com.example.data.model.AdvanceReminder
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.EventCategory
import com.example.data.model.PersonProfile
import com.example.data.model.RepeatRule
import com.example.data.model.SoundSourceType
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.domain.DayDate
import com.example.localization.LocalAppStrings
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SoundPickerSection
import com.example.ui.components.VideoAndMusicSection
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlarmAmber
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditEventScreen(
    existingEvent: SpecialDayEvent?,
    existingReminders: List<SpecialDayReminder>,
    initialDate: DayDate,
    people: List<PersonProfile>,
    initialPersonId: Long? = null,
    defaultPreferences: UserPreferences = UserPreferences(),
    onAddPersonQuick: (() -> Unit)? = null,
    onToggleLanguage: () -> Unit,
    onNavigateBack: () -> Unit,
    onSave: (
        event: SpecialDayEvent,
        reminders: List<SpecialDayReminder>,
        deletedReminderIds: List<Long>
    ) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isEditing = existingEvent != null

    var title by remember(existingEvent) {
        mutableStateOf(
            existingEvent?.let {
                if (strings.language == AppLanguage.BANGLA && it.titleBn.isNotBlank()) it.titleBn else it.title
            } ?: ""
        )
    }
    var description by remember(existingEvent) {
        mutableStateOf(
            existingEvent?.let {
                if (strings.language == AppLanguage.BANGLA && it.descriptionBn.isNotBlank()) it.descriptionBn else it.description
            } ?: ""
        )
    }
    var selectedYear by remember(existingEvent, initialDate) {
        mutableIntStateOf(existingEvent?.year ?: initialDate.year)
    }
    var selectedMonth by remember(existingEvent, initialDate) {
        mutableIntStateOf(existingEvent?.month ?: initialDate.month)
    }
    var selectedDay by remember(existingEvent, initialDate) {
        mutableIntStateOf(existingEvent?.dayOfMonth ?: initialDate.dayOfMonth)
    }
    var category by remember(existingEvent) {
        mutableStateOf(existingEvent?.category ?: EventCategory.BIRTHDAY)
    }
    var customCategoryName by remember(existingEvent) {
        mutableStateOf(existingEvent?.customCategoryName ?: "")
    }
    var selectedPersonId by remember(existingEvent, initialPersonId) {
        mutableStateOf(existingEvent?.personId ?: initialPersonId?.takeIf { it > 0L })
    }
    var isFavorite by remember(existingEvent) {
        mutableStateOf(existingEvent?.isFavorite ?: false)
    }
    var alarmHour by remember(existingEvent) {
        mutableIntStateOf(existingEvent?.alarmHour ?: 8)
    }
    var alarmMinute by remember(existingEvent) {
        mutableIntStateOf(existingEvent?.alarmMinute ?: 0)
    }
    var isAlarmEnabled by remember(existingEvent) {
        mutableStateOf(existingEvent?.isAlarmEnabled ?: true)
    }
    var alarmMode by remember(existingEvent) {
        mutableStateOf(
            existingEvent?.let {
                if (!it.isAlarmEnabled) SpecialDayAlarmMode.NO_ALARM else it.alarmMode
            } ?: SpecialDayAlarmMode.BUILT_IN_ALARM
        )
    }
    var builtInSound by remember(existingEvent, defaultPreferences) {
        mutableStateOf(existingEvent?.builtInSound ?: defaultPreferences.defaultBuiltInSound)
    }
    var customAudioUri by remember(existingEvent) { mutableStateOf(existingEvent?.customAudioUri) }
    var customAudioName by remember(existingEvent) { mutableStateOf(existingEvent?.customAudioName) }
    var videoUri by remember(existingEvent) { mutableStateOf(existingEvent?.videoUri) }
    var videoName by remember(existingEvent) { mutableStateOf(existingEvent?.videoName) }
    var videoAudioEnabled by remember(existingEvent, defaultPreferences) {
        mutableStateOf(existingEvent?.videoAudioEnabled ?: defaultPreferences.defaultVideoAudioEnabled)
    }
    var bgMusicSourceType by remember(existingEvent, defaultPreferences) {
        mutableStateOf(existingEvent?.bgMusicSourceType ?: defaultPreferences.defaultBgMusicSourceType)
    }
    var builtInMusic by remember(existingEvent, defaultPreferences) {
        mutableStateOf(existingEvent?.builtInMusic ?: defaultPreferences.defaultBuiltInMusic)
    }
    var bgMusicUri by remember(existingEvent) { mutableStateOf(existingEvent?.bgMusicUri) }
    var bgMusicName by remember(existingEvent) { mutableStateOf(existingEvent?.bgMusicName) }
    var snoozeMinutes by remember(existingEvent, defaultPreferences) {
        mutableIntStateOf(existingEvent?.snoozeMinutes ?: defaultPreferences.snoozeMinutes)
    }

    var repeatRule by remember(existingEvent) {
        mutableStateOf(existingEvent?.repeatRule ?: RepeatRule.YEARLY)
    }
    var customRepeatDaysText by remember(existingEvent) {
        mutableStateOf((existingEvent?.customRepeatDays ?: 30).toString())
    }
    var advanceReminder by remember(existingEvent) {
        mutableStateOf(existingEvent?.advanceReminder ?: AdvanceReminder.NONE)
    }
    var customAdvanceDaysText by remember(existingEvent) {
        mutableStateOf((existingEvent?.customAdvanceDays ?: 2).toString())
    }

    val localReminders = remember(existingEvent?.id) {
        mutableStateListOf<SpecialDayReminder>().apply { addAll(existingReminders) }
    }
    val deletedReminderIds = remember(existingEvent?.id) {
        mutableStateListOf<Long>()
    }
    var editingReminderPair by remember { mutableStateOf<Pair<Int?, SpecialDayReminder>?>(null) }

    LaunchedEffect(strings.language, existingEvent?.id) {
        if (existingEvent != null && existingEvent.isBuiltIn) {
            title = existingEvent.localizedTitle(strings.language)
            description = existingEvent.localizedDescription(strings.language)
        }
    }

    var showNameError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top App Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("add_edit_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.cancel
                        )
                    }
                    Text(
                        text = if (isEditing) strings.editSpecialDay else strings.addSpecialDay,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                LanguageSwitchChip(onClick = onToggleLanguage)
            }

            // Event Name & Why Special Card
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
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (showNameError && it.isNotBlank()) showNameError = false
                        },
                        label = { Text(strings.eventNameLabel) },
                        placeholder = { Text(strings.eventNamePlaceholder) },
                        isError = showNameError,
                        supportingText = if (showNameError) {
                            { Text(strings.nameRequiredError) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("event_name_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(strings.whySpecialLabel) },
                        placeholder = { Text(strings.whySpecialPlaceholder) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("event_description_input")
                    )
                }
            }

            // Date & Reminder Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showDatePicker = true }
                        .testTag("event_date_picker_button")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.formatDate(selectedMonth, selectedDay, selectedYear),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showTimePicker = true }
                        .testTag("event_time_picker_button")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.reminderTimeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.formatTime(alarmHour, alarmMinute),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Optional Person Link Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.linkPersonLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (onAddPersonQuick != null) {
                            TextButton(
                                onClick = onAddPersonQuick,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.addPerson, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedPersonId == null,
                            onClick = { selectedPersonId = null },
                            label = { Text(strings.noPersonLinked) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        people.forEach { person ->
                            FilterChip(
                                selected = selectedPersonId == person.id,
                                onClick = { selectedPersonId = person.id },
                                leadingIcon = {
                                    PersonAvatar(
                                        name = person.name,
                                        photoPath = person.photoPath,
                                        size = 20.dp
                                    )
                                },
                                label = { Text(person.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Category Selection
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.categoryLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EventCategory.entries.forEach { cat ->
                            val selected = category == cat
                            FilterChip(
                                selected = selected,
                                onClick = { category = cat },
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIcon(cat),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(strings.categoryLabel(cat)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    AnimatedVisibility(visible = category == EventCategory.CUSTOM) {
                        OutlinedTextField(
                            value = customCategoryName,
                            onValueChange = { customCategoryName = it },
                            label = { Text(strings.customCategoryNameLabel) },
                            placeholder = { Text(strings.customCategoryNamePlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_category_name_input")
                        )
                    }
                }
            }

            // Favorite Toggle Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = AlarmAmber
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.favoriteToggleLabel, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = strings.favoriteToggleDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        modifier = Modifier.testTag("event_favorite_switch")
                    )
                }
            }

            // Phase 2: Special Day Alarm Mode Selector
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.alarmToggleLabel, style = MaterialTheme.typography.titleMedium)
                            Text(
                                strings.alarmToggleSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isAlarmEnabled && alarmMode != SpecialDayAlarmMode.NO_ALARM,
                            onCheckedChange = { checked ->
                                isAlarmEnabled = checked
                                alarmMode = if (checked) {
                                    if (alarmMode == SpecialDayAlarmMode.NO_ALARM) {
                                        SpecialDayAlarmMode.BUILT_IN_ALARM
                                    } else {
                                        alarmMode
                                    }
                                } else {
                                    SpecialDayAlarmMode.NO_ALARM
                                }
                            },
                            modifier = Modifier.testTag("form_alarm_switch")
                        )
                    }

                    Text(
                        text = strings.specialDayAlarmModeTitle,
                        style = MaterialTheme.typography.titleSmall
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpecialDayAlarmMode.entries.forEach { mode ->
                            FilterChip(
                                selected = alarmMode == mode,
                                onClick = {
                                    alarmMode = mode
                                    isAlarmEnabled = mode != SpecialDayAlarmMode.NO_ALARM
                                },
                                label = { Text(strings.specialDayAlarmModeLabel(mode)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    AnimatedVisibility(visible = alarmMode != SpecialDayAlarmMode.NO_ALARM) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.snoozeDurationTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(5, 10, 15, 30).forEach { mins ->
                                    FilterChip(
                                        selected = snoozeMinutes == mins,
                                        onClick = { snoozeMinutes = mins },
                                        label = { Text("${strings.formatNumber(mins)} ${strings.minutesShort}") },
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

            // Conditional Sound / Video picker based on SpecialDayAlarmMode
            AnimatedVisibility(visible = alarmMode == SpecialDayAlarmMode.VIDEO_ALARM) {
                VideoAndMusicSection(
                    showVideoToggle = false,
                    isVideoAlarm = true,
                    onToggleVideoAlarm = {},
                    videoUri = videoUri,
                    videoName = videoName,
                    onSelectVideo = { uri, vName ->
                        videoUri = uri
                        videoName = vName
                    },
                    onClearVideo = {
                        videoUri = null
                        videoName = null
                    },
                    videoAudioEnabled = videoAudioEnabled,
                    onToggleVideoAudio = { videoAudioEnabled = it },
                    bgMusicSourceType = bgMusicSourceType,
                    builtInMusic = builtInMusic,
                    bgMusicUri = bgMusicUri,
                    bgMusicName = bgMusicName,
                    onSelectBgMusicType = { bgMusicSourceType = it },
                    onSelectBuiltInMusic = {
                        bgMusicSourceType = SoundSourceType.BUILT_IN
                        builtInMusic = it
                    },
                    onSelectCustomBgMusic = { uri, mName ->
                        bgMusicSourceType = SoundSourceType.CUSTOM_AUDIO
                        bgMusicUri = uri
                        bgMusicName = mName
                    }
                )
            }

            AnimatedVisibility(
                visible = alarmMode == SpecialDayAlarmMode.BUILT_IN_ALARM ||
                    alarmMode == SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM
            ) {
                SoundPickerSection(
                    soundSourceType = if (alarmMode == SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM) {
                        SoundSourceType.CUSTOM_AUDIO
                    } else {
                        SoundSourceType.BUILT_IN
                    },
                    builtInSound = builtInSound,
                    customAudioUri = customAudioUri,
                    customAudioName = customAudioName,
                    onSelectBuiltIn = { sound ->
                        builtInSound = sound
                        alarmMode = SpecialDayAlarmMode.BUILT_IN_ALARM
                        isAlarmEnabled = true
                    },
                    onSelectCustomAudio = { uri, aName ->
                        customAudioUri = uri
                        customAudioName = aName
                        alarmMode = SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM
                        isAlarmEnabled = true
                    }
                )
            }

            // Repeat & Advance Reminder Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = strings.repeatLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val repeatOptions = listOf(
                            RepeatRule.NONE to strings.repeatNever,
                            RepeatRule.YEARLY to strings.repeatYearly,
                            RepeatRule.CUSTOM_DAYS to strings.repeatCustom
                        )
                        repeatOptions.forEach { (rule, label) ->
                            FilterChip(
                                selected = repeatRule == rule,
                                onClick = { repeatRule = rule },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    AnimatedVisibility(visible = repeatRule == RepeatRule.CUSTOM_DAYS) {
                        OutlinedTextField(
                            value = customRepeatDaysText,
                            onValueChange = { input ->
                                customRepeatDaysText = input.filter { it.isDigit() }.take(4)
                            },
                            label = { Text(strings.customRepeatDaysLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = strings.reminderBeforeLabel, style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val advanceOptions = listOf(
                            AdvanceReminder.NONE to strings.reminderNone,
                            AdvanceReminder.ONE_DAY to strings.reminderOneDay,
                            AdvanceReminder.THREE_DAYS to strings.reminderThreeDays,
                            AdvanceReminder.SEVEN_DAYS to strings.reminderSevenDays,
                            AdvanceReminder.CUSTOM_DAYS to strings.reminderCustom
                        )
                        advanceOptions.forEach { (adv, label) ->
                            FilterChip(
                                selected = advanceReminder == adv,
                                onClick = { advanceReminder = adv },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    AnimatedVisibility(visible = advanceReminder == AdvanceReminder.CUSTOM_DAYS) {
                        OutlinedTextField(
                            value = customAdvanceDaysText,
                            onValueChange = { input ->
                                customAdvanceDaysText = input.filter { it.isDigit() }.take(3)
                            },
                            label = { Text(strings.customAdvanceDaysLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Phase 2: Multiple Reminders Section
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.extraRemindersTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                strings.extraRemindersDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (localReminders.isEmpty()) {
                        Text(
                            text = strings.noExtraRemindersHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        localReminders.forEachIndexed { index, rem ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { editingReminderPair = index to rem }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (rem.alarmMode) {
                                            SpecialDayAlarmMode.VIDEO_ALARM -> Icons.Rounded.Videocam
                                            SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM -> Icons.Rounded.AudioFile
                                            else -> Icons.Rounded.NotificationsActive
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${strings.formatDaysBefore(rem.daysBefore)} · ${strings.formatTime(rem.hour, rem.minute)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = rem.label.ifBlank {
                                            strings.specialDayAlarmModeLabel(rem.alarmMode)
                                        }
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = rem.isEnabled,
                                        onCheckedChange = { checked ->
                                            localReminders[index] = rem.copy(isEnabled = checked)
                                        }
                                    )
                                    IconButton(
                                        onClick = {
                                            if (rem.id > 0L) deletedReminderIds.add(rem.id)
                                            localReminders.removeAt(index)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            editingReminderPair = null to SpecialDayReminder(
                                specialDayId = existingEvent?.id ?: 0L,
                                daysBefore = 1,
                                hour = 9,
                                minute = 0
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_extra_reminder_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addReminder)
                    }
                }
            }

            // Save & Delete Actions
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isEmpty()) {
                        showNameError = true
                        return@Button
                    }
                    val customRepeat = customRepeatDaysText.toIntOrNull()?.coerceAtLeast(1) ?: 30
                    val customAdv = customAdvanceDaysText.toIntOrNull()?.coerceAtLeast(1) ?: 2

                    val eventToSave = if (existingEvent != null) {
                        val updatedTitleEn = if (existingEvent.isBuiltIn && strings.language == AppLanguage.BANGLA) {
                            existingEvent.title
                        } else {
                            trimmedTitle
                        }
                        val updatedTitleBn = if (existingEvent.isBuiltIn && strings.language == AppLanguage.BANGLA) {
                            trimmedTitle
                        } else if (existingEvent.isBuiltIn) {
                            existingEvent.titleBn
                        } else {
                            ""
                        }
                        val updatedDescEn = if (existingEvent.isBuiltIn && strings.language == AppLanguage.BANGLA) {
                            existingEvent.description
                        } else {
                            description.trim()
                        }
                        val updatedDescBn = if (existingEvent.isBuiltIn && strings.language == AppLanguage.BANGLA) {
                            description.trim()
                        } else if (existingEvent.isBuiltIn) {
                            existingEvent.descriptionBn
                        } else {
                            ""
                        }
                        existingEvent.copy(
                            title = updatedTitleEn,
                            titleBn = updatedTitleBn,
                            description = updatedDescEn,
                            descriptionBn = updatedDescBn,
                            month = selectedMonth,
                            dayOfMonth = selectedDay,
                            year = selectedYear,
                            category = category,
                            alarmHour = alarmHour,
                            alarmMinute = alarmMinute,
                            isAlarmEnabled = isAlarmEnabled && alarmMode != SpecialDayAlarmMode.NO_ALARM,
                            isBuiltInActive = if (existingEvent.isBuiltIn) {
                                existingEvent.isBuiltInActive || isAlarmEnabled
                            } else {
                                true
                            },
                            repeatRule = repeatRule,
                            customRepeatDays = customRepeat,
                            advanceReminder = advanceReminder,
                            customAdvanceDays = customAdv,
                            alarmMode = alarmMode,
                            builtInSound = builtInSound,
                            customAudioUri = customAudioUri,
                            customAudioName = customAudioName,
                            videoUri = videoUri,
                            videoName = videoName,
                            videoAudioEnabled = videoAudioEnabled,
                            bgMusicSourceType = bgMusicSourceType,
                            builtInMusic = builtInMusic,
                            bgMusicUri = bgMusicUri,
                            bgMusicName = bgMusicName,
                            snoozeMinutes = snoozeMinutes,
                            personId = selectedPersonId,
                            customCategoryName = if (category == EventCategory.CUSTOM) customCategoryName.trim() else "",
                            isFavorite = isFavorite
                        )
                    } else {
                        SpecialDayEvent(
                            title = trimmedTitle,
                            description = description.trim(),
                            month = selectedMonth,
                            dayOfMonth = selectedDay,
                            year = selectedYear,
                            category = category,
                            alarmHour = alarmHour,
                            alarmMinute = alarmMinute,
                            isAlarmEnabled = isAlarmEnabled && alarmMode != SpecialDayAlarmMode.NO_ALARM,
                            isBuiltInActive = true,
                            repeatRule = repeatRule,
                            customRepeatDays = customRepeat,
                            advanceReminder = advanceReminder,
                            customAdvanceDays = customAdv,
                            alarmMode = alarmMode,
                            builtInSound = builtInSound,
                            customAudioUri = customAudioUri,
                            customAudioName = customAudioName,
                            videoUri = videoUri,
                            videoName = videoName,
                            videoAudioEnabled = videoAudioEnabled,
                            bgMusicSourceType = bgMusicSourceType,
                            builtInMusic = builtInMusic,
                            bgMusicUri = bgMusicUri,
                            bgMusicName = bgMusicName,
                            snoozeMinutes = snoozeMinutes,
                            personId = selectedPersonId,
                            customCategoryName = if (category == EventCategory.CUSTOM) customCategoryName.trim() else "",
                            isFavorite = isFavorite
                        )
                    }
                    onSave(eventToSave, localReminders.toList(), deletedReminderIds.toList())
                },
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_special_day_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEditing) strings.updateEvent else strings.saveEvent,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (existingEvent != null && !existingEvent.isBuiltIn) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_special_day_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.deleteEvent, style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showDatePicker) {
        val initialUtcMillis = remember(selectedYear, selectedMonth, selectedDay) {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(selectedYear, selectedMonth - 1, selectedDay, 12, 0, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            selectedYear = utcCal.get(Calendar.YEAR)
                            selectedMonth = utcCal.get(Calendar.MONTH) + 1
                            selectedDay = utcCal.get(Calendar.DAY_OF_MONTH)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = alarmHour,
            initialMinute = alarmMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(strings.selectTimeTitle) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        alarmHour = timePickerState.hour
                        alarmMinute = timePickerState.minute
                        showTimePicker = false
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    editingReminderPair?.let { (editIdx, initialReminder) ->
        ReminderEditorDialog(
            initialReminder = initialReminder,
            isEditing = editIdx != null,
            onDismiss = { editingReminderPair = null },
            onConfirm = { savedReminder ->
                if (editIdx != null) {
                    localReminders[editIdx] = savedReminder
                } else {
                    localReminders.add(savedReminder)
                }
                editingReminderPair = null
            }
        )
    }

    if (showDeleteConfirm && existingEvent != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text(strings.deleteConfirmMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingEvent.id)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReminderEditorDialog(
    initialReminder: SpecialDayReminder,
    isEditing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (SpecialDayReminder) -> Unit
) {
    val strings = LocalAppStrings.current
    var label by remember { mutableStateOf(initialReminder.label) }
    var daysBeforeText by remember { mutableStateOf(initialReminder.daysBefore.toString()) }
    var hour by remember { mutableIntStateOf(initialReminder.hour) }
    var minute by remember { mutableIntStateOf(initialReminder.minute) }
    var mode by remember {
        mutableStateOf(
            if (initialReminder.alarmMode == SpecialDayAlarmMode.NO_ALARM) {
                SpecialDayAlarmMode.BUILT_IN_ALARM
            } else {
                initialReminder.alarmMode
            }
        )
    }
    var builtInSound by remember { mutableStateOf(initialReminder.builtInSound) }
    var customAudioUri by remember { mutableStateOf(initialReminder.customAudioUri) }
    var customAudioName by remember { mutableStateOf(initialReminder.customAudioName) }
    var videoUri by remember { mutableStateOf(initialReminder.videoUri) }
    var videoName by remember { mutableStateOf(initialReminder.videoName) }
    var videoAudioEnabled by remember { mutableStateOf(initialReminder.videoAudioEnabled) }
    var bgMusicType by remember { mutableStateOf(initialReminder.bgMusicSourceType) }
    var builtInMusic by remember { mutableStateOf(initialReminder.builtInMusic) }
    var bgMusicUri by remember { mutableStateOf(initialReminder.bgMusicUri) }
    var bgMusicName by remember { mutableStateOf(initialReminder.bgMusicName) }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) strings.editReminder else strings.addReminder) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(strings.reminderLabelOptional) },
                    placeholder = { Text(strings.reminderLabelPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0, 1, 3, 7).forEach { days ->
                        FilterChip(
                            selected = daysBeforeText == days.toString(),
                            onClick = { daysBeforeText = days.toString() },
                            label = { Text(strings.formatDaysBefore(days)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = daysBeforeText,
                    onValueChange = { input -> daysBeforeText = input.filter { it.isDigit() }.take(3) },
                    label = { Text(strings.daysBeforeInputLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.reminderTimeLabel}: ${strings.formatTime(hour, minute)}")
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        SpecialDayAlarmMode.BUILT_IN_ALARM,
                        SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM,
                        SpecialDayAlarmMode.VIDEO_ALARM
                    ).forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(strings.specialDayAlarmModeLabel(m)) }
                        )
                    }
                }

                if (mode == SpecialDayAlarmMode.VIDEO_ALARM) {
                    VideoAndMusicSection(
                        showVideoToggle = false,
                        isVideoAlarm = true,
                        onToggleVideoAlarm = {},
                        videoUri = videoUri,
                        videoName = videoName,
                        onSelectVideo = { uri, name ->
                            videoUri = uri
                            videoName = name
                        },
                        onClearVideo = {
                            videoUri = null
                            videoName = null
                        },
                        videoAudioEnabled = videoAudioEnabled,
                        onToggleVideoAudio = { videoAudioEnabled = it },
                        bgMusicSourceType = bgMusicType,
                        builtInMusic = builtInMusic,
                        bgMusicUri = bgMusicUri,
                        bgMusicName = bgMusicName,
                        onSelectBgMusicType = { bgMusicType = it },
                        onSelectBuiltInMusic = {
                            bgMusicType = SoundSourceType.BUILT_IN
                            builtInMusic = it
                        },
                        onSelectCustomBgMusic = { uri, name ->
                            bgMusicType = SoundSourceType.CUSTOM_AUDIO
                            bgMusicUri = uri
                            bgMusicName = name
                        }
                    )
                } else {
                    SoundPickerSection(
                        soundSourceType = if (mode == SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM) {
                            SoundSourceType.CUSTOM_AUDIO
                        } else {
                            SoundSourceType.BUILT_IN
                        },
                        builtInSound = builtInSound,
                        customAudioUri = customAudioUri,
                        customAudioName = customAudioName,
                        onSelectBuiltIn = { sound ->
                            builtInSound = sound
                            mode = SpecialDayAlarmMode.BUILT_IN_ALARM
                        },
                        onSelectCustomAudio = { uri, name ->
                            customAudioUri = uri
                            customAudioName = name
                            mode = SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val days = daysBeforeText.toIntOrNull()?.coerceIn(0, 365) ?: 0
                    onConfirm(
                        initialReminder.copy(
                            label = label.trim(),
                            daysBefore = days,
                            hour = hour,
                            minute = minute,
                            isEnabled = true,
                            alarmMode = mode,
                            builtInSound = builtInSound,
                            customAudioUri = customAudioUri,
                            customAudioName = customAudioName,
                            videoUri = videoUri,
                            videoName = videoName,
                            videoAudioEnabled = videoAudioEnabled,
                            bgMusicSourceType = bgMusicType,
                            builtInMusic = builtInMusic,
                            bgMusicUri = bgMusicUri,
                            bgMusicName = bgMusicName
                        )
                    )
                }
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(strings.selectTimeTitle) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        hour = timePickerState.hour
                        minute = timePickerState.minute
                        showTimePicker = false
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
