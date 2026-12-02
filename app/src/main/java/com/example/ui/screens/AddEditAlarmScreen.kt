package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.AlarmRepeatType
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.CustomAlarm
import com.example.data.model.SoundSourceType
import com.example.domain.DayDate
import com.example.localization.LocalAppStrings
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.components.SoundPickerSection
import com.example.ui.components.VideoAndMusicSection
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditAlarmScreen(
    existingAlarm: CustomAlarm?,
    defaultPreferences: UserPreferences = UserPreferences(),
    onToggleLanguage: () -> Unit,
    onNavigateBack: () -> Unit,
    onSave: (CustomAlarm) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val today = remember { DayDate.today() }
    val isEditing = existingAlarm != null

    var name by remember(existingAlarm) { mutableStateOf(existingAlarm?.name ?: "") }
    var selectedYear by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.year ?: today.year) }
    var selectedMonth by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.month ?: today.month) }
    var selectedDay by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.dayOfMonth ?: today.dayOfMonth) }
    var hour by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.hour ?: 7) }
    var minute by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.minute ?: 0) }
    var repeatType by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.repeatType ?: AlarmRepeatType.EVERY_DAY)
    }
    var selectedWeekdays by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.selectedWeekdaysSet() ?: setOf(2, 3, 4, 5, 6))
    }
    var isEnabled by remember(existingAlarm) { mutableStateOf(existingAlarm?.isEnabled ?: true) }
    val initialSnooze = existingAlarm?.snoozeMinutes ?: defaultPreferences.snoozeMinutes
    var snoozeMinutes by remember(existingAlarm, defaultPreferences) { mutableIntStateOf(initialSnooze) }
    var customSnoozeText by remember(existingAlarm, defaultPreferences) {
        mutableStateOf(initialSnooze.toString())
    }
    var useCustomSnooze by remember(existingAlarm, defaultPreferences) {
        mutableStateOf(initialSnooze !in listOf(5, 10, 15, 30))
    }

    var soundSourceType by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.soundSourceType ?: SoundSourceType.BUILT_IN)
    }
    var builtInSound by remember(existingAlarm, defaultPreferences) {
        mutableStateOf(existingAlarm?.builtInSound ?: defaultPreferences.defaultBuiltInSound)
    }
    var customAudioUri by remember(existingAlarm) { mutableStateOf(existingAlarm?.customAudioUri) }
    var customAudioName by remember(existingAlarm) { mutableStateOf(existingAlarm?.customAudioName) }

    var isVideoAlarm by remember(existingAlarm) { mutableStateOf(existingAlarm?.isVideoAlarm ?: false) }
    var videoUri by remember(existingAlarm) { mutableStateOf(existingAlarm?.videoUri) }
    var videoName by remember(existingAlarm) { mutableStateOf(existingAlarm?.videoName) }
    var videoAudioEnabled by remember(existingAlarm, defaultPreferences) {
        mutableStateOf(existingAlarm?.videoAudioEnabled ?: defaultPreferences.defaultVideoAudioEnabled)
    }
    var bgMusicSourceType by remember(existingAlarm, defaultPreferences) {
        mutableStateOf(existingAlarm?.bgMusicSourceType ?: defaultPreferences.defaultBgMusicSourceType)
    }
    var builtInMusic by remember(existingAlarm, defaultPreferences) {
        mutableStateOf(existingAlarm?.builtInMusic ?: defaultPreferences.defaultBuiltInMusic)
    }
    var bgMusicUri by remember(existingAlarm) { mutableStateOf(existingAlarm?.bgMusicUri) }
    var bgMusicName by remember(existingAlarm) { mutableStateOf(existingAlarm?.bgMusicName) }

    var showNameError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val showDateSelector = repeatType in setOf(
        AlarmRepeatType.ONCE,
        AlarmRepeatType.EVERY_WEEK,
        AlarmRepeatType.EVERY_MONTH,
        AlarmRepeatType.EVERY_YEAR
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.cancel
                        )
                    }
                    Text(
                        text = if (isEditing) strings.editAlarm else strings.createAlarm,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                LanguageSwitchChip(onClick = onToggleLanguage)
            }

            // Alarm Name Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (showNameError && it.isNotBlank()) showNameError = false
                        },
                        label = { Text(strings.alarmNameLabel) },
                        placeholder = { Text(strings.alarmNamePlaceholder) },
                        isError = showNameError,
                        supportingText = if (showNameError) {
                            { Text(strings.alarmNameRequiredError) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alarm_name_input")
                    )
                }
            }

            // Time & Date Cards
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
                        .clickable { showTimePicker = true }
                        .testTag("alarm_time_picker_button")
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
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.formatTime(hour, minute),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (showDateSelector) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showDatePicker = true }
                            .testTag("alarm_date_picker_button")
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
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.formatDate(selectedMonth, selectedDay, selectedYear),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Repeat Schedule Card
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(strings.repeatLabel, style = MaterialTheme.typography.titleMedium)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val repeatOptions = listOf(
                            AlarmRepeatType.ONCE to strings.repeatOnce,
                            AlarmRepeatType.EVERY_DAY to strings.repeatEveryDay,
                            AlarmRepeatType.SELECTED_DAYS to strings.repeatSelectedDays,
                            AlarmRepeatType.EVERY_WEEK to strings.repeatEveryWeek,
                            AlarmRepeatType.EVERY_MONTH to strings.repeatEveryMonth,
                            AlarmRepeatType.EVERY_YEAR to strings.repeatEveryYear
                        )
                        repeatOptions.forEach { (type, label) ->
                            FilterChip(
                                selected = repeatType == type,
                                onClick = { repeatType = type },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    AnimatedVisibility(visible = repeatType == AlarmRepeatType.SELECTED_DAYS) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.selectDaysLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                (1..7).forEach { dow ->
                                    val isSelected = dow in selectedWeekdays
                                    val letter = strings.weekdaySingleLetters.getOrElse(dow - 1) { "" }
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline,
                                                CircleShape
                                            )
                                            .clickable {
                                                selectedWeekdays = if (isSelected && selectedWeekdays.size > 1) {
                                                    selectedWeekdays - dow
                                                } else {
                                                    selectedWeekdays + dow
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Alarm ON/OFF & Snooze Duration Card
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.alarmToggleLabel, style = MaterialTheme.typography.titleMedium)
                            Text(
                                strings.alarmToggleSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { isEnabled = it },
                            modifier = Modifier.testTag("alarm_form_enabled_switch")
                        )
                    }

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
                        Text(strings.snoozeDurationTitle, style = MaterialTheme.typography.titleSmall)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { mins ->
                            FilterChip(
                                selected = !useCustomSnooze && snoozeMinutes == mins,
                                onClick = {
                                    useCustomSnooze = false
                                    snoozeMinutes = mins
                                },
                                label = { Text("${strings.formatNumber(mins)} ${strings.minutesShort}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                        FilterChip(
                            selected = useCustomSnooze,
                            onClick = { useCustomSnooze = true },
                            label = { Text(strings.snoozeCustomLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    AnimatedVisibility(visible = useCustomSnooze) {
                        OutlinedTextField(
                            value = customSnoozeText,
                            onValueChange = { input ->
                                customSnoozeText = input.filter { it.isDigit() }.take(3)
                            },
                            label = { Text(strings.customSnoozeMinutesField) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Video Alarm & Background Music Section
            VideoAndMusicSection(
                showVideoToggle = true,
                isVideoAlarm = isVideoAlarm,
                onToggleVideoAlarm = { isVideoAlarm = it },
                videoUri = videoUri,
                videoName = videoName,
                onSelectVideo = { uri, vName ->
                    videoUri = uri
                    videoName = vName
                    isVideoAlarm = true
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

            // Built-in Sounds & Custom Audio Picker
            SoundPickerSection(
                soundSourceType = soundSourceType,
                builtInSound = builtInSound,
                customAudioUri = customAudioUri,
                customAudioName = customAudioName,
                onSelectBuiltIn = { sound ->
                    soundSourceType = SoundSourceType.BUILT_IN
                    builtInSound = sound
                },
                onSelectCustomAudio = { uri, aName ->
                    soundSourceType = SoundSourceType.CUSTOM_AUDIO
                    customAudioUri = uri
                    customAudioName = aName
                }
            )

            // Save & Delete Buttons
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        showNameError = true
                        return@Button
                    }
                    val finalSnooze = if (useCustomSnooze) {
                        customSnoozeText.toIntOrNull()?.coerceIn(1, 60) ?: 10
                    } else {
                        snoozeMinutes
                    }
                    val alarmToSave = CustomAlarm(
                        id = existingAlarm?.id ?: 0L,
                        name = trimmedName,
                        year = selectedYear,
                        month = selectedMonth,
                        dayOfMonth = selectedDay,
                        hour = hour,
                        minute = minute,
                        repeatType = repeatType,
                        selectedWeekdaysCsv = selectedWeekdays.sorted().joinToString(","),
                        isEnabled = isEnabled,
                        snoozeMinutes = finalSnooze,
                        soundSourceType = soundSourceType,
                        builtInSound = builtInSound,
                        customAudioUri = customAudioUri,
                        customAudioName = customAudioName,
                        isVideoAlarm = isVideoAlarm,
                        videoUri = videoUri,
                        videoName = videoName,
                        videoAudioEnabled = videoAudioEnabled,
                        bgMusicSourceType = bgMusicSourceType,
                        builtInMusic = builtInMusic,
                        bgMusicUri = bgMusicUri,
                        bgMusicName = bgMusicName,
                        createdAt = existingAlarm?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(alarmToSave)
                },
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_custom_alarm_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEditing) strings.updateAlarm else strings.saveAlarm,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (existingAlarm != null) {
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
                        .testTag("delete_custom_alarm_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.deleteAlarm, style = MaterialTheme.typography.titleMedium)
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
            initialHour = hour,
            initialMinute = minute,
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

    if (showDeleteConfirm && existingAlarm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteAlarmConfirmTitle) },
            text = { Text(strings.deleteAlarmConfirmMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingAlarm.id)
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
