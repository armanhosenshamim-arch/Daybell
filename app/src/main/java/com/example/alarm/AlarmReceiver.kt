package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.example.data.local.DayBellDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.AlarmRepeatType
import com.example.localization.AppStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val targetId = intent.getLongExtra(
            AlarmScheduler.EXTRA_TARGET_ID,
            intent.getLongExtra(AlarmScheduler.EXTRA_EVENT_ID, -1L)
        )
        if (targetId <= 0L) return

        val kind = AlarmTriggerKind.fromString(intent.getStringExtra(AlarmScheduler.EXTRA_TRIGGER_KIND))
        val isAdvance = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_ADVANCE, false)
        val pendingResult = goAsync()

        val appContext = context.applicationContext
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DayBell:AlarmReceiverLock")
                ?.apply { acquire(10_000L) }
        }.getOrNull()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = DayBellDatabase.getInstance(appContext)
                val prefs = PreferencesManager(appContext).getPreferencesSync()
                val scheduler = AlarmScheduler(appContext)
                val strings = AppStrings.forLanguage(prefs.language)

                when (intent.action) {
                    AlarmScheduler.ACTION_DISMISS_ALARM -> {
                        AlarmNotifications.cancelNotification(appContext, kind, targetId)
                        notifyAlarmActivityStopped(appContext, kind, targetId)
                    }
                    AlarmScheduler.ACTION_SNOOZE_ALARM -> {
                        AlarmNotifications.cancelNotification(appContext, kind, targetId)
                        val snoozeMins = when (kind) {
                            AlarmTriggerKind.CUSTOM_ALARM ->
                                db.customAlarmDao().getAlarmById(targetId)?.snoozeMinutes ?: prefs.snoozeMinutes
                            AlarmTriggerKind.SPECIAL_DAY_REMINDER ->
                                db.specialDayReminderDao().getReminderById(targetId)?.snoozeMinutes ?: prefs.snoozeMinutes
                            AlarmTriggerKind.SPECIAL_DAY ->
                                db.specialDayDao().getEventById(targetId)?.snoozeMinutes ?: prefs.snoozeMinutes
                        }
                        scheduler.scheduleSnooze(
                            kind = kind,
                            targetId = targetId,
                            isAdvance = isAdvance,
                            snoozeMinutes = snoozeMins
                        )
                        notifyAlarmActivityStopped(appContext, kind, targetId)
                    }
                    else -> {
                        // Advance reschedule past the current minute so repeating alarms never double-fire
                        val rescheduleAfterMillis = System.currentTimeMillis() + 61_000L
                        when (kind) {
                            AlarmTriggerKind.SPECIAL_DAY -> {
                                val event = db.specialDayDao().getEventById(targetId) ?: return@launch
                                scheduler.scheduleEventAlarms(event, rescheduleAfterMillis)
                                val prefix = if (isAdvance) strings.alarmUpcomingBadge else strings.alarmTodayBadge
                                val title = "$prefix · ${event.localizedTitle(strings.language)}"
                                val subtitle = event.localizedDescription(strings.language)
                                    .ifBlank { strings.formatDate(event.month, event.dayOfMonth, null) }
                                AlarmNotifications.showAlarmNotification(
                                    context = appContext,
                                    kind = kind,
                                    targetId = targetId,
                                    title = title,
                                    subtitle = subtitle,
                                    isAdvance = isAdvance,
                                    strings = strings,
                                    fullScreenEnabled = prefs.fullScreenAlarmEnabled
                                )
                            }
                            AlarmTriggerKind.SPECIAL_DAY_REMINDER -> {
                                val reminder = db.specialDayReminderDao().getReminderById(targetId) ?: return@launch
                                val event = db.specialDayDao().getEventById(reminder.specialDayId) ?: return@launch
                                scheduler.scheduleReminderAlarm(event, reminder, rescheduleAfterMillis)
                                val prefix = strings.formatDaysBefore(reminder.daysBefore)
                                val title = "${event.localizedTitle(strings.language)} · $prefix"
                                val subtitle = reminder.label.ifBlank {
                                    event.localizedDescription(strings.language)
                                        .ifBlank { strings.formatTime(reminder.hour, reminder.minute) }
                                }
                                AlarmNotifications.showAlarmNotification(
                                    context = appContext,
                                    kind = kind,
                                    targetId = targetId,
                                    title = title,
                                    subtitle = subtitle,
                                    isAdvance = isAdvance,
                                    strings = strings,
                                    fullScreenEnabled = prefs.fullScreenAlarmEnabled
                                )
                            }
                            AlarmTriggerKind.CUSTOM_ALARM -> {
                                val alarm = db.customAlarmDao().getAlarmById(targetId) ?: return@launch
                                if (alarm.repeatType == AlarmRepeatType.ONCE) {
                                    db.customAlarmDao().setAlarmEnabled(alarm.id, false)
                                } else {
                                    scheduler.scheduleCustomAlarm(alarm, rescheduleAfterMillis)
                                }
                                val title = alarm.name.ifBlank { strings.alarmsTitle }
                                val subtitle = buildString {
                                    append(strings.formatTime(alarm.hour, alarm.minute))
                                    append(" · ")
                                    append(
                                        strings.alarmRepeatLabel(
                                            alarm.repeatType,
                                            alarm.selectedWeekdaysSet()
                                        )
                                    )
                                }
                                AlarmNotifications.showAlarmNotification(
                                    context = appContext,
                                    kind = kind,
                                    targetId = targetId,
                                    title = title,
                                    subtitle = subtitle,
                                    isAdvance = false,
                                    strings = strings,
                                    fullScreenEnabled = prefs.fullScreenAlarmEnabled
                                )
                            }
                        }
                    }
                }
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }

    private fun notifyAlarmActivityStopped(
        appContext: Context,
        kind: AlarmTriggerKind,
        targetId: Long
    ) {
        appContext.sendBroadcast(
            Intent(AlarmScheduler.ACTION_ALARM_STATE_CHANGED).apply {
                setPackage(appContext.packageName)
                putExtra(AlarmScheduler.EXTRA_TRIGGER_KIND, kind.name)
                putExtra(AlarmScheduler.EXTRA_TARGET_ID, targetId)
            }
        )
    }
}
