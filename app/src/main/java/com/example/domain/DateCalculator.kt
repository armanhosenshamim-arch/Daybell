package com.example.domain

import com.example.data.model.AlarmRepeatType
import com.example.data.model.CustomAlarm
import com.example.data.model.RepeatRule
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import java.util.Calendar

data class DayDate(
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int // 1..31
) : Comparable<DayDate> {
    override fun compareTo(other: DayDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return dayOfMonth.compareTo(other.dayOfMonth)
    }

    fun dayOfWeek(): Int {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = DateCalculator.clampDayForYearMonth(year, safeMonth, dayOfMonth)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, safeMonth - 1)
            set(Calendar.DAY_OF_MONTH, safeDay)
        }
        return cal.get(Calendar.DAY_OF_WEEK) // 1=Sun .. 7=Sat
    }

    fun toEpochMillis(hour: Int = 0, minute: Int = 0): Long {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = DateCalculator.clampDayForYearMonth(year, safeMonth, dayOfMonth)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, safeMonth - 1)
            set(Calendar.DAY_OF_MONTH, safeDay)
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun plusDays(days: Int): DayDate {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = DateCalculator.clampDayForYearMonth(year, safeMonth, dayOfMonth)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, safeMonth - 1)
            set(Calendar.DAY_OF_MONTH, safeDay)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, days)
        }
        return DayDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun plusMonths(months: Int, preferredDay: Int = dayOfMonth): DayDate {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, months)
        }
        val targetYear = cal.get(Calendar.YEAR)
        val targetMonth = cal.get(Calendar.MONTH) + 1
        val clampedDay = DateCalculator.clampDayForYearMonth(targetYear, targetMonth, preferredDay)
        return DayDate(targetYear, targetMonth, clampedDay)
    }

    private fun toEpochDay(): Long {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = DateCalculator.clampDayForYearMonth(year, safeMonth, dayOfMonth)
        val y = year.toLong() - if (safeMonth <= 2) 1L else 0L
        val era = (if (y >= 0L) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = safeMonth.toLong()
        val doy = (153L * (m + if (m > 2L) -3L else 9L) + 2L) / 5L + safeDay.toLong() - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    fun daysUntil(target: DayDate): Int {
        return (target.toEpochDay() - this.toEpochDay()).toInt()
    }

    companion object {
        fun today(): DayDate {
            val cal = Calendar.getInstance()
            return DayDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromEpochMillis(millis: Long): DayDate {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return DayDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

object DateCalculator {

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    /** Returns 0 for Sunday .. 6 for Saturday */
    fun firstDayOfWeekInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }

    fun clampDayForYearMonth(year: Int, month: Int, day: Int): Int =
        day.coerceIn(1, daysInMonth(year, month))

    fun occursOnDate(event: SpecialDayEvent, date: DayDate): Boolean {
        if (!event.isBuiltInActive) return false
        return when (event.repeatRule) {
            RepeatRule.NONE -> {
                event.year == date.year &&
                    event.month == date.month &&
                    clampDayForYearMonth(event.year, event.month, event.dayOfMonth) == date.dayOfMonth
            }
            RepeatRule.YEARLY -> {
                event.month == date.month &&
                    clampDayForYearMonth(date.year, event.month, event.dayOfMonth) == date.dayOfMonth
            }
            RepeatRule.CUSTOM_DAYS -> {
                val interval = event.customRepeatDays.coerceAtLeast(1)
                val baseDate = DayDate(
                    year = event.year,
                    month = event.month,
                    dayOfMonth = clampDayForYearMonth(event.year, event.month, event.dayOfMonth)
                )
                val diff = baseDate.daysUntil(date)
                diff >= 0 && diff % interval == 0
            }
        }
    }

    fun nextOccurrenceDate(
        event: SpecialDayEvent,
        fromDate: DayDate = DayDate.today()
    ): DayDate? {
        return when (event.repeatRule) {
            RepeatRule.NONE -> {
                val target = DayDate(
                    year = event.year,
                    month = event.month,
                    dayOfMonth = clampDayForYearMonth(event.year, event.month, event.dayOfMonth)
                )
                if (target >= fromDate) target else null
            }
            RepeatRule.YEARLY -> {
                val thisYearCandidate = DayDate(
                    year = fromDate.year,
                    month = event.month,
                    dayOfMonth = clampDayForYearMonth(fromDate.year, event.month, event.dayOfMonth)
                )
                if (thisYearCandidate >= fromDate) {
                    thisYearCandidate
                } else {
                    val nextYear = fromDate.year + 1
                    DayDate(
                        year = nextYear,
                        month = event.month,
                        dayOfMonth = clampDayForYearMonth(nextYear, event.month, event.dayOfMonth)
                    )
                }
            }
            RepeatRule.CUSTOM_DAYS -> {
                val interval = event.customRepeatDays.coerceAtLeast(1)
                val base = DayDate(
                    year = event.year,
                    month = event.month,
                    dayOfMonth = clampDayForYearMonth(event.year, event.month, event.dayOfMonth)
                )
                if (base >= fromDate) {
                    base
                } else {
                    val diff = base.daysUntil(fromDate)
                    val steps = (diff + interval - 1) / interval
                    base.plusDays(steps * interval)
                }
            }
        }
    }

    fun daysUntilNextOccurrence(
        event: SpecialDayEvent,
        fromDate: DayDate = DayDate.today()
    ): Int? {
        val next = nextOccurrenceDate(event, fromDate) ?: return null
        return fromDate.daysUntil(next)
    }

    fun nextMainAlarmMillis(
        event: SpecialDayEvent,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (!event.isBuiltInActive || !event.isAlarmEnabled || event.alarmMode == SpecialDayAlarmMode.NO_ALARM) {
            return null
        }
        val today = DayDate.fromEpochMillis(nowMillis)
        var candidate = nextOccurrenceDate(event, today) ?: return null
        var triggerMillis = candidate.toEpochMillis(event.alarmHour, event.alarmMinute)
        if (triggerMillis <= nowMillis) {
            if (event.repeatRule == RepeatRule.NONE) return null
            candidate = nextOccurrenceDate(event, candidate.plusDays(1)) ?: return null
            triggerMillis = candidate.toEpochMillis(event.alarmHour, event.alarmMinute)
        }
        return triggerMillis
    }

    fun nextAdvanceAlarmMillis(
        event: SpecialDayEvent,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (!event.isBuiltInActive || !event.isAlarmEnabled || event.alarmMode == SpecialDayAlarmMode.NO_ALARM) {
            return null
        }
        val daysBefore = event.effectiveAdvanceDays()
        if (daysBefore <= 0) return null

        val today = DayDate.fromEpochMillis(nowMillis)
        var occurrence = nextOccurrenceDate(event, today) ?: return null
        var advanceDate = occurrence.plusDays(-daysBefore)
        var triggerMillis = advanceDate.toEpochMillis(event.alarmHour, event.alarmMinute)

        if (triggerMillis <= nowMillis) {
            if (event.repeatRule == RepeatRule.NONE) return null
            occurrence = nextOccurrenceDate(event, occurrence.plusDays(1)) ?: return null
            advanceDate = occurrence.plusDays(-daysBefore)
            triggerMillis = advanceDate.toEpochMillis(event.alarmHour, event.alarmMinute)
            if (triggerMillis <= nowMillis) return null
        }
        return triggerMillis
    }

    fun nextReminderAlarmMillis(
        event: SpecialDayEvent,
        reminder: SpecialDayReminder,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (!event.isBuiltInActive || !reminder.isEnabled || reminder.alarmMode == SpecialDayAlarmMode.NO_ALARM) {
            return null
        }
        val today = DayDate.fromEpochMillis(nowMillis)
        val daysBefore = reminder.daysBefore.coerceAtLeast(0)
        var occurrence = nextOccurrenceDate(event, today) ?: return null
        var triggerDate = occurrence.plusDays(-daysBefore)
        var triggerMillis = triggerDate.toEpochMillis(reminder.hour, reminder.minute)

        if (triggerMillis <= nowMillis) {
            if (event.repeatRule == RepeatRule.NONE) return null
            occurrence = nextOccurrenceDate(event, occurrence.plusDays(1)) ?: return null
            triggerDate = occurrence.plusDays(-daysBefore)
            triggerMillis = triggerDate.toEpochMillis(reminder.hour, reminder.minute)
            if (triggerMillis <= nowMillis) return null
        }
        return triggerMillis
    }

    fun nextCustomAlarmMillis(
        alarm: CustomAlarm,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (!alarm.isEnabled) return null
        val today = DayDate.fromEpochMillis(nowMillis)

        return when (alarm.repeatType) {
            AlarmRepeatType.ONCE -> {
                val target = DayDate(
                    alarm.year,
                    alarm.month,
                    clampDayForYearMonth(alarm.year, alarm.month, alarm.dayOfMonth)
                )
                val millis = target.toEpochMillis(alarm.hour, alarm.minute)
                if (millis > nowMillis) millis else null
            }
            AlarmRepeatType.EVERY_DAY -> {
                val todayMillis = today.toEpochMillis(alarm.hour, alarm.minute)
                if (todayMillis > nowMillis) todayMillis else today.plusDays(1).toEpochMillis(alarm.hour, alarm.minute)
            }
            AlarmRepeatType.SELECTED_DAYS -> {
                val days = alarm.selectedWeekdaysSet()
                if (days.isEmpty()) return null
                for (offset in 0..7) {
                    val candidateDate = today.plusDays(offset)
                    if (candidateDate.dayOfWeek() in days) {
                        val candidateMillis = candidateDate.toEpochMillis(alarm.hour, alarm.minute)
                        if (candidateMillis > nowMillis) return candidateMillis
                    }
                }
                null
            }
            AlarmRepeatType.EVERY_WEEK -> {
                val anchor = DayDate(
                    alarm.year,
                    alarm.month,
                    clampDayForYearMonth(alarm.year, alarm.month, alarm.dayOfMonth)
                )
                val targetDow = anchor.dayOfWeek()
                var candidate = if (anchor >= today) anchor else today
                for (offset in 0..7) {
                    val d = candidate.plusDays(offset)
                    if (d.dayOfWeek() == targetDow) {
                        val millis = d.toEpochMillis(alarm.hour, alarm.minute)
                        if (millis > nowMillis) return millis
                    }
                }
                null
            }
            AlarmRepeatType.EVERY_MONTH -> {
                var candidate = DayDate(
                    today.year,
                    today.month,
                    clampDayForYearMonth(today.year, today.month, alarm.dayOfMonth)
                )
                val anchor = DayDate(
                    alarm.year,
                    alarm.month,
                    clampDayForYearMonth(alarm.year, alarm.month, alarm.dayOfMonth)
                )
                if (anchor > candidate) candidate = anchor
                var millis = candidate.toEpochMillis(alarm.hour, alarm.minute)
                if (millis <= nowMillis) {
                    candidate = candidate.plusMonths(1, preferredDay = alarm.dayOfMonth)
                    millis = candidate.toEpochMillis(alarm.hour, alarm.minute)
                }
                millis
            }
            AlarmRepeatType.EVERY_YEAR -> {
                var candidate = DayDate(
                    today.year,
                    alarm.month,
                    clampDayForYearMonth(today.year, alarm.month, alarm.dayOfMonth)
                )
                val anchor = DayDate(
                    alarm.year,
                    alarm.month,
                    clampDayForYearMonth(alarm.year, alarm.month, alarm.dayOfMonth)
                )
                if (anchor > candidate) candidate = anchor
                var millis = candidate.toEpochMillis(alarm.hour, alarm.minute)
                if (millis <= nowMillis) {
                    val nextYear = candidate.year + 1
                    candidate = DayDate(
                        nextYear,
                        alarm.month,
                        clampDayForYearMonth(nextYear, alarm.month, alarm.dayOfMonth)
                    )
                    millis = candidate.toEpochMillis(alarm.hour, alarm.minute)
                }
                millis
            }
        }
    }
}
