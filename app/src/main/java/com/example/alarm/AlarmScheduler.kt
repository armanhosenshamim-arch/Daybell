package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.data.model.CustomAlarm
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.domain.DateCalculator

enum class AlarmTriggerKind {
    SPECIAL_DAY,
    SPECIAL_DAY_REMINDER,
    CUSTOM_ALARM;

    companion object {
        fun fromString(raw: String?): AlarmTriggerKind =
            entries.firstOrNull { it.name == raw } ?: SPECIAL_DAY
    }
}

enum class ScheduleOutcome {
    EXACT,
    INEXACT_FALLBACK,
    SKIPPED_DISABLED,
    FAILED
}

data class RescheduleSummary(
    val scheduledCount: Int,
    val fallbackCount: Int,
    val failedCount: Int
)

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun scheduleEventAlarms(
        event: SpecialDayEvent,
        minTriggerAfterMillis: Long = System.currentTimeMillis()
    ): ScheduleOutcome {
        if (event.id <= 0L) return ScheduleOutcome.SKIPPED_DISABLED
        cancelEventAlarms(event.id)

        if (!event.hasActiveMainAlarm) return ScheduleOutcome.SKIPPED_DISABLED

        var overall = ScheduleOutcome.SKIPPED_DISABLED
        DateCalculator.nextMainAlarmMillis(event, minTriggerAfterMillis)?.let { triggerMillis ->
            overall = combineOutcomes(
                overall,
                scheduleAt(
                    kind = AlarmTriggerKind.SPECIAL_DAY,
                    targetId = event.id,
                    isAdvance = false,
                    triggerAtMillis = triggerMillis,
                    requestCode = eventMainRequestCode(event.id)
                )
            )
        }

        DateCalculator.nextAdvanceAlarmMillis(event, minTriggerAfterMillis)?.let { advanceMillis ->
            overall = combineOutcomes(
                overall,
                scheduleAt(
                    kind = AlarmTriggerKind.SPECIAL_DAY,
                    targetId = event.id,
                    isAdvance = true,
                    triggerAtMillis = advanceMillis,
                    requestCode = eventAdvanceRequestCode(event.id)
                )
            )
        }
        return overall
    }

    fun scheduleReminderAlarm(
        event: SpecialDayEvent,
        reminder: SpecialDayReminder,
        minTriggerAfterMillis: Long = System.currentTimeMillis()
    ): ScheduleOutcome {
        if (reminder.id <= 0L) return ScheduleOutcome.SKIPPED_DISABLED
        cancelReminderAlarm(reminder.id)

        val triggerMillis = DateCalculator.nextReminderAlarmMillis(event, reminder, minTriggerAfterMillis)
            ?: return ScheduleOutcome.SKIPPED_DISABLED
        return scheduleAt(
            kind = AlarmTriggerKind.SPECIAL_DAY_REMINDER,
            targetId = reminder.id,
            isAdvance = reminder.daysBefore > 0,
            triggerAtMillis = triggerMillis,
            requestCode = reminderRequestCode(reminder.id)
        )
    }

    fun scheduleCustomAlarm(
        alarm: CustomAlarm,
        minTriggerAfterMillis: Long = System.currentTimeMillis()
    ): ScheduleOutcome {
        if (alarm.id <= 0L) return ScheduleOutcome.SKIPPED_DISABLED
        cancelCustomAlarm(alarm.id)

        val triggerMillis = DateCalculator.nextCustomAlarmMillis(alarm, minTriggerAfterMillis)
            ?: return ScheduleOutcome.SKIPPED_DISABLED
        return scheduleAt(
            kind = AlarmTriggerKind.CUSTOM_ALARM,
            targetId = alarm.id,
            isAdvance = false,
            triggerAtMillis = triggerMillis,
            requestCode = customAlarmRequestCode(alarm.id)
        )
    }

    fun scheduleSnooze(
        kind: AlarmTriggerKind,
        targetId: Long,
        isAdvance: Boolean,
        snoozeMinutes: Int
    ): ScheduleOutcome {
        if (targetId <= 0L) return ScheduleOutcome.SKIPPED_DISABLED
        val triggerMillis = System.currentTimeMillis() + snoozeMinutes.coerceIn(1, 120) * 60_000L
        return scheduleAt(
            kind = kind,
            targetId = targetId,
            isAdvance = isAdvance,
            triggerAtMillis = triggerMillis,
            requestCode = snoozeRequestCode(kind, targetId)
        )
    }

    fun cancelEventAlarms(eventId: Long) {
        if (eventId <= 0L) return
        cancelRequestCode(eventMainRequestCode(eventId), AlarmTriggerKind.SPECIAL_DAY, eventId, false)
        cancelRequestCode(eventAdvanceRequestCode(eventId), AlarmTriggerKind.SPECIAL_DAY, eventId, true)
        cancelRequestCode(snoozeRequestCode(AlarmTriggerKind.SPECIAL_DAY, eventId), AlarmTriggerKind.SPECIAL_DAY, eventId, false)
    }

    fun cancelReminderAlarm(reminderId: Long) {
        if (reminderId <= 0L) return
        cancelRequestCode(reminderRequestCode(reminderId), AlarmTriggerKind.SPECIAL_DAY_REMINDER, reminderId, false)
        cancelRequestCode(snoozeRequestCode(AlarmTriggerKind.SPECIAL_DAY_REMINDER, reminderId), AlarmTriggerKind.SPECIAL_DAY_REMINDER, reminderId, false)
    }

    fun cancelCustomAlarm(alarmId: Long) {
        if (alarmId <= 0L) return
        cancelRequestCode(customAlarmRequestCode(alarmId), AlarmTriggerKind.CUSTOM_ALARM, alarmId, false)
        cancelRequestCode(snoozeRequestCode(AlarmTriggerKind.CUSTOM_ALARM, alarmId), AlarmTriggerKind.CUSTOM_ALARM, alarmId, false)
    }

    fun rescheduleAll(
        events: List<SpecialDayEvent>,
        reminders: List<SpecialDayReminder>,
        customAlarms: List<CustomAlarm>
    ): RescheduleSummary {
        var scheduled = 0
        var fallbacks = 0
        var failed = 0

        fun record(outcome: ScheduleOutcome) {
            when (outcome) {
                ScheduleOutcome.EXACT -> scheduled++
                ScheduleOutcome.INEXACT_FALLBACK -> {
                    scheduled++
                    fallbacks++
                }
                ScheduleOutcome.FAILED -> failed++
                ScheduleOutcome.SKIPPED_DISABLED -> {}
            }
        }

        val eventMap = events.associateBy { it.id }
        events.forEach { record(scheduleEventAlarms(it)) }
        reminders.forEach { reminder ->
            val parent = eventMap[reminder.specialDayId]
            if (parent != null) {
                record(scheduleReminderAlarm(parent, reminder))
            } else {
                cancelReminderAlarm(reminder.id)
            }
        }
        customAlarms.forEach { record(scheduleCustomAlarm(it)) }
        return RescheduleSummary(scheduledCount = scheduled, fallbackCount = fallbacks, failedCount = failed)
    }

    private fun scheduleAt(
        kind: AlarmTriggerKind,
        targetId: Long,
        isAdvance: Boolean,
        triggerAtMillis: Long,
        requestCode: Int
    ): ScheduleOutcome {
        val pendingIntent = buildReceiverPendingIntent(
            requestCode = requestCode,
            kind = kind,
            targetId = targetId,
            isAdvance = isAdvance
        )

        if (canScheduleExactAlarms()) {
            try {
                val showIntent = PendingIntent.getActivity(
                    context,
                    requestCode,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        if (kind == AlarmTriggerKind.SPECIAL_DAY) {
                            putExtra(EXTRA_EVENT_ID, targetId)
                        }
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
                alarmManager.setAlarmClock(info, pendingIntent)
                return ScheduleOutcome.EXACT
            } catch (_: SecurityException) {
                // Fall back to inexact allow-while-idle below
            } catch (_: Exception) {
                return ScheduleOutcome.FAILED
            }
        }

        return try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            ScheduleOutcome.INEXACT_FALLBACK
        } catch (_: Exception) {
            ScheduleOutcome.FAILED
        }
    }

    private fun combineOutcomes(first: ScheduleOutcome, second: ScheduleOutcome): ScheduleOutcome = when {
        first == ScheduleOutcome.FAILED || second == ScheduleOutcome.FAILED -> ScheduleOutcome.FAILED
        first == ScheduleOutcome.INEXACT_FALLBACK || second == ScheduleOutcome.INEXACT_FALLBACK ->
            ScheduleOutcome.INEXACT_FALLBACK
        first == ScheduleOutcome.EXACT || second == ScheduleOutcome.EXACT -> ScheduleOutcome.EXACT
        else -> ScheduleOutcome.SKIPPED_DISABLED
    }

    private fun cancelRequestCode(
        requestCode: Int,
        kind: AlarmTriggerKind,
        targetId: Long,
        isAdvance: Boolean
    ) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_TRIGGER_KIND, kind.name)
            putExtra(EXTRA_TARGET_ID, targetId)
            putExtra(EXTRA_EVENT_ID, targetId)
            putExtra(EXTRA_IS_ADVANCE, isAdvance)
        }
        val existing = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            runCatching { alarmManager.cancel(existing) }
            runCatching { existing.cancel() }
        }
    }

    private fun buildReceiverPendingIntent(
        requestCode: Int,
        kind: AlarmTriggerKind,
        targetId: Long,
        isAdvance: Boolean
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_TRIGGER_KIND, kind.name)
            putExtra(EXTRA_TARGET_ID, targetId)
            putExtra(EXTRA_EVENT_ID, targetId)
            putExtra(EXTRA_IS_ADVANCE, isAdvance)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_TRIGGER_ALARM = "com.example.daybell.ACTION_TRIGGER_ALARM"
        const val ACTION_DISMISS_ALARM = "com.example.daybell.ACTION_DISMISS_ALARM"
        const val ACTION_SNOOZE_ALARM = "com.example.daybell.ACTION_SNOOZE_ALARM"
        const val ACTION_ALARM_STATE_CHANGED = "com.example.daybell.ACTION_ALARM_STATE_CHANGED"
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_TARGET_ID = "extra_target_id"
        const val EXTRA_TRIGGER_KIND = "extra_trigger_kind"
        const val EXTRA_IS_ADVANCE = "extra_is_advance"
        const val EXTRA_FORCE_CALL_MODE = "extra_force_call_mode"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
        const val EXTRA_PREVIEW_VIDEO = "extra_preview_video"
        const val EXTRA_PREVIEW_CUSTOM_SOUND = "extra_preview_custom_sound"

        fun eventMainRequestCode(eventId: Long): Int = 100_000 + ((eventId % 100_000L) * 10L + 1L).toInt()
        fun eventAdvanceRequestCode(eventId: Long): Int = 100_000 + ((eventId % 100_000L) * 10L + 2L).toInt()
        fun reminderRequestCode(reminderId: Long): Int = 2_000_000 + ((reminderId % 100_000L) * 10L).toInt()
        fun customAlarmRequestCode(alarmId: Long): Int = 4_000_000 + ((alarmId % 100_000L) * 10L).toInt()
        fun snoozeRequestCode(kind: AlarmTriggerKind, targetId: Long): Int =
            6_000_000 + (kind.ordinal * 200_000) + (targetId % 100_000L).toInt()

        fun buildAlarmActivityIntent(
            context: Context,
            kind: AlarmTriggerKind,
            targetId: Long,
            isAdvance: Boolean = false,
            forceCallMode: Boolean? = null,
            isPreview: Boolean = false,
            previewVideo: Boolean = false,
            previewCustomSound: Boolean = false
        ): Intent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TRIGGER_KIND, kind.name)
            putExtra(EXTRA_TARGET_ID, targetId)
            putExtra(EXTRA_EVENT_ID, targetId)
            putExtra(EXTRA_IS_ADVANCE, isAdvance)
            putExtra(EXTRA_IS_PREVIEW, isPreview)
            putExtra(EXTRA_PREVIEW_VIDEO, previewVideo)
            putExtra(EXTRA_PREVIEW_CUSTOM_SOUND, previewCustomSound)
            if (forceCallMode != null) {
                putExtra(EXTRA_FORCE_CALL_MODE, forceCallMode)
            }
        }
    }
}
