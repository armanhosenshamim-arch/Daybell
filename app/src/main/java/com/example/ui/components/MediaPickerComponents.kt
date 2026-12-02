package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.alarm.AlarmMediaManager
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.SoundSourceType
import com.example.localization.LocalAppStrings

@Composable
fun SoundPickerSection(
    soundSourceType: SoundSourceType,
    builtInSound: BuiltInSound,
    customAudioUri: String?,
    customAudioName: String?,
    onSelectBuiltIn: (BuiltInSound) -> Unit,
    onSelectCustomAudio: (uri: String, name: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val mediaManager = remember { AlarmMediaManager() }
    var playingKey by remember { mutableStateOf<String?>(null) }
    var audioPreviewFallback by remember { mutableStateOf(false) }

    val customAudioReadable = remember(customAudioUri) {
        customAudioUri.isNullOrBlank() || AlarmMediaManager.isMediaUriReadable(context, customAudioUri)
    }

    DisposableEffect(Unit) {
        onDispose { mediaManager.stop() }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            AlarmMediaManager.takePersistableReadPermission(context, uri)
            val name = AlarmMediaManager.resolveDisplayName(context, uri)
            audioPreviewFallback = false
            onSelectCustomAudio(uri.toString(), name)
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.soundSectionTitle,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = strings.builtInSoundsLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            BuiltInSound.entries.forEach { sound ->
                val isSelected = soundSourceType == SoundSourceType.BUILT_IN && builtInSound == sound
                val key = "sound_${sound.name}"
                val isPlaying = playingKey == key

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectBuiltIn(sound) }
                        .testTag("sound_option_${sound.name}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.builtInSoundLabel(sound),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (isPlaying) {
                                    mediaManager.stop()
                                    playingKey = null
                                } else {
                                    audioPreviewFallback = false
                                    playingKey = key
                                    mediaManager.playBuiltInSound(context, sound, loop = false) {
                                        playingKey = null
                                    }
                                }
                            },
                            modifier = Modifier.testTag("preview_sound_${sound.name}")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = strings.previewAlarm,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = strings.customAudioLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (soundSourceType == SoundSourceType.CUSTOM_AUDIO) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                },
                border = BorderStroke(
                    1.dp,
                    if (soundSourceType == SoundSourceType.CUSTOM_AUDIO) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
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
                            imageVector = Icons.Rounded.AudioFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = customAudioName?.takeIf { it.isNotBlank() } ?: strings.noAudioSelected,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (!customAudioUri.isNullOrBlank()) {
                            val key = "custom_audio"
                            val isPlaying = playingKey == key
                            IconButton(
                                onClick = {
                                    if (isPlaying) {
                                        mediaManager.stop()
                                        playingKey = null
                                    } else {
                                        audioPreviewFallback = false
                                        playingKey = key
                                        mediaManager.playAudioUri(
                                            context = context,
                                            uriString = customAudioUri,
                                            loop = false,
                                            onFallback = { audioPreviewFallback = true },
                                            onFinished = { playingKey = null }
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = strings.previewAlarm,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (!customAudioReadable) {
                        Text(
                            text = strings.mediaUnavailableWarning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (audioPreviewFallback) {
                        Text(
                            text = strings.audioFallbackNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    FilledTonalButton(
                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("select_custom_audio_button")
                    ) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.selectAudioFile)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoAndMusicSection(
    showVideoToggle: Boolean,
    isVideoAlarm: Boolean,
    onToggleVideoAlarm: (Boolean) -> Unit,
    videoUri: String?,
    videoName: String?,
    onSelectVideo: (uri: String, name: String) -> Unit,
    onClearVideo: () -> Unit,
    videoAudioEnabled: Boolean,
    onToggleVideoAudio: (Boolean) -> Unit,
    bgMusicSourceType: SoundSourceType,
    builtInMusic: BuiltInMusic,
    bgMusicUri: String?,
    bgMusicName: String?,
    onSelectBgMusicType: (SoundSourceType) -> Unit,
    onSelectBuiltInMusic: (BuiltInMusic) -> Unit,
    onSelectCustomBgMusic: (uri: String, name: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val mediaManager = remember { AlarmMediaManager() }
    var playingKey by remember { mutableStateOf<String?>(null) }

    val videoReadable = remember(videoUri) {
        videoUri.isNullOrBlank() || AlarmMediaManager.isMediaUriReadable(context, videoUri)
    }
    val bgMusicReadable = remember(bgMusicUri) {
        bgMusicUri.isNullOrBlank() || AlarmMediaManager.isMediaUriReadable(context, bgMusicUri)
    }

    DisposableEffect(Unit) {
        onDispose { mediaManager.stop() }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            AlarmMediaManager.takePersistableReadPermission(context, uri)
            val name = AlarmMediaManager.resolveDisplayName(context, uri)
            onSelectVideo(uri.toString(), name)
        }
    }

    val bgMusicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            AlarmMediaManager.takePersistableReadPermission(context, uri)
            val name = AlarmMediaManager.resolveDisplayName(context, uri)
            onSelectCustomBgMusic(uri.toString(), name)
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showVideoToggle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.videoAlarmTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            strings.videoAlarmDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isVideoAlarm,
                        onCheckedChange = onToggleVideoAlarm,
                        modifier = Modifier.testTag("video_alarm_switch")
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(strings.videoAlarmTitle, style = MaterialTheme.typography.titleMedium)
                }
            }

            AnimatedVisibility(visible = !showVideoToggle || isVideoAlarm) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = videoName?.takeIf { it.isNotBlank() } ?: strings.noVideoSelected,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!videoUri.isNullOrBlank()) {
                                    IconButton(onClick = onClearVideo) {
                                        Icon(Icons.Rounded.Clear, contentDescription = strings.removeVideo)
                                    }
                                }
                            }

                            if (videoUri.isNullOrBlank()) {
                                Text(
                                    text = strings.videoRequiredWarning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (!videoReadable) {
                                Text(
                                    text = strings.mediaUnavailableWarning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            if (!bgMusicReadable && bgMusicSourceType == SoundSourceType.CUSTOM_AUDIO) {
                                Text(
                                    text = strings.mediaUnavailableWarning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            FilledTonalButton(
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_video_button")
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (videoUri.isNullOrBlank()) strings.selectVideo else strings.changeVideo)
                            }
                        }
                    }

                    // Video Audio ON / OFF
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.videoAudioTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (videoAudioEnabled) strings.videoAudioOnDesc else strings.videoAudioOffDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = videoAudioEnabled,
                            onCheckedChange = onToggleVideoAudio,
                            modifier = Modifier.testTag("video_audio_switch")
                        )
                    }

                    // Background Music when Video Audio is OFF
                    AnimatedVisibility(visible = !videoAudioEnabled) {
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
                                    SoundSourceType.BUILT_IN to strings.bgMusicBuiltIn,
                                    SoundSourceType.CUSTOM_AUDIO to strings.bgMusicCustom
                                ).forEach { (type, label) ->
                                    FilterChip(
                                        selected = bgMusicSourceType == type,
                                        onClick = { onSelectBgMusicType(type) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }

                            AnimatedVisibility(visible = bgMusicSourceType == SoundSourceType.BUILT_IN) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BuiltInMusic.entries.forEach { music ->
                                        val isSelected = builtInMusic == music
                                        val key = "music_${music.name}"
                                        val isPlaying = playingKey == key
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectBuiltInMusic(music) }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = strings.builtInMusicLabel(music),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = {
                                                        if (isPlaying) {
                                                            mediaManager.stop()
                                                            playingKey = null
                                                        } else {
                                                            playingKey = key
                                                            mediaManager.playBuiltInMusic(context, music, loop = false) {
                                                                playingKey = null
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                        contentDescription = strings.previewAlarm,
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(visible = bgMusicSourceType == SoundSourceType.CUSTOM_AUDIO) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = bgMusicName?.takeIf { it.isNotBlank() } ?: strings.noAudioSelected,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { bgMusicPickerLauncher.launch(arrayOf("audio/*")) },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(strings.selectAudioFile)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
