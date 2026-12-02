package com.example

import com.example.data.model.AdvanceReminder
import com.example.data.model.AlarmRepeatType
import com.example.data.model.CustomAlarm
import com.example.data.model.EventCategory
import com.example.data.model.RepeatRule
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.SpecialDayEvent
import com.example.data.model.SpecialDayReminder
import com.example.domain.DateCalculator
import com.example.domain.DayDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DateCalculatorTest {

    @Test
    fun `yearly event rolls over to next year when date already passed`() {
        val birthday = SpecialDayEvent(
            id = 1L,
            title = "Afra's Birthday",
            month = 12,
            dayOfMonth = 15,
            year = 2025,
            category = EventCategory.BIRTHDAY,
            repeatRule = RepeatRule.YEARLY
        )
        val from = DayDate(2026, 12, 20)
        val next = DateCalculator.nextOccurrenceDate(birthday, from)
        assertEquals(DayDate(2027, 12, 15), next)
    }

    @Test
    fun `non repeating past event returns null`() {
        val oneTime = SpecialDayEvent(
            id = 2L,
            title = "Graduation",
            month = 5,
            dayOfMonth = 10,
            year = 2026,
            repeatRule = RepeatRule.NONE
        )
        assertNull(DateCalculator.nextOccurrenceDate(oneTime, DayDate(2026, 6, 1)))
    }

    @Test
    fun `leap day event falls back safely on non leap year`() {
        val leapEvent = SpecialDayEvent(
            id = 3L,
            title = "Leap Day",
            month = 2,
            dayOfMonth = 29,
            year = 2024,
            repeatRule = RepeatRule.YEARLY
        )
        assertTrue(DateCalculator.occursOnDate(leapEvent, DayDate(2026, 2, 28)))
        assertFalse(DateCalculator.occursOnDate(leapEvent, DayDate(2026, 2, 27)))
    }

    @Test
    fun `advance reminder computes trigger before main event`() {
        val event = SpecialDayEvent(
            id = 4L,
            title = "Victory Day",
            month = 12,
            dayOfMonth = 16,
            year = 2026,
            alarmHour = 8,
            alarmMinute = 0,
            isAlarmEnabled = true,
            isBuiltInActive = true,
            repeatRule = RepeatRule.YEARLY,
            advanceReminder = AdvanceReminder.THREE_DAYS
        )
        val now = DayDate(2026, 12, 1).toEpochMillis(6, 0)
        val advMillis = DateCalculator.nextAdvanceAlarmMillis(event, now)
        assertNotNull(advMillis)
        assertEquals(DayDate(2026, 12, 13), DayDate.fromEpochMillis(advMillis!!))
    }

    @Test
    fun `custom alarm daily rolls to tomorrow if time already passed today`() {
        val alarm = CustomAlarm(
            id = 10L,
            name = "Wake Up",
            year = 2026,
            month = 12,
            dayOfMonth = 1,
            hour = 7,
            minute = 0,
            repeatType = AlarmRepeatType.EVERY_DAY,
            isEnabled = true
        )
        val now = DayDate(2026, 12, 1).toEpochMillis(8, 0)
        val next = DateCalculator.nextCustomAlarmMillis(alarm, now)
        assertNotNull(next)
        assertEquals(DayDate(2026, 12, 2), DayDate.fromEpochMillis(next!!))
    }

    @Test
    fun `custom alarm selected days picks next matching weekday`() {
        // Dec 1, 2026 is Tuesday (Calendar.TUESDAY = 3)
        val alarm = CustomAlarm(
            id = 11L,
            name = "Gym",
            year = 2026,
            month = 12,
            dayOfMonth = 1,
            hour = 7,
            minute = 0,
            repeatType = AlarmRepeatType.SELECTED_DAYS,
            selectedWeekdaysCsv = Calendar.FRIDAY.toString(),
            isEnabled = true
        )
        val now = DayDate(2026, 12, 1).toEpochMillis(6, 0)
        val next = DateCalculator.nextCustomAlarmMillis(alarm, now)
        assertNotNull(next)
        assertEquals(DayDate(2026, 12, 4), DayDate.fromEpochMillis(next!!))
    }

    @Test
    fun `custom alarm monthly clamps to month end safely`() {
        val alarm = CustomAlarm(
            id = 12L,
            name = "Rent",
            year = 2026,
            month = 1,
            dayOfMonth = 31,
            hour = 9,
            minute = 0,
            repeatType = AlarmRepeatType.EVERY_MONTH,
            isEnabled = true
        )
        val now = DayDate(2026, 2, 1).toEpochMillis(8, 0)
        val next = DateCalculator.nextCustomAlarmMillis(alarm, now)
        assertNotNull(next)
        assertEquals(DayDate(2026, 2, 28), DayDate.fromEpochMillis(next!!))
    }

    @Test
    fun `special day multiple reminders compute distinct trigger dates`() {
        val event = SpecialDayEvent(
            id = 15L,
            title = "Afra's Birthday",
            month = 12,
            dayOfMonth = 15,
            year = 2026,
            isAlarmEnabled = true,
            isBuiltInActive = true,
            repeatRule = RepeatRule.YEARLY
        )
        val sevenDaysBefore = SpecialDayReminder(
            id = 1L,
            specialDayId = 15L,
            daysBefore = 7,
            hour = 9,
            minute = 0,
            isEnabled = true,
            alarmMode = SpecialDayAlarmMode.BUILT_IN_ALARM
        )
        val eveningSameDay = SpecialDayReminder(
            id = 2L,
            specialDayId = 15L,
            daysBefore = 0,
            hour = 20,
            minute = 0,
            isEnabled = true,
            alarmMode = SpecialDayAlarmMode.VIDEO_ALARM
        )
        val now = DayDate(2026, 12, 1).toEpochMillis(6, 0)
        val sevenDaysMillis = DateCalculator.nextReminderAlarmMillis(event, sevenDaysBefore, now)
        val eveningMillis = DateCalculator.nextReminderAlarmMillis(event, eveningSameDay, now)

        assertEquals(DayDate(2026, 12, 8), DayDate.fromEpochMillis(sevenDaysMillis!!))
        assertEquals(DayDate(2026, 12, 15), DayDate.fromEpochMillis(eveningMillis!!))
    }
}
