package com.example.alarm

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.R
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound

class AlarmMediaManager {
    private var mediaPlayer: MediaPlayer? = null
    private var audioManagerRef: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    fun playRaw(
        context: Context,
        rawResId: Int,
        loop: Boolean,
        onFinished: () -> Unit = {}
    ) {
        stop()
        val uri = Uri.parse("android.resource://${context.packageName}/$rawResId")
        playUriInternal(
            context = context,
            uri = uri,
            loop = loop,
            fallbackRawResId = null,
            onFallback = {},
            onFinished = onFinished
        )
    }

    fun playBuiltInSound(
        context: Context,
        sound: BuiltInSound,
        loop: Boolean,
        onFinished: () -> Unit = {}
    ) = playRaw(context, sound.rawResId, loop, onFinished)

    fun playBuiltInMusic(
        context: Context,
        music: BuiltInMusic,
        loop: Boolean,
        onFinished: () -> Unit = {}
    ) = playRaw(context, music.rawResId, loop, onFinished)

    fun playAudioUri(
        context: Context,
        uriString: String?,
        loop: Boolean,
        fallbackRawResId: Int = R.raw.sound_morning_bell,
        onFallback: () -> Unit = {},
        onFinished: () -> Unit = {}
    ) {
        stop()
        val parsed = uriString?.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
        if (parsed != null) {
            playUriInternal(
                context = context,
                uri = parsed,
                loop = loop,
                fallbackRawResId = fallbackRawResId,
                onFallback = onFallback,
                onFinished = onFinished
            )
        } else {
            onFallback()
            playRaw(context, fallbackRawResId, loop, onFinished)
        }
    }

    private fun requestAlarmAudioFocus(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        audioManagerRef = am
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(true)
                .build()
            audioFocusRequest = req
            runCatching { am.requestAudioFocus(req) }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    private fun abandonAlarmAudioFocus() {
        val am = audioManagerRef ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { req ->
                runCatching { am.abandonAudioFocusRequest(req) }
            }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(null) }
        }
    }

    private fun playUriInternal(
        context: Context,
        uri: Uri,
        loop: Boolean,
        fallbackRawResId: Int?,
        onFallback: () -> Unit,
        onFinished: () -> Unit
    ) {
        requestAlarmAudioFocus(context)
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = loop
                setOnCompletionListener {
                    if (!loop) {
                        stop()
                        onFinished()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onFallback()
                    if (fallbackRawResId != null) {
                        playRaw(context, fallbackRawResId, loop, onFinished)
                    } else {
                        playSystemFallback(context, loop, onFinished)
                    }
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            stop()
            onFallback()
            if (fallbackRawResId != null) {
                playRaw(context, fallbackRawResId, loop, onFinished)
            } else {
                playSystemFallback(context, loop, onFinished)
            }
        }
    }

    private fun playSystemFallback(context: Context, loop: Boolean, onFinished: () -> Unit) {
        try {
            val sysUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            requestAlarmAudioFocus(context)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, sysUri)
                isLooping = loop
                setOnCompletionListener {
                    if (!loop) {
                        stop()
                        onFinished()
                    }
                }
                prepare()
                start()
            }
        } catch (_: Exception) {
            abandonAlarmAudioFocus()
            onFinished()
        }
    }

    fun stop() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
        abandonAlarmAudioFocus()
    }

    companion object {
        fun takePersistableReadPermission(context: Context, uri: Uri) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }

        fun isMediaUriReadable(context: Context, uriString: String?): Boolean {
            if (uriString.isNullOrBlank()) return false
            val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
            return runCatching {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
            }.getOrDefault(false)
        }

        fun resolveDisplayName(context: Context, uri: Uri): String {
            runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            val name = cursor.getString(idx)
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
            }
            return uri.lastPathSegment?.substringAfterLast('/') ?: "Media file"
        }
    }
}
