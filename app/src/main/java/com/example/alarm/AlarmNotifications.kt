package com.example.alarm

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.localization.AppStrings

object AlarmNotifications {
    const val CHANNEL_ID = "daybell_alarm_channel_v1"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return

            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.alarm_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.alarm_channel_description)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                enableVibration(true)
                setBypassDnd(true)
                setSound(alarmUri, audioAttributes)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canUseFullScreenIntent(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            runCatching { manager?.canUseFullScreenIntent() ?: false }.getOrDefault(false)
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            runCatching { pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false }.getOrDefault(false)
        } else {
            true
        }
    }

    fun showAlarmNotification(
        context: Context,
        kind: AlarmTriggerKind,
        targetId: Long,
        title: String,
        subtitle: String,
        isAdvance: Boolean,
        strings: AppStrings,
        fullScreenEnabled: Boolean = true
    ) {
        ensureChannel(context)
        val notifId = notificationIdFor(kind, targetId)

        val fullScreenIntent = AlarmScheduler.buildAlarmActivityIntent(
            context = context,
            kind = kind,
            targetId = targetId,
            isAdvance = isAdvance
        )
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            notifId + 10_000,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_DISMISS_ALARM
            putExtra(AlarmScheduler.EXTRA_TRIGGER_KIND, kind.name)
            putExtra(AlarmScheduler.EXTRA_TARGET_ID, targetId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            notifId + 20_000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_SNOOZE_ALARM
            putExtra(AlarmScheduler.EXTRA_TRIGGER_KIND, kind.name)
            putExtra(AlarmScheduler.EXTRA_TARGET_ID, targetId)
            putExtra(AlarmScheduler.EXTRA_IS_ADVANCE, isAdvance)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notifId + 30_000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(subtitle))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOngoing(true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, strings.alarmDismiss, dismissPendingIntent)
            .addAction(0, strings.alarmSnooze, snoozePendingIntent)

        if (fullScreenEnabled) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        }

        if (hasNotificationPermission(context)) {
            runCatching {
                NotificationManagerCompat.from(context).notify(notifId, builder.build())
            }
        }
    }

    fun cancelNotification(context: Context, kind: AlarmTriggerKind, targetId: Long) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(notificationIdFor(kind, targetId))
        }
    }

    fun notificationIdFor(kind: AlarmTriggerKind, targetId: Long): Int =
        (kind.ordinal * 100_000) + (targetId % 99_999L).toInt().coerceAtLeast(1)
}
