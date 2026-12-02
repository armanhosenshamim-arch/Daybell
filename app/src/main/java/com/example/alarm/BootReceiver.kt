package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.example.data.local.DayBellDatabase
import com.example.data.model.AlarmRepeatType
import com.example.domain.DateCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DayBell:BootRestoreLock")
                ?.apply { acquire(15_000L) }
        }.getOrNull()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = DayBellDatabase.getInstance(appContext)
                db.ensureBuiltInSeeded()
                val scheduler = AlarmScheduler(appContext)
                val nowMillis = System.currentTimeMillis()
                val events = db.specialDayDao().getAllEventsSync()
                val reminders = db.specialDayReminderDao().getAllRemindersSync()
                val customAlarmDao = db.customAlarmDao()
                val customAlarms = customAlarmDao.getAllAlarmsSync().map { alarm ->
                    if (alarm.isEnabled &&
                        alarm.repeatType == AlarmRepeatType.ONCE &&
                        DateCalculator.nextCustomAlarmMillis(alarm, nowMillis) == null
                    ) {
                        scheduler.cancelCustomAlarm(alarm.id)
                        customAlarmDao.setAlarmEnabled(alarm.id, false)
                        alarm.copy(isEnabled = false)
                    } else {
                        alarm
                    }
                }
                scheduler.rescheduleAll(events, reminders, customAlarms)
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )
    }
}
