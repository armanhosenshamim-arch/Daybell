package com.example.localization

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AdvanceReminder
import com.example.data.model.AlarmRepeatType
import com.example.data.model.AppLanguage
import com.example.data.model.BuiltInMusic
import com.example.data.model.BuiltInSound
import com.example.data.model.EventCategory
import com.example.data.model.PersonProfile
import com.example.data.model.RelationshipPreset
import com.example.data.model.RepeatRule
import com.example.data.model.SpecialDayAlarmMode
import com.example.data.model.ThemeMode
import com.example.domain.DayDate

interface AppStrings {
    val language: AppLanguage
    val appName: String
    val tagline: String
    val switchLanguageLabel: String
    val navHome: String
    val navCalendar: String
    val navPeople: String
    val navAlarms: String
    val navEvents: String
    val navUpcoming: String
    val navBuiltIn: String
    val navSettings: String
    val addSpecialDay: String
    val editSpecialDay: String
    val todaysSpecialEvents: String
    val noEventsToday: String
    val upcomingEvents: String
    val noUpcomingEvents: String
    val noEventsOnSelectedDate: String
    val eventsOnDate: String
    val todayJump: String
    val todayLabel: String
    val tomorrowLabel: String
    val daysLeftSuffix: String
    val passedLabel: String
    val alarmOn: String
    val alarmOff: String
    val quickBuiltInHint: String
    val exploreBuiltIn: String
    // Categories
    val catAll: String
    val catBirthday: String
    val catLoveRelationship: String
    val catAnniversary: String
    val catFamily: String
    val catCelebration: String
    val catNational: String
    val catReligious: String
    val catPersonal: String
    val catCustom: String
    val customCategoryNameLabel: String
    val customCategoryNamePlaceholder: String
    // Repeat (Special Day)
    val repeatNever: String
    val repeatYearly: String
    val repeatCustom: String
    val customRepeatDaysLabel: String
    val everyNDaysFormat: String
    // Advance Reminder
    val reminderNone: String
    val reminderOneDay: String
    val reminderThreeDays: String
    val reminderSevenDays: String
    val reminderCustom: String
    val customAdvanceDaysLabel: String
    val daysBeforeFormat: String
    // Add/Edit Form
    val dateLabel: String
    val eventNameLabel: String
    val eventNamePlaceholder: String
    val whySpecialLabel: String
    val whySpecialPlaceholder: String
    val categoryLabel: String
    val reminderTimeLabel: String
    val alarmToggleLabel: String
    val alarmToggleSubtitle: String
    val repeatLabel: String
    val reminderBeforeLabel: String
    val saveEvent: String
    val updateEvent: String
    val deleteEvent: String
    val deleteConfirmTitle: String
    val deleteConfirmMessage: String
    val cancel: String
    val confirmDelete: String
    val nameRequiredError: String
    val selectDateTitle: String
    val selectTimeTitle: String
    val confirm: String
    // All Events & Search
    val searchPlaceholder: String
    val noMatchingEvents: String
    val allEventsSubtitle: String
    val edit: String
    val delete: String
    val previewAlarm: String
    // Built-in Special Days
    val builtInTitle: String
    val builtInSubtitle: String
    val activeCountFormat: String
    val builtInAdjustDateHint: String
    // Settings
    val settingsTitle: String
    val languageSectionTitle: String
    val languageSectionDesc: String
    val englishLabel: String
    val banglaLabel: String
    val alarmExperienceTitle: String
    val alarmCallModeTitle: String
    val alarmCallModeDesc: String
    val testAlarmButton: String
    val testCallAlarmButton: String
    val snoozeDurationTitle: String
    val minutesShort: String
    val vibrateTitle: String
    val vibrateDesc: String
    val permissionsTitle: String
    val notifPermTitle: String
    val exactAlarmPermTitle: String
    val grantedLabel: String
    val neededLabel: String
    val grantButton: String
    val rebootSafeTitle: String
    val rebootSafeDesc: String
    val alarmVolumeTitle: String
    val alarmVolumeDesc: String
    val openSoundSettings: String
    // Alarm Screen & Call Mode
    val alarmTodayBadge: String
    val alarmUpcomingBadge: String
    val alarmDismiss: String
    val alarmSnooze: String
    val alarmViewDetails: String
    val callModeTitle: String
    val callModeSubtitle: String
    val callModeAnswer: String
    val callModeDismiss: String
    val snoozedToast: String
    val customSnoozeTitle: String
    // Phase 2: Alarms & Media
    val alarmsTitle: String
    val alarmsSubtitle: String
    val customAlarmsSection: String
    val specialDayAlarmsSection: String
    val createAlarm: String
    val editAlarm: String
    val noAlarmsYet: String
    val alarmNameLabel: String
    val alarmNamePlaceholder: String
    val alarmNameRequiredError: String
    val saveAlarm: String
    val updateAlarm: String
    val deleteAlarm: String
    val deleteAlarmConfirmTitle: String
    val deleteAlarmConfirmMessage: String
    val repeatOnce: String
    val repeatEveryDay: String
    val repeatSelectedDays: String
    val repeatEveryWeek: String
    val repeatEveryMonth: String
    val repeatEveryYear: String
    val selectDaysLabel: String
    val soundSectionTitle: String
    val builtInSoundsLabel: String
    val customAudioLabel: String
    val selectAudioFile: String
    val noAudioSelected: String
    val soundLabelPrefix: String
    val soundClassicAlarm: String
    val soundGentleWake: String
    val soundDigitalAlarm: String
    val soundMorningBell: String
    val soundSoftBell: String
    val soundStrongAlarm: String
    val videoAlarmTitle: String
    val videoAlarmDesc: String
    val selectVideo: String
    val changeVideo: String
    val removeVideo: String
    val noVideoSelected: String
    val videoRequiredWarning: String
    val videoAlarmBadge: String
    val customAudioBadge: String
    val videoAudioTitle: String
    val videoAudioOnDesc: String
    val videoAudioOffDesc: String
    val bgMusicTitle: String
    val bgMusicNone: String
    val bgMusicBuiltIn: String
    val bgMusicCustom: String
    val musicWarmCelebration: String
    val musicPeacefulSunrise: String
    val snoozeCustomLabel: String
    val customSnoozeMinutesField: String
    // Phase 2: Special Day Alarm Modes & Multiple Reminders
    val specialDayAlarmModeTitle: String
    val modeNoAlarm: String
    val modeBuiltInAlarm: String
    val modeCustomAudioAlarm: String
    val modeVideoAlarm: String
    val extraRemindersTitle: String
    val extraRemindersDesc: String
    val addReminder: String
    val editReminder: String
    val reminderLabelOptional: String
    val reminderLabelPlaceholder: String
    val onSpecialDayLabel: String
    val daysBeforeInputLabel: String
    val noExtraRemindersHint: String
    // Phase 4: People, Notes, Event Details, Favorites & Global Search
    val peopleTitle: String
    val peopleSubtitle: String
    val addPerson: String
    val editPerson: String
    val personNameLabel: String
    val personNamePlaceholder: String
    val personNameRequiredError: String
    val relationshipLabel: String
    val customRelationshipLabel: String
    val customRelationshipPlaceholder: String
    val relMother: String
    val relFather: String
    val relBrother: String
    val relSister: String
    val relFriend: String
    val relPartner: String
    val relWife: String
    val relHusband: String
    val relRelative: String
    val relOther: String
    val relCustom: String
    val personPhotoLabel: String
    val selectPhoto: String
    val changePhoto: String
    val removePhoto: String
    val localPhotoPrivacyHint: String
    val noPeopleYet: String
    val linkPersonLabel: String
    val noPersonLinked: String
    val deletePerson: String
    val deletePersonConfirmTitle: String
    val deletePersonConfirmMessage: String
    val specialDaysCountFormat: String
    val notesCountFormat: String
    val personSpecialDaysTitle: String
    val noPersonSpecialDays: String
    val notesTitle: String
    val addNote: String
    val editNote: String
    val notePlaceholder: String
    val noNotesYet: String
    val saveNote: String
    val noteRequiredError: String
    val deleteNoteConfirmTitle: String
    val deleteNoteConfirmMessage: String
    val favoritesSectionTitle: String
    val favoritesFilterLabel: String
    val favoriteToggleLabel: String
    val favoriteToggleDesc: String
    val eventDetailsTitle: String
    val nextReminderLabel: String
    val noReminderScheduled: String
    val reminderPreviewTitle: String
    val testAlarmAction: String
    val alarmSoundLabel: String
    val linkedPersonTitle: String
    val upcomingTomorrowHeader: String
    val upcomingInNDaysHeader: String
    val matchingPeopleSection: String
    val matchingEventsSection: String
    val globalSearchHint: String
    val privacyLocalTitle: String
    val privacyLocalDesc: String
    val builtInHolidaysAction: String
    // Phase 5: Home summary, Calendar tab, Dark Mode, Settings polish, Reliability & Notices
    val calendarSubtitle: String
    val todayBannerPrefix: String
    val nextSpecialDayTitle: String
    val activeAlarmsLabel: String
    val activeAlarmsCountFormat: String
    val quickAddLabel: String
    val openFullCalendar: String
    val daysRemainingSuffix: String
    val appearanceSectionTitle: String
    val appearanceSectionDesc: String
    val themeLightLabel: String
    val themeDarkLabel: String
    val themeSystemLabel: String
    val defaultSoundTitle: String
    val videoDefaultsTitle: String
    val fullScreenAlarmTitle: String
    val fullScreenAlarmDesc: String
    val fullScreenPermTitle: String
    val batteryOptTitle: String
    val batteryOptDesc: String
    val batteryOptRecommended: String
    val batteryOptOpenButton: String
    val mediaPickerNote: String
    val aboutSectionTitle: String
    val appVersionLabel: String
    val aboutDayBellDesc: String
    val mediaUnavailableWarning: String
    val videoFallbackNotice: String
    val audioFallbackNotice: String
    val photoSaveErrorNotice: String
    val alarmScheduleFallbackNotice: String
    val testAllAlarmsTitle: String
    val testAllAlarmsDesc: String
    val testNormalAlarmBtn: String
    val testRepeatingAlarmBtn: String
    val testVideoAlarmBtn: String
    val testCustomSoundAlarmBtn: String
    val testNotificationAlarmBtn: String
    val testDiagnosticsBtn: String
    val diagnosticsPassedFormat: String
    val diagnosticsIssueNotice: String
    val muteLabel: String
    val unmuteLabel: String
    // Final Phase: Empty States, Friendly Errors, Onboarding, Backup/Restore & Privacy
    val noPeopleSubtitle: String
    val noAlarmsSubtitle: String
    val noSpecialDaysYet: String
    val noSpecialDaysSubtitle: String
    val genericErrorNotice: String
    val onboardingStepFormat: String
    val onboardingNext: String
    val onboardingSkip: String
    val onboardingStart: String
    val onboardingLangTitle: String
    val onboardingLangDesc: String
    val onboardingNotifTitle: String
    val onboardingNotifDesc: String
    val onboardingNotifGrant: String
    val onboardingGrantedBadge: String
    val onboardingAlarmTitle: String
    val onboardingAlarmDesc: String
    val onboardingOpenSettings: String
    val onboardingReadyTitle: String
    val onboardingReadyDesc: String
    val alarmSectionTitle: String
    val videoAlarmSectionTitle: String
    val permissionsSubSectionTitle: String
    val backupSectionTitle: String
    val backupSectionDesc: String
    val backupIncludedNote: String
    val exportBackupButton: String
    val importBackupButton: String
    val resetAppDataButton: String
    val exportSuccessNotice: String
    val exportErrorNotice: String
    val importConfirmTitle: String
    val importConfirmMessage: String
    val importConfirmAction: String
    val importSuccessTitle: String
    val importSuccessSummaryFormat: String
    val importMissingMediaNoteFormat: String
    val importInvalidError: String
    val importReadError: String
    val resetConfirmTitle: String
    val resetConfirmMessage: String
    val resetAcknowledgeLabel: String
    val resetConfirmAction: String
    val resetSuccessNotice: String
    val privacyButtonTitle: String
    val privacyDialogTitle: String
    val privacyPointLocalTitle: String
    val privacyPointLocalDesc: String
    val privacyPointMediaTitle: String
    val privacyPointMediaDesc: String
    val privacyPointPermsTitle: String
    val privacyPointPermsDesc: String
    val closeButton: String
    // Month & Weekday names
    val monthNames: List<String>
    val monthShortNames: List<String>
    val weekdayShortNames: List<String>
    val weekdaySingleLetters: List<String>

    fun themeModeLabel(mode: ThemeMode): String = when (mode) {
        ThemeMode.LIGHT -> themeLightLabel
        ThemeMode.DARK -> themeDarkLabel
        ThemeMode.SYSTEM -> themeSystemLabel
    }

    fun formatDaysRemaining(daysUntil: Int): String = when {
        daysUntil <= 0 -> todayLabel
        daysUntil == 1 -> upcomingTomorrowHeader
        else -> "${formatNumber(daysUntil)} $daysRemainingSuffix"
    }

    fun categoryLabel(category: EventCategory, customCategoryName: String = ""): String {
        if (category == EventCategory.CUSTOM && customCategoryName.isNotBlank()) {
            return customCategoryName
        }
        return when (category) {
            EventCategory.BIRTHDAY -> catBirthday
            EventCategory.LOVE_RELATIONSHIP -> catLoveRelationship
            EventCategory.ANNIVERSARY -> catAnniversary
            EventCategory.FAMILY -> catFamily
            EventCategory.CELEBRATION -> catCelebration
            EventCategory.NATIONAL -> catNational
            EventCategory.RELIGIOUS -> catReligious
            EventCategory.PERSONAL -> catPersonal
            EventCategory.CUSTOM -> catCustom
        }
    }

    fun relationshipLabel(preset: RelationshipPreset, customRelationship: String = ""): String = when (preset) {
        RelationshipPreset.MOTHER -> relMother
        RelationshipPreset.FATHER -> relFather
        RelationshipPreset.BROTHER -> relBrother
        RelationshipPreset.SISTER -> relSister
        RelationshipPreset.FRIEND -> relFriend
        RelationshipPreset.PARTNER -> relPartner
        RelationshipPreset.WIFE -> relWife
        RelationshipPreset.HUSBAND -> relHusband
        RelationshipPreset.RELATIVE -> relRelative
        RelationshipPreset.OTHER -> relOther
        RelationshipPreset.CUSTOM -> customRelationship.trim().ifBlank { relCustom }
    }

    fun relationshipDisplay(person: PersonProfile): String =
        relationshipLabel(person.relationshipPreset, person.customRelationship)

    fun formatUpcomingBucket(daysUntil: Int): String = when {
        daysUntil <= 0 -> todayLabel
        daysUntil == 1 -> upcomingTomorrowHeader
        else -> upcomingInNDaysHeader.replace("{n}", formatNumber(daysUntil))
    }

    fun repeatLabel(rule: RepeatRule, customDays: Int): String = when (rule) {
        RepeatRule.NONE -> repeatNever
        RepeatRule.YEARLY -> repeatYearly
        RepeatRule.CUSTOM_DAYS -> everyNDaysFormat.replace("{n}", formatNumber(customDays.coerceAtLeast(1)))
    }

    fun alarmRepeatLabel(type: AlarmRepeatType, selectedWeekdays: Set<Int> = emptySet()): String = when (type) {
        AlarmRepeatType.ONCE -> repeatOnce
        AlarmRepeatType.EVERY_DAY -> repeatEveryDay
        AlarmRepeatType.SELECTED_DAYS -> {
            if (selectedWeekdays.isEmpty()) {
                repeatSelectedDays
            } else {
                selectedWeekdays.sorted().joinToString(", ") { dow ->
                    weekdayShortNames.getOrElse(dow - 1) { "" }
                }
            }
        }
        AlarmRepeatType.EVERY_WEEK -> repeatEveryWeek
        AlarmRepeatType.EVERY_MONTH -> repeatEveryMonth
        AlarmRepeatType.EVERY_YEAR -> repeatEveryYear
    }

    fun builtInSoundLabel(sound: BuiltInSound): String = when (sound) {
        BuiltInSound.CLASSIC_ALARM -> soundClassicAlarm
        BuiltInSound.GENTLE_WAKE_UP -> soundGentleWake
        BuiltInSound.DIGITAL_ALARM -> soundDigitalAlarm
        BuiltInSound.MORNING_BELL -> soundMorningBell
        BuiltInSound.SOFT_BELL -> soundSoftBell
        BuiltInSound.STRONG_ALARM -> soundStrongAlarm
    }

    fun builtInMusicLabel(music: BuiltInMusic): String = when (music) {
        BuiltInMusic.WARM_CELEBRATION -> musicWarmCelebration
        BuiltInMusic.PEACEFUL_SUNRISE -> musicPeacefulSunrise
    }

    fun specialDayAlarmModeLabel(mode: SpecialDayAlarmMode): String = when (mode) {
        SpecialDayAlarmMode.NO_ALARM -> modeNoAlarm
        SpecialDayAlarmMode.BUILT_IN_ALARM -> modeBuiltInAlarm
        SpecialDayAlarmMode.CUSTOM_AUDIO_ALARM -> modeCustomAudioAlarm
        SpecialDayAlarmMode.VIDEO_ALARM -> modeVideoAlarm
    }

    fun advanceReminderLabel(reminder: AdvanceReminder, customDays: Int): String = when (reminder) {
        AdvanceReminder.NONE -> reminderNone
        AdvanceReminder.ONE_DAY -> reminderOneDay
        AdvanceReminder.THREE_DAYS -> reminderThreeDays
        AdvanceReminder.SEVEN_DAYS -> reminderSevenDays
        AdvanceReminder.CUSTOM_DAYS -> daysBeforeFormat.replace("{n}", formatNumber(customDays.coerceAtLeast(1)))
    }

    fun formatDaysBefore(daysBefore: Int): String = when (daysBefore) {
        0 -> onSpecialDayLabel
        1 -> reminderOneDay
        else -> daysBeforeFormat.replace("{n}", formatNumber(daysBefore))
    }

    fun formatNumber(number: Int): String {
        val raw = number.toString()
        if (language == AppLanguage.ENGLISH) return raw
        return toBanglaDigits(raw)
    }

    fun formatMonthYear(year: Int, month: Int): String {
        val mName = monthNames.getOrElse(month - 1) { "" }
        return "$mName ${formatNumber(year)}"
    }

    fun formatDate(month: Int, dayOfMonth: Int, year: Int? = null): String {
        val mName = monthShortNames.getOrElse(month - 1) { "" }
        val dayStr = formatNumber(dayOfMonth)
        return if (year != null) {
            "$dayStr $mName, ${formatNumber(year)}"
        } else {
            "$dayStr $mName"
        }
    }

    fun formatDate(date: DayDate, includeYear: Boolean = true): String =
        formatDate(date.month, date.dayOfMonth, if (includeYear) date.year else null)

    fun formatTime(hour24: Int, minute: Int): String {
        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minPadded = minute.toString().padStart(2, '0')
        return if (language == AppLanguage.ENGLISH) {
            val amPm = if (isPm) "PM" else "AM"
            "$hour12:$minPadded $amPm"
        } else {
            val period = when {
                hour24 < 5 -> "রাত"
                hour24 < 12 -> "সকাল"
                hour24 < 16 -> "দুপুর"
                hour24 < 18 -> "বিকাল"
                hour24 < 20 -> "সন্ধ্যা"
                else -> "রাত"
            }
            "$period ${toBanglaDigits(hour12.toString())}:${toBanglaDigits(minPadded)}"
        }
    }

    fun formatCountdown(daysUntil: Int?): String = when {
        daysUntil == null -> passedLabel
        daysUntil == 0 -> todayLabel
        daysUntil == 1 -> tomorrowLabel
        daysUntil < 0 -> passedLabel
        else -> "${formatNumber(daysUntil)} $daysLeftSuffix"
    }

    companion object {
        private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

        fun toBanglaDigits(input: String): String = buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') {
                    append(banglaDigits[ch - '0'])
                } else {
                    append(ch)
                }
            }
        }

        fun forLanguage(language: AppLanguage): AppStrings = when (language) {
            AppLanguage.ENGLISH -> EnStrings
            AppLanguage.BANGLA -> BnStrings
        }
    }
}

object EnStrings : AppStrings {
    override val language = AppLanguage.ENGLISH
    override val appName = "DayBell"
    override val tagline = "Special Day Calendar & Smart Alarm"
    override val switchLanguageLabel = "বাংলা"
    override val navHome = "Home"
    override val navCalendar = "Calendar"
    override val navPeople = "People"
    override val navAlarms = "Alarms"
    override val navEvents = "Upcoming"
    override val navUpcoming = "Upcoming"
    override val navBuiltIn = "Built-in"
    override val navSettings = "Settings"
    override val addSpecialDay = "Add Special Day"
    override val editSpecialDay = "Edit Special Day"
    override val todaysSpecialEvents = "Today's Special Days"
    override val noEventsToday = "No special days today."
    override val upcomingEvents = "Upcoming Events"
    override val noUpcomingEvents = "No upcoming events yet. Tap + Add Special Day or enable built-in holidays."
    override val noEventsOnSelectedDate = "No active special day on this date."
    override val eventsOnDate = "Events on {date}"
    override val todayJump = "Today"
    override val todayLabel = "Today"
    override val tomorrowLabel = "1 day left"
    override val daysLeftSuffix = "days left"
    override val passedLabel = "Past"
    override val alarmOn = "Alarm ON"
    override val alarmOff = "Alarm OFF"
    override val quickBuiltInHint = "Want alerts for Eid, Pohela Boishakh, or Independence Day?"
    override val exploreBuiltIn = "Choose Built-in Days"
    override val catAll = "All"
    override val catBirthday = "Birthday"
    override val catLoveRelationship = "Love"
    override val catAnniversary = "Anniversary"
    override val catFamily = "Family"
    override val catCelebration = "Celebration"
    override val catNational = "National"
    override val catReligious = "Religious"
    override val catPersonal = "Personal"
    override val catCustom = "Custom"
    override val customCategoryNameLabel = "Custom Category Name"
    override val customCategoryNamePlaceholder = "e.g., First Meeting"
    override val repeatNever = "Never"
    override val repeatYearly = "Every Year"
    override val repeatCustom = "Custom"
    override val customRepeatDaysLabel = "Repeat every (days)"
    override val everyNDaysFormat = "Every {n} days"
    override val reminderNone = "None"
    override val reminderOneDay = "1 day before"
    override val reminderThreeDays = "3 days before"
    override val reminderSevenDays = "7 days before"
    override val reminderCustom = "Custom"
    override val customAdvanceDaysLabel = "Remind days before"
    override val daysBeforeFormat = "{n} days before"
    override val dateLabel = "Date"
    override val eventNameLabel = "Event Name"
    override val eventNamePlaceholder = "e.g., Afra's Birthday"
    override val whySpecialLabel = "Why is this day special? (Optional)"
    override val whySpecialPlaceholder = "My special person's birthday ❤️"
    override val categoryLabel = "Category"
    override val reminderTimeLabel = "Reminder Time"
    override val alarmToggleLabel = "Smart Alarm"
    override val alarmToggleSubtitle = "Ring and show full-screen reminder even when closed"
    override val repeatLabel = "Repeat"
    override val reminderBeforeLabel = "Remind Before Date"
    override val saveEvent = "Save Special Day"
    override val updateEvent = "Update Special Day"
    override val deleteEvent = "Delete Event"
    override val deleteConfirmTitle = "Delete Special Day?"
    override val deleteConfirmMessage = "This will remove the event and cancel its scheduled alarm."
    override val cancel = "Cancel"
    override val confirmDelete = "Delete"
    override val nameRequiredError = "Please enter an event name"
    override val selectDateTitle = "Choose Date"
    override val selectTimeTitle = "Choose Reminder Time"
    override val confirm = "Confirm"
    override val searchPlaceholder = "Search person, event, notes, date..."
    override val noMatchingEvents = "No people or events match your search."
    override val allEventsSubtitle = "Global search across people, events, notes & dates"
    override val edit = "Edit"
    override val delete = "Delete"
    override val previewAlarm = "Preview Alarm"
    override val builtInTitle = "Built-in Special Days"
    override val builtInSubtitle = "Check only the holidays you want DayBell to remind you about. Unchecked items will not trigger alarms."
    override val activeCountFormat = "{n} active alarms"
    override val builtInAdjustDateHint = "Tap any item to adjust its date or reminder time."
    override val settingsTitle = "Settings"
    override val languageSectionTitle = "App Language"
    override val languageSectionDesc = "Switch between English and বাংলা instantly across all screens and alarms."
    override val englishLabel = "English"
    override val banglaLabel = "বাংলা"
    override val alarmExperienceTitle = "Alarm Experience"
    override val alarmCallModeTitle = "Alarm Call Mode"
    override val alarmCallModeDesc = "Show reminders as an incoming-call-style screen (Answer / Dismiss) inside DayBell."
    override val testAlarmButton = "Preview Standard Alarm"
    override val testCallAlarmButton = "Preview Call Mode UI"
    override val snoozeDurationTitle = "Default Snooze Duration"
    override val minutesShort = "min"
    override val vibrateTitle = "Vibrate on Alarm"
    override val vibrateDesc = "Vibrate device while reminder alarm is ringing"
    override val permissionsTitle = "Alarm Reliability & Permissions"
    override val notifPermTitle = "Notification Permission"
    override val exactAlarmPermTitle = "Exact Alarm Scheduling"
    override val grantedLabel = "Active"
    override val neededLabel = "Permission Needed"
    override val grantButton = "Allow"
    override val rebootSafeTitle = "Reboot Protection Enabled"
    override val rebootSafeDesc = "All custom alarms and special-day reminders are stored locally and automatically restored after phone restart."
    override val alarmVolumeTitle = "Alarm Audio & Volume"
    override val alarmVolumeDesc = "DayBell plays sound and video alarms through Android's Alarm audio stream so they ring reliably even when notifications are quiet."
    override val openSoundSettings = "System Sound Settings"
    override val alarmTodayBadge = "TODAY"
    override val alarmUpcomingBadge = "UPCOMING REMINDER"
    override val alarmDismiss = "Dismiss"
    override val alarmSnooze = "Snooze"
    override val alarmViewDetails = "View Details"
    override val callModeTitle = "Special Day Reminder"
    override val callModeSubtitle = "DayBell Smart Alarm"
    override val callModeAnswer = "Answer / View"
    override val callModeDismiss = "Dismiss"
    override val snoozedToast = "Snoozed for {n} minutes"
    override val customSnoozeTitle = "Custom Snooze"
    override val alarmsTitle = "Alarms"
    override val alarmsSubtitle = "Custom alarms, sound & video alarms"
    override val customAlarmsSection = "Custom Alarms"
    override val specialDayAlarmsSection = "Special Day Alarms"
    override val createAlarm = "Create Alarm"
    override val editAlarm = "Edit Alarm"
    override val noAlarmsYet = "No alarms yet."
    override val noAlarmsSubtitle = "Create your first alarm."
    override val noPeopleYet = "No people added yet."
    override val noPeopleSubtitle = "Add someone important to remember their special days."
    override val noSpecialDaysYet = "No special days yet."
    override val noSpecialDaysSubtitle = "Add an important date to remember it."
    override val mediaUnavailableWarning = "Selected media file is unavailable or removed. Built-in fallback sound will play instead."
    override val videoFallbackNotice = "This video is no longer available. Please select another video."
    override val audioFallbackNotice = "This audio file is no longer available. Playing built-in sound instead."
    override val photoSaveErrorNotice = "Could not load selected photo. Please try another image."
    override val alarmScheduleFallbackNotice = "Exact alarm permission is off — using power-friendly backup alarm timing."
    override val genericErrorNotice = "Something went wrong. Please try again."
    override val onboardingStepFormat = "Step {n} of 4"
    override val onboardingNext = "Next"
    override val onboardingSkip = "Skip"
    override val onboardingStart = "Start Using DayBell"
    override val onboardingLangTitle = "Choose Your Language"
    override val onboardingLangDesc = "DayBell works completely in English and বাংলা. You can switch anytime."
    override val onboardingNotifTitle = "Allow Notifications"
    override val onboardingNotifDesc = "DayBell needs notifications to remind you on birthdays, anniversaries, and custom alarms."
    override val onboardingNotifGrant = "Allow Notifications"
    override val onboardingGrantedBadge = "Permission Granted ✓"
    override val onboardingAlarmTitle = "Reliable Alarm Permissions"
    override val onboardingAlarmDesc = "Allow exact alarms and lock-screen alerts so DayBell rings on time even when your phone is asleep."
    override val onboardingOpenSettings = "Open Settings"
    override val onboardingReadyTitle = "You're All Set!"
    override val onboardingReadyDesc = "DayBell is ready to remember your special days."
    override val alarmSectionTitle = "Alarm"
    override val videoAlarmSectionTitle = "Video Alarm"
    override val permissionsSubSectionTitle = "Permissions & Reliability"
    override val backupSectionTitle = "Backup & Restore"
    override val backupSectionDesc = "Save your people, special days, reminders, alarms, notes, and settings to a local JSON file, or restore anytime."
    override val backupIncludedNote = "Included: People, special days, reminders, custom alarms, notes & settings.\nNot included: Device photos, audio & video files stay on your phone and are not embedded in JSON backups."
    override val exportBackupButton = "Export Backup"
    override val importBackupButton = "Import Backup"
    override val resetAppDataButton = "Reset App Data"
    override val exportSuccessNotice = "Backup exported successfully."
    override val exportErrorNotice = "Could not export backup file. Please try again."
    override val importConfirmTitle = "Import Backup?"
    override val importConfirmMessage = "This will replace your current DayBell events, people, notes, alarms, and settings with the selected backup. Local photo, audio & video files are not embedded in JSON backups."
    override val importConfirmAction = "Restore Backup"
    override val importSuccessTitle = "Backup Restored"
    override val importSuccessSummaryFormat = "Restored {p} people, {e} special days, {a} alarms, and {n} notes."
    override val importMissingMediaNoteFormat = "{m} linked photo, audio, or video item(s) could not be found on this device. Re-select them if needed."
    override val importInvalidError = "This file is not a valid DayBell backup."
    override val importReadError = "Could not read the selected backup file."
    override val resetConfirmTitle = "Reset All App Data?"
    override val resetConfirmMessage = "This will permanently delete your DayBell events, people, photos, notes, alarms and settings."
    override val resetAcknowledgeLabel = "I understand this cannot be undone"
    override val resetConfirmAction = "Delete Everything"
    override val resetSuccessNotice = "All DayBell data has been reset."
    override val privacyButtonTitle = "Privacy & Data Protection"
    override val privacyDialogTitle = "Your Privacy on DayBell"
    override val privacyPointLocalTitle = "Offline & Device-Only"
    override val privacyPointLocalDesc = "All your events, special days, personal notes, alarms, and settings are stored strictly on your device. Nothing is uploaded anywhere, and there is no tracking or analytics."
    override val privacyPointMediaTitle = "Photos, Audio & Videos"
    override val privacyPointMediaDesc = "Person photos are stored only inside DayBell's private local folder. Selected audio and video files are used strictly to play your alarms."
    override val privacyPointPermsTitle = "Why Permissions Are Requested"
    override val privacyPointPermsDesc = "• Notifications: show birthday, event, and alarm alerts.\n• Exact Alarms: ring at the exact scheduled minute.\n• Full-Screen Alarm: display the alarm screen over lock screen.\n• Reboot & Vibration: restore alarms after restart and vibrate while ringing."
    override val closeButton = "Close"
    override val alarmNameLabel = "Alarm Name"
    override val alarmNamePlaceholder = "e.g., Wake Up"
    override val alarmNameRequiredError = "Please enter an alarm name"
    override val saveAlarm = "Save Alarm"
    override val updateAlarm = "Update Alarm"
    override val deleteAlarm = "Delete Alarm"
    override val deleteAlarmConfirmTitle = "Delete Alarm?"
    override val deleteAlarmConfirmMessage = "This will permanently remove the alarm and cancel its schedule."
    override val repeatOnce = "Once"
    override val repeatEveryDay = "Every Day"
    override val repeatSelectedDays = "Selected Days"
    override val repeatEveryWeek = "Every Week"
    override val repeatEveryMonth = "Every Month"
    override val repeatEveryYear = "Every Year"
    override val selectDaysLabel = "Select Days"
    override val soundSectionTitle = "Alarm Sound"
    override val builtInSoundsLabel = "Built-in Sounds"
    override val customAudioLabel = "Custom Audio"
    override val selectAudioFile = "Select Audio File"
    override val noAudioSelected = "No audio file selected yet"
    override val soundLabelPrefix = "Sound:"
    override val soundClassicAlarm = "Classic Alarm"
    override val soundGentleWake = "Gentle Wake Up"
    override val soundDigitalAlarm = "Digital Alarm"
    override val soundMorningBell = "Morning Bell"
    override val soundSoftBell = "Soft Bell"
    override val soundStrongAlarm = "Strong Alarm"
    override val videoAlarmTitle = "Video Alarm"
    override val videoAlarmDesc = "Play a selected video from your phone on the full-screen alarm"
    override val selectVideo = "Select Video"
    override val changeVideo = "Change Video"
    override val removeVideo = "Remove Video"
    override val noVideoSelected = "No video selected yet"
    override val videoRequiredWarning = "Select a video file to activate Video Alarm"
    override val videoAlarmBadge = "Video Alarm"
    override val customAudioBadge = "Custom Audio"
    override val videoAudioTitle = "Video Audio"
    override val videoAudioOnDesc = "Play the video's original music/audio"
    override val videoAudioOffDesc = "Mute video and play separate background music or alarm sound"
    override val bgMusicTitle = "Background Music"
    override val bgMusicNone = "None"
    override val bgMusicBuiltIn = "Built-in Music"
    override val bgMusicCustom = "User-Selected Audio"
    override val musicWarmCelebration = "Warm Celebration"
    override val musicPeacefulSunrise = "Peaceful Sunrise"
    override val snoozeCustomLabel = "Custom"
    override val customSnoozeMinutesField = "Minutes (1–60)"
    override val specialDayAlarmModeTitle = "Alarm Type"
    override val modeNoAlarm = "No Alarm"
    override val modeBuiltInAlarm = "Built-in Alarm"
    override val modeCustomAudioAlarm = "Custom Alarm Sound"
    override val modeVideoAlarm = "Custom Video Alarm"
    override val extraRemindersTitle = "Multiple Reminders"
    override val extraRemindersDesc = "Add extra reminders for this special day (e.g., 7 days before, evening reminder, each with its own sound or video)."
    override val addReminder = "Add Reminder"
    override val editReminder = "Edit Reminder"
    override val reminderLabelOptional = "Reminder Note (Optional)"
    override val reminderLabelPlaceholder = "e.g., Evening celebration reminder"
    override val onSpecialDayLabel = "On special day"
    override val daysBeforeInputLabel = "Days before date (0 = same day)"
    override val noExtraRemindersHint = "No extra reminders added yet."
    // Phase 4
    override val peopleTitle = "People"
    override val peopleSubtitle = "Keep memories, photos & special dates for people who matter"
    override val addPerson = "Add Person"
    override val editPerson = "Edit Person"
    override val personNameLabel = "Person Name"
    override val personNamePlaceholder = "e.g., Afra"
    override val personNameRequiredError = "Please enter a name"
    override val relationshipLabel = "Relationship"
    override val customRelationshipLabel = "Custom Relationship"
    override val customRelationshipPlaceholder = "e.g., My Best Person ❤️"
    override val relMother = "Mother"
    override val relFather = "Father"
    override val relBrother = "Brother"
    override val relSister = "Sister"
    override val relFriend = "Friend"
    override val relPartner = "Partner"
    override val relWife = "Wife"
    override val relHusband = "Husband"
    override val relRelative = "Relative"
    override val relOther = "Other"
    override val relCustom = "Custom"
    override val personPhotoLabel = "Person Photo (Optional)"
    override val selectPhoto = "Select Photo"
    override val changePhoto = "Change Photo"
    override val removePhoto = "Remove Photo"
    override val localPhotoPrivacyHint = "Stored privately on your phone only — never uploaded anywhere."
    override val linkPersonLabel = "Person (Optional)"
    override val noPersonLinked = "No person linked"
    override val deletePerson = "Delete Person"
    override val deletePersonConfirmTitle = "Delete Person Profile?"
    override val deletePersonConfirmMessage = "This removes the profile and its personal notes. Linked special days will stay in your calendar."
    override val specialDaysCountFormat = "{n} special days"
    override val notesCountFormat = "{n} notes"
    override val personSpecialDaysTitle = "Special Days"
    override val noPersonSpecialDays = "No special days added for this person yet."
    override val notesTitle = "Personal Notes"
    override val addNote = "Add Note"
    override val editNote = "Edit Note"
    override val notePlaceholder = "Write a memory or why this is special..."
    override val noNotesYet = "No personal notes yet."
    override val saveNote = "Save Note"
    override val noteRequiredError = "Please write a note"
    override val deleteNoteConfirmTitle = "Delete Note?"
    override val deleteNoteConfirmMessage = "Remove this personal note permanently?"
    override val favoritesSectionTitle = "Favorites"
    override val favoritesFilterLabel = "Favorites"
    override val favoriteToggleLabel = "Mark as Favorite"
    override val favoriteToggleDesc = "Keep at the top of Home and People for quick access"
    override val eventDetailsTitle = "Event Details"
    override val nextReminderLabel = "Next Reminder"
    override val noReminderScheduled = "Alarm disabled"
    override val reminderPreviewTitle = "Reminder Preview"
    override val testAlarmAction = "Test Alarm"
    override val alarmSoundLabel = "Sound / Media"
    override val linkedPersonTitle = "For"
    override val upcomingTomorrowHeader = "Tomorrow"
    override val upcomingInNDaysHeader = "In {n} Days"
    override val matchingPeopleSection = "People"
    override val matchingEventsSection = "Special Days"
    override val globalSearchHint = "Search people, special days, notes, relationships..."
    override val privacyLocalTitle = "100% Local & Private Storage"
    override val privacyLocalDesc = "Your photos, notes, alarms, and special dates stay strictly on your device and are structured cleanly for future backup."
    override val builtInHolidaysAction = "Built-in Days"
    override val calendarSubtitle = "Browse special dates by month and tap any day"
    override val todayBannerPrefix = "Today"
    override val nextSpecialDayTitle = "Next Special Day"
    override val activeAlarmsLabel = "Active Alarms"
    override val activeAlarmsCountFormat = "{n} active"
    override val quickAddLabel = "Quick Add"
    override val openFullCalendar = "Full Calendar"
    override val daysRemainingSuffix = "days remaining"
    override val appearanceSectionTitle = "Appearance"
    override val appearanceSectionDesc = "Choose Light Mode, Dark Mode, or follow your phone's system theme."
    override val themeLightLabel = "Light Mode"
    override val themeDarkLabel = "Dark Mode"
    override val themeSystemLabel = "System Default"
    override val defaultSoundTitle = "Default Alarm Sound"
    override val videoDefaultsTitle = "Video Alarm Defaults"
    override val fullScreenAlarmTitle = "Full-Screen Alarm"
    override val fullScreenAlarmDesc = "Open the full-screen alarm view automatically over lock screen when an alarm rings."
    override val fullScreenPermTitle = "Full-Screen Intent Permission"
    override val batteryOptTitle = "Battery Optimization"
    override val batteryOptDesc = "Allow unrestricted battery usage so scheduled alarms and video reminders ring reliably while idle."
    override val batteryOptRecommended = "Check Settings"
    override val batteryOptOpenButton = "Battery Settings"
    override val mediaPickerNote = "Photos, audio & videos use Android's privacy-safe picker — no broad storage permission needed."
    override val aboutSectionTitle = "About DayBell"
    override val appVersionLabel = "Version"
    override val aboutDayBellDesc = "A calm, reliable special-day calendar, memory keeper, and smart alarm built to work offline and stay private."
    override val testAllAlarmsTitle = "Test All Alarms (Debug)"
    override val testAllAlarmsDesc = "Verify every alarm experience, notification actions, and schedule recovery."
    override val testNormalAlarmBtn = "Normal"
    override val testRepeatingAlarmBtn = "Repeating"
    override val testVideoAlarmBtn = "Video"
    override val testCustomSoundAlarmBtn = "Custom Sound"
    override val testNotificationAlarmBtn = "Notification"
    override val testDiagnosticsBtn = "Run Alarm Self-Check"
    override val diagnosticsPassedFormat = "Self-check passed: {n} schedules verified & reboot-safe."
    override val diagnosticsIssueNotice = "Some alarms used fallback scheduling. Allow exact alarms for pinpoint timing."
    override val muteLabel = "Mute"
    override val unmuteLabel = "Unmute"
    override val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    override val monthShortNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    override val weekdayShortNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    override val weekdaySingleLetters = listOf("S", "M", "T", "W", "T", "F", "S")
}

object BnStrings : AppStrings {
    override val language = AppLanguage.BANGLA
    override val appName = "DayBell"
    override val tagline = "বিশেষ দিনের ক্যালেন্ডার ও স্মার্ট অ্যালার্ম"
    override val switchLanguageLabel = "English"
    override val navHome = "হোম"
    override val navCalendar = "ক্যালেন্ডার"
    override val navPeople = "মানুষ"
    override val navAlarms = "অ্যালার্ম"
    override val navEvents = "আসন্ন"
    override val navUpcoming = "আসন্ন"
    override val navBuiltIn = "বিশেষ দিন"
    override val navSettings = "সেটিংস"
    override val addSpecialDay = "বিশেষ দিন যোগ করুন"
    override val editSpecialDay = "বিশেষ দিন সম্পাদনা"
    override val todaysSpecialEvents = "আজকের বিশেষ দিন"
    override val noEventsToday = "আজ কোনো বিশেষ দিন নেই।"
    override val upcomingEvents = "আসন্ন বিশেষ দিনসমূহ"
    override val noUpcomingEvents = "এখনো কোনো আসন্ন দিন নেই। + বিশেষ দিন যোগ করুন অথবা বিল্ট-ইন দিন সক্রিয় করুন।"
    override val noEventsOnSelectedDate = "এই তারিখে কোনো সক্রিয় বিশেষ দিন নেই।"
    override val eventsOnDate = "{date}-এর ইভেন্ট"
    override val todayJump = "আজ"
    override val todayLabel = "আজ"
    override val tomorrowLabel = "১ দিন বাকি"
    override val daysLeftSuffix = "দিন বাকি"
    override val passedLabel = "অতীত"
    override val alarmOn = "অ্যালার্ম চালু"
    override val alarmOff = "অ্যালার্ম বন্ধ"
    override val quickBuiltInHint = "ঈদ, পহেলা বৈশাখ বা স্বাধীনতা দিবসের অ্যালার্ম চান?"
    override val exploreBuiltIn = "বিল্ট-ইন দিন বেছে নিন"
    override val catAll = "সব"
    override val catBirthday = "জন্মদিন"
    override val catLoveRelationship = "ভালোবাসা"
    override val catAnniversary = "বার্ষিকী"
    override val catFamily = "পরিবার"
    override val catCelebration = "উদযাপন"
    override val catNational = "জাতীয়"
    override val catReligious = "ধর্মীয়"
    override val catPersonal = "ব্যক্তিগত"
    override val catCustom = "কাস্টম"
    override val customCategoryNameLabel = "কাস্টম ক্যাটাগরির নাম"
    override val customCategoryNamePlaceholder = "যেমন: প্রথম দেখা"
    override val repeatNever = "কখনোই না"
    override val repeatYearly = "প্রতি বছর"
    override val repeatCustom = "কাস্টম"
    override val customRepeatDaysLabel = "কত দিন পরপর পুনরাবৃত্তি"
    override val everyNDaysFormat = "প্রতি {n} দিন পর"
    override val reminderNone = "প্রয়োজন নেই"
    override val reminderOneDay = "১ দিন আগে"
    override val reminderThreeDays = "৩ দিন আগে"
    override val reminderSevenDays = "৭ দিন আগে"
    override val reminderCustom = "কাস্টম"
    override val customAdvanceDaysLabel = "কত দিন আগে রিমাইন্ডার"
    override val daysBeforeFormat = "{n} দিন আগে"
    override val dateLabel = "তারিখ"
    override val eventNameLabel = "ইভেন্টের নাম"
    override val eventNamePlaceholder = "যেমন: আফরার জন্মদিন"
    override val whySpecialLabel = "এই দিনটি কেন বিশেষ? (ঐচ্ছিক)"
    override val whySpecialPlaceholder = "আমার প্রিয় মানুষের জন্মদিন ❤️"
    override val categoryLabel = "ক্যাটাগরি"
    override val reminderTimeLabel = "রিমাইন্ডার সময়"
    override val alarmToggleLabel = "স্মার্ট অ্যালার্ম"
    override val alarmToggleSubtitle = "অ্যাপ বন্ধ থাকলেও ফুল-স্ক্রিন রিমাইন্ডার অ্যালার্ম বাজবে"
    override val repeatLabel = "পুনরাবৃত্তি"
    override val reminderBeforeLabel = "তারিখের আগে রিমাইন্ডার"
    override val saveEvent = "বিশেষ দিন সংরক্ষণ করুন"
    override val updateEvent = "আপডেট করুন"
    override val deleteEvent = "ইভেন্ট মুছুন"
    override val deleteConfirmTitle = "বিশেষ দিন মুছে ফেলবেন?"
    override val deleteConfirmMessage = "এটি ইভেন্টটি মুছে ফেলবে এবং নির্ধারিত অ্যালার্ম বাতিল করবে।"
    override val cancel = "বাতিল"
    override val confirmDelete = "মুছুন"
    override val nameRequiredError = "অনুগ্রহ করে ইভেন্টের নাম লিখুন"
    override val selectDateTitle = "তারিখ নির্বাচন করুন"
    override val selectTimeTitle = "রিমাইন্ডারের সময় নির্বাচন করুন"
    override val confirm = "নিশ্চিত"
    override val searchPlaceholder = "মানুষ, ইভেন্ট, নোট বা তারিখ খুঁজুন..."
    override val noMatchingEvents = "খুঁজে পাওয়া কোনো মানুষ বা ইভেন্ট নেই।"
    override val allEventsSubtitle = "মানুষ, ইভেন্ট, নোট ও তারিখ একসাথে খুঁজুন"
    override val edit = "সম্পাদনা"
    override val delete = "মুছুন"
    override val previewAlarm = "অ্যালার্ম প্রিভিউ"
    override val builtInTitle = "বিল্ট-ইন বিশেষ দিন"
    override val builtInSubtitle = "যে দিনগুলোর জন্য অ্যালার্ম চান শুধু সেগুলোতে টিক দিন। টিক না দেওয়া দিনগুলোতে অ্যালার্ম বাজবে না।"
    override val activeCountFormat = "{n}টি সক্রিয় অ্যালার্ম"
    override val builtInAdjustDateHint = "তারিখ বা সময় পরিবর্তন করতে যেকোনো আইটেমে ট্যাপ করুন।"
    override val settingsTitle = "সেটিংস"
    override val languageSectionTitle = "অ্যাপের ভাষা"
    override val languageSectionDesc = "সব স্ক্রিন ও অ্যালার্মে তাৎক্ষণিকভাবে বাংলা এবং ইংরেজির মধ্যে পরিবর্তন করুন।"
    override val englishLabel = "English"
    override val banglaLabel = "বাংলা"
    override val alarmExperienceTitle = "অ্যালার্ম অভিজ্ঞতা"
    override val alarmCallModeTitle = "অ্যালার্ম কল মোড"
    override val alarmCallModeDesc = "রিমাইন্ডারকে অ্যাপের ভেতরে ইনকামিং কলের মতো স্ক্রিনে দেখান (রিসিভ / বাতিল)।"
    override val testAlarmButton = "সাধারণ অ্যালার্ম দেখুন"
    override val testCallAlarmButton = "কল মোড ইউআই দেখুন"
    override val snoozeDurationTitle = "ডিফল্ট স্নুজ সময়কাল"
    override val minutesShort = "মিনিট"
    override val vibrateTitle = "অ্যালার্মে ভাইব্রেশন"
    override val vibrateDesc = "রিমাইন্ডার অ্যালার্ম বাজার সময় ফোন ভাইব্রেট করবে"
    override val permissionsTitle = "অ্যালার্ম নির্ভরযোগ্যতা ও অনুমতি"
    override val notifPermTitle = "নোটিফিকেশন অনুমতি"
    override val exactAlarmPermTitle = "নির্ভুল অ্যালার্ম শিডিউলিং"
    override val grantedLabel = "সক্রিয়"
    override val neededLabel = "অনুমতি প্রয়োজন"
    override val grantButton = "অনুমতি দিন"
    override val rebootSafeTitle = "রিবুট সুরক্ষা সক্রিয়"
    override val rebootSafeDesc = "সব কাস্টম অ্যালার্ম ও বিশেষ দিনের রিমাইন্ডার ফোনে সংরক্ষিত থাকে এবং ফোন রিস্টার্ট হলেও স্বয়ংক্রিয়ভাবে পুনরায় চালু হয়।"
    override val alarmVolumeTitle = "অ্যালার্মের শব্দ ও ভলিউম"
    override val alarmVolumeDesc = "DayBell অ্যান্ড্রয়েডের অ্যালার্ম অডিও স্ট্রিম ব্যবহার করে, তাই সাধারণ নোটিফিকেশন সাইলেন্ট থাকলেও অ্যালার্ম নির্ভরযোগ্যভাবে বাজে।"
    override val openSoundSettings = "সিস্টেম সাউন্ড সেটিংস"
    override val alarmTodayBadge = "আজ"
    override val alarmUpcomingBadge = "আসন্ন রিমাইন্ডার"
    override val alarmDismiss = "বন্ধ করুন"
    override val alarmSnooze = "পরে মনে করিয়ে দিন"
    override val alarmViewDetails = "বিস্তারিত দেখুন"
    override val callModeTitle = "বিশেষ দিনের রিমাইন্ডার"
    override val callModeSubtitle = "DayBell স্মার্ট অ্যালার্ম"
    override val callModeAnswer = "রিসিভ / দেখুন"
    override val callModeDismiss = "বাতিল"
    override val snoozedToast = "{n} মিনিট পর আবার মনে করিয়ে দেওয়া হবে"
    override val customSnoozeTitle = "কাস্টম স্নুজ"
    override val alarmsTitle = "অ্যালার্ম"
    override val alarmsSubtitle = "কাস্টম অ্যালার্ম, সাউন্ড ও ভিডিও অ্যালার্ম"
    override val customAlarmsSection = "কাস্টম অ্যালার্ম"
    override val specialDayAlarmsSection = "বিশেষ দিনের অ্যালার্ম"
    override val createAlarm = "নতুন অ্যালার্ম"
    override val editAlarm = "অ্যালার্ম সম্পাদনা"
    override val noAlarmsYet = "এখনো কোনো অ্যালার্ম নেই।"
    override val noAlarmsSubtitle = "আপনার প্রথম অ্যালার্ম তৈরি করুন।"
    override val noPeopleYet = "এখনো কোনো মানুষ যোগ করা হয়নি।"
    override val noPeopleSubtitle = "প্রিয় মানুষদের বিশেষ দিন মনে রাখতে প্রোফাইল যোগ করুন।"
    override val noSpecialDaysYet = "এখনো কোনো বিশেষ দিন নেই।"
    override val noSpecialDaysSubtitle = "মনে রাখার জন্য একটি গুরুত্বপূর্ণ তারিখ যোগ করুন।"
    override val mediaUnavailableWarning = "নির্বাচিত মিডিয়া ফাইলটি পাওয়া যায়নি বা সরানো হয়েছে। এর বদলে বিল্ট-ইন সাউন্ড বাজবে।"
    override val videoFallbackNotice = "এই ভিডিওটি আর পাওয়া যাচ্ছে না। অনুগ্রহ করে অন্য একটি ভিডিও বেছে নিন।"
    override val audioFallbackNotice = "এই অডিও ফাইলটি আর পাওয়া যাচ্ছে না। এর বদলে বিল্ট-ইন সাউন্ড বাজছে।"
    override val photoSaveErrorNotice = "নির্বাচিত ছবিটি লোড করা যায়নি। অন্য একটি ছবি চেষ্টা করুন।"
    override val alarmScheduleFallbackNotice = "নির্ভুল অ্যালার্ম অনুমতি বন্ধ আছে — ব্যাকআপ সময়সূচি ব্যবহৃত হয়েছে।"
    override val genericErrorNotice = "কিছু একটা সমস্যা হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
    override val onboardingStepFormat = "ধাপ {n} / ৪"
    override val onboardingNext = "পরবর্তী"
    override val onboardingSkip = "এড়িয়ে যান"
    override val onboardingStart = "DayBell ব্যবহার শুরু করুন"
    override val onboardingLangTitle = "আপনার ভাষা বেছে নিন"
    override val onboardingLangDesc = "DayBell সম্পূর্ণ ইংরেজি এবং বাংলায় কাজ করে। আপনি যেকোনো সময় পরিবর্তন করতে পারবেন।"
    override val onboardingNotifTitle = "নোটিফিকেশন অনুমতি দিন"
    override val onboardingNotifDesc = "জন্মদিন, বার্ষিকী ও কাস্টম অ্যালার্মের সময় মনে করিয়ে দিতে নোটিফিকেশন অনুমতি প্রয়োজন।"
    override val onboardingNotifGrant = "নোটিফিকেশন চালু করুন"
    override val onboardingGrantedBadge = "অনুমতি দেওয়া হয়েছে ✓"
    override val onboardingAlarmTitle = "নির্ভুল অ্যালার্মের অনুমতি"
    override val onboardingAlarmDesc = "ফোন লক বা ঘুমন্ত অবস্থায় থাকলেও যেন অ্যালার্ম ঠিক সময়ে বাজে, সেজন্য নির্ভুল অ্যালার্ম ও লক-স্ক্রিন অনুমতি দিন।"
    override val onboardingOpenSettings = "সেটিংস খুলুন"
    override val onboardingReadyTitle = "সবকিছু প্রস্তুত!"
    override val onboardingReadyDesc = "DayBell আপনার বিশেষ দিনগুলো মনে রাখতে প্রস্তুত।"
    override val alarmSectionTitle = "অ্যালার্ম"
    override val videoAlarmSectionTitle = "ভিডিও অ্যালার্ম"
    override val permissionsSubSectionTitle = "অনুমতি ও নির্ভরযোগ্যতা"
    override val backupSectionTitle = "ব্যাকআপ ও পুনরুদ্ধার"
    override val backupSectionDesc = "আপনার মানুষ, বিশেষ দিন, রিমাইন্ডার, অ্যালার্ম, নোট ও সেটিংস একটি JSON ফাইলে সংরক্ষণ করুন বা পুনরুদ্ধার করুন।"
    override val backupIncludedNote = "যা সংরক্ষিত হয়: মানুষ, বিশেষ দিন, রিমাইন্ডার, কাস্টম অ্যালার্ম, নোট ও সেটিংস।\nযা থাকে না: ফোনের ছবি, অডিও ও ভিডিও ফাইল JSON ফাইলের ভেতরে সংরক্ষিত হয় না।"
    override val exportBackupButton = "ব্যাকআপ এক্সপোর্ট"
    override val importBackupButton = "ব্যাকআপ ইমপোর্ট"
    override val resetAppDataButton = "সব অ্যাপ ডেটা রিসেট করুন"
    override val exportSuccessNotice = "ব্যাকআপ সফলভাবে সংরক্ষণ করা হয়েছে।"
    override val exportErrorNotice = "ব্যাকআপ ফাইল সংরক্ষণ করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
    override val importConfirmTitle = "ব্যাকআপ ইমপোর্ট করবেন?"
    override val importConfirmMessage = "ব্যাকআপ ইমপোর্ট করলে আপনার বর্তমান বিশেষ দিন, মানুষ, নোট, অ্যালার্ম ও সেটিংস পরিবর্তিত হবে। JSON ব্যাকআপে ফোনের ছবি, অডিও ও ভিডিও অন্তর্ভুক্ত থাকে না।"
    override val importConfirmAction = "পুনরুদ্ধার করুন"
    override val importSuccessTitle = "ব্যাকআপ পুনরুদ্ধার সফল"
    override val importSuccessSummaryFormat = "{p} জন মানুষ, {e}টি বিশেষ দিন, {a}টি অ্যালার্ম ও {n}টি নোট পুনরুদ্ধার হয়েছে।"
    override val importMissingMediaNoteFormat = "এই ফোনে {m}টি সংযুক্ত ছবি, অডিও বা ভিডিও পাওয়া যায়নি। প্রয়োজনে সেগুলো আবার বেছে নিন।"
    override val importInvalidError = "এই ফাইলটি সঠিক DayBell ব্যাকআপ নয়।"
    override val importReadError = "নির্বাচিত ব্যাকআপ ফাইলটি পড়া যায়নি।"
    override val resetConfirmTitle = "সব অ্যাপ ডেটা রিসেট করবেন?"
    override val resetConfirmMessage = "এটি আপনার সব DayBell বিশেষ দিন, মানুষ, ছবি, নোট, অ্যালার্ম এবং সেটিংস স্থায়ীভাবে মুছে ফেলবে।"
    override val resetAcknowledgeLabel = "আমি বুঝতে পেরেছি এটি পূর্বাবস্থায় ফেরানো যাবে না"
    override val resetConfirmAction = "সব মুছে ফেলুন"
    override val resetSuccessNotice = "সব DayBell ডেটা রিসেট করা হয়েছে।"
    override val privacyButtonTitle = "গোপনীয়তা ও ডেটা সুরক্ষা"
    override val privacyDialogTitle = "DayBell-এ আপনার গোপনীয়তা"
    override val privacyPointLocalTitle = "সম্পূর্ণ অফলাইন ও ফোনেই সংরক্ষিত"
    override val privacyPointLocalDesc = "আপনার সব বিশেষ দিন, ব্যক্তিগত নোট, অ্যালার্ম ও সেটিংস কেবল আপনার ফোনেই সংরক্ষিত থাকে। কোথাও কোনো তথ্য আপলোড হয় না এবং কোনো ট্র্যাকিং নেই।"
    override val privacyPointMediaTitle = "ছবি, অডিও ও ভিডিও"
    override val privacyPointMediaDesc = "মানুষের ছবি শুধু DayBell-এর নিজস্ব লোকাল ফোল্ডারে থাকে। নির্বাচিত অডিও ও ভিডিও কেবল আপনার অ্যালার্ম বাজানোর জন্য ব্যবহৃত হয়।"
    override val privacyPointPermsTitle = "অনুমতি কেন প্রয়োজন"
    override val privacyPointPermsDesc = "• নোটিফিকেশন: জন্মদিন, বিশেষ দিন ও অ্যালার্মের সতর্কবার্তা দেখাতে।\n• নির্ভুল অ্যালার্ম: ঠিক নির্ধারিত মিনিটে বাজতে।\n• ফুল-স্ক্রিন অ্যালার্ম: লক স্ক্রিনের ওপরে অ্যালার্ম দেখাতে।\n• রিবুট ও ভাইব্রেশন: ফোন রিস্টার্টের পর অ্যালার্ম চালু রাখতে ও ভাইব্রেট করতে।"
    override val closeButton = "বন্ধ করুন"
    override val alarmNameLabel = "অ্যালার্মের নাম"
    override val alarmNamePlaceholder = "যেমন: সকালের অ্যালার্ম"
    override val alarmNameRequiredError = "অনুগ্রহ করে অ্যালার্মের নাম লিখুন"
    override val saveAlarm = "অ্যালার্ম সংরক্ষণ করুন"
    override val updateAlarm = "অ্যালার্ম আপডেট করুন"
    override val deleteAlarm = "অ্যালার্ম মুছুন"
    override val deleteAlarmConfirmTitle = "অ্যালার্ম মুছে ফেলবেন?"
    override val deleteAlarmConfirmMessage = "এটি অ্যালার্মটি মুছে ফেলবে এবং সময়সূচি বাতিল করবে।"
    override val repeatOnce = "একবার"
    override val repeatEveryDay = "প্রতিদিন"
    override val repeatSelectedDays = "নির্বাচিত দিন"
    override val repeatEveryWeek = "প্রতি সপ্তাহে"
    override val repeatEveryMonth = "প্রতি মাসে"
    override val repeatEveryYear = "প্রতি বছর"
    override val selectDaysLabel = "দিন নির্বাচন করুন"
    override val soundSectionTitle = "অ্যালার্মের শব্দ"
    override val builtInSoundsLabel = "বিল্ট-ইন সাউন্ড"
    override val customAudioLabel = "কাস্টম অডিও"
    override val selectAudioFile = "অডিও ফাইল নির্বাচন করুন"
    override val noAudioSelected = "এখনো কোনো অডিও নির্বাচিত হয়নি"
    override val soundLabelPrefix = "শব্দ:"
    override val soundClassicAlarm = "ক্লাসিক অ্যালার্ম"
    override val soundGentleWake = "মৃদু জাগরণ"
    override val soundDigitalAlarm = "ডিজিটাল অ্যালার্ম"
    override val soundMorningBell = "ভোরের ঘণ্টা"
    override val soundSoftBell = "কোমল ঘণ্টা"
    override val soundStrongAlarm = "জোরালো অ্যালার্ম"
    override val videoAlarmTitle = "ভিডিও অ্যালার্ম"
    override val videoAlarmDesc = "অ্যালার্মের সময় আপনার ফোন থেকে নির্বাচিত ভিডিও ফুল-স্ক্রিনে চলবে"
    override val selectVideo = "ভিডিও নির্বাচন করুন"
    override val changeVideo = "ভিডিও পরিবর্তন করুন"
    override val removeVideo = "ভিডিও সরান"
    override val noVideoSelected = "এখনো কোনো ভিডিও নির্বাচিত হয়নি"
    override val videoRequiredWarning = "ভিডিও অ্যালার্ম চালু করতে একটি ভিডিও নির্বাচন করুন"
    override val videoAlarmBadge = "ভিডিও অ্যালার্ম"
    override val customAudioBadge = "কাস্টম অডিও"
    override val videoAudioTitle = "ভিডিওর অডিও"
    override val videoAudioOnDesc = "ভিডিওর নিজস্ব মিউজিক/অডিও বাজবে"
    override val videoAudioOffDesc = "ভিডিওর শব্দ বন্ধ রেখে আলাদা ব্যাকগ্রাউন্ড মিউজিক বা অ্যালার্ম বাজান"
    override val bgMusicTitle = "ব্যাকগ্রাউন্ড মিউজিক"
    override val bgMusicNone = "নেই"
    override val bgMusicBuiltIn = "বিল্ট-ইন মিউজিক"
    override val bgMusicCustom = "ব্যবহারকারীর অডিও"
    override val musicWarmCelebration = "আনন্দের সুর"
    override val musicPeacefulSunrise = "শান্ত সূর্যোদয়"
    override val snoozeCustomLabel = "কাস্টম"
    override val customSnoozeMinutesField = "মিনিট (১–৬০)"
    override val specialDayAlarmModeTitle = "অ্যালার্মের ধরন"
    override val modeNoAlarm = "অ্যালার্ম নেই"
    override val modeBuiltInAlarm = "বিল্ট-ইন অ্যালার্ম"
    override val modeCustomAudioAlarm = "কাস্টম অ্যালার্ম সাউন্ড"
    override val modeVideoAlarm = "কাস্টম ভিডিও অ্যালার্ম"
    override val extraRemindersTitle = "একাধিক রিমাইন্ডার"
    override val extraRemindersDesc = "এই বিশেষ দিনের জন্য অতিরিক্ত রিমাইন্ডার যোগ করুন (যেমন: ৭ দিন আগে, সন্ধ্যায় — প্রতিটিতে আলাদা সাউন্ড বা ভিডিও সহ)।"
    override val addReminder = "রিমাইন্ডার যোগ করুন"
    override val editReminder = "রিমাইন্ডার সম্পাদনা"
    override val reminderLabelOptional = "রিমাইন্ডার নোট (ঐচ্ছিক)"
    override val reminderLabelPlaceholder = "যেমন: সন্ধ্যার উদযাপন রিমাইন্ডার"
    override val onSpecialDayLabel = "বিশেষ দিনেই"
    override val daysBeforeInputLabel = "কত দিন আগে (০ = ওই দিনই)"
    override val noExtraRemindersHint = "এখনো কোনো অতিরিক্ত রিমাইন্ডার যোগ করা হয়নি।"
    // Phase 4
    override val peopleTitle = "মানুষ"
    override val peopleSubtitle = "প্রিয় মানুষদের ছবি, সম্পর্ক, নোট ও বিশেষ দিন সংরক্ষণ করুন"
    override val addPerson = "মানুষ যোগ করুন"
    override val editPerson = "তথ্য সম্পাদনা"
    override val personNameLabel = "নাম"
    override val personNamePlaceholder = "যেমন: আফরা"
    override val personNameRequiredError = "অনুগ্রহ করে নাম লিখুন"
    override val relationshipLabel = "সম্পর্ক"
    override val customRelationshipLabel = "নিজের মতো সম্পর্ক লিখুন"
    override val customRelationshipPlaceholder = "যেমন: আমার প্রিয় মানুষ ❤️"
    override val relMother = "মা"
    override val relFather = "বাবা"
    override val relBrother = "ভাই"
    override val relSister = "বোন"
    override val relFriend = "বন্ধু"
    override val relPartner = "সঙ্গী"
    override val relWife = "স্ত্রী"
    override val relHusband = "স্বামী"
    override val relRelative = "আত্মীয়"
    override val relOther = "অন্যান্য"
    override val relCustom = "কাস্টম"
    override val personPhotoLabel = "ছবি (ঐচ্ছিক)"
    override val selectPhoto = "ছবি নির্বাচন করুন"
    override val changePhoto = "ছবি পরিবর্তন করুন"
    override val removePhoto = "ছবি সরান"
    override val localPhotoPrivacyHint = "ছবি শুধু আপনার ফোনেই নিরাপদে সংরক্ষিত থাকে — কোথাও আপলোড হয় না।"
    override val linkPersonLabel = "সংযুক্ত মানুষ (ঐচ্ছিক)"
    override val noPersonLinked = "কোনো মানুষ যুক্ত নেই"
    override val deletePerson = "প্রোফাইল মুছুন"
    override val deletePersonConfirmTitle = "প্রোফাইল মুছে ফেলবেন?"
    override val deletePersonConfirmMessage = "এটি প্রোফাইল ও তার ব্যক্তিগত নোট মুছে ফেলবে। সংযুক্ত বিশেষ দিনগুলো ক্যালেন্ডারে থেকে যাবে।"
    override val specialDaysCountFormat = "{n}টি বিশেষ দিন"
    override val notesCountFormat = "{n}টি নোট"
    override val personSpecialDaysTitle = "বিশেষ দিনসমূহ"
    override val noPersonSpecialDays = "এই মানুষের জন্য এখনো কোনো বিশেষ দিন যোগ করা হয়নি।"
    override val notesTitle = "ব্যক্তিগত নোট"
    override val addNote = "নোট যোগ করুন"
    override val editNote = "নোট সম্পাদনা"
    override val notePlaceholder = "এই মানুষ বা দিনটি কেন বিশেষ তা লিখুন..."
    override val noNotesYet = "এখনো কোনো ব্যক্তিগত নোট নেই।"
    override val saveNote = "নোট সংরক্ষণ করুন"
    override val noteRequiredError = "অনুগ্রহ করে নোট লিখুন"
    override val deleteNoteConfirmTitle = "নোট মুছে ফেলবেন?"
    override val deleteNoteConfirmMessage = "এই ব্যক্তিগত নোটটি স্থায়ীভাবে মুছে ফেলতে চান?"
    override val favoritesSectionTitle = "পছন্দের তালিকা"
    override val favoritesFilterLabel = "পছন্দের"
    override val favoriteToggleLabel = "পছন্দের তালিকায় রাখুন"
    override val favoriteToggleDesc = "সহজে খুঁজে পেতে হোম ও মানুষ তালিকার শুরুতে রাখুন"
    override val eventDetailsTitle = "ইভেন্টের বিস্তারিত"
    override val nextReminderLabel = "পরবর্তী রিমাইন্ডার"
    override val noReminderScheduled = "অ্যালার্ম বন্ধ"
    override val reminderPreviewTitle = "রিমাইন্ডার প্রিভিউ"
    override val testAlarmAction = "টেস্ট অ্যালার্ম"
    override val alarmSoundLabel = "শব্দ / মিডিয়া"
    override val linkedPersonTitle = "যার জন্য"
    override val upcomingTomorrowHeader = "আগামীকাল"
    override val upcomingInNDaysHeader = "{n} দিন পর"
    override val matchingPeopleSection = "মানুষ"
    override val matchingEventsSection = "বিশেষ দিনসমূহ"
    override val globalSearchHint = "মানুষ, বিশেষ দিন, নোট বা সম্পর্ক খুঁজুন..."
    override val privacyLocalTitle = "১০০% লোকাল ও ব্যক্তিগত সংরক্ষণ"
    override val privacyLocalDesc = "আপনার ছবি, নোট, অ্যালার্ম ও বিশেষ দিনগুলো কেবল আপনার ফোনেই সংরক্ষিত থাকে এবং ভবিষ্যৎ ব্যাকআপের জন্য সুশৃঙ্খলভাবে রাখা হয়েছে।"
    override val builtInHolidaysAction = "বিল্ট-ইন দিন"
    override val calendarSubtitle = "মাস অনুযায়ী বিশেষ দিন দেখুন ও যেকোনো তারিখে ট্যাপ করুন"
    override val todayBannerPrefix = "আজ"
    override val nextSpecialDayTitle = "পরবর্তী বিশেষ দিন"
    override val activeAlarmsLabel = "সক্রিয় অ্যালার্ম"
    override val activeAlarmsCountFormat = "{n}টি সক্রিয়"
    override val quickAddLabel = "দ্রুত যোগ"
    override val openFullCalendar = "পূর্ণ ক্যালেন্ডার"
    override val daysRemainingSuffix = "দিন বাকি"
    override val appearanceSectionTitle = "থিম ও চেহারা"
    override val appearanceSectionDesc = "লাইট মোড, ডার্ক মোড অথবা ফোনের সিস্টেম থিম বেছে নিন।"
    override val themeLightLabel = "লাইট মোড"
    override val themeDarkLabel = "ডার্ক মোড"
    override val themeSystemLabel = "সিস্টেম ডিফল্ট"
    override val defaultSoundTitle = "ডিফল্ট অ্যালার্ম সাউন্ড"
    override val videoDefaultsTitle = "ভিডিও অ্যালার্ম ডিফল্ট"
    override val fullScreenAlarmTitle = "ফুল-স্ক্রিন অ্যালার্ম"
    override val fullScreenAlarmDesc = "অ্যালার্ম বাজলে লক স্ক্রিনের ওপরে সরাসরি ফুল-স্ক্রিন অ্যালার্ম দেখান।"
    override val fullScreenPermTitle = "ফুল-স্ক্রিন অ্যালার্ম অনুমতি"
    override val batteryOptTitle = "ব্যাটারি অপ্টিমাইজেশন"
    override val batteryOptDesc = "ফোন আইডল থাকলেও অ্যালার্ম ও ভিডিও রিমাইন্ডার নির্ভুলভাবে বাজতে ব্যাটারি সীমাবদ্ধতা মুক্ত রাখুন।"
    override val batteryOptRecommended = "সেটিংস দেখুন"
    override val batteryOptOpenButton = "ব্যাটারি সেটিংস"
    override val mediaPickerNote = "ছবি, অডিও ও ভিডিও নির্বাচনের জন্য অ্যান্ড্রয়েডের নিরাপদ পিকার ব্যবহৃত হয় — বাড়তি স্টোরেজ অনুমতির প্রয়োজন নেই।"
    override val aboutSectionTitle = "DayBell সম্পর্কে"
    override val appVersionLabel = "ভার্সন"
    override val aboutDayBellDesc = "অফলাইন ও ব্যক্তিগতভাবে কাজ করার জন্য তৈরি একটি নির্ভরযোগ্য বিশেষ দিনের ক্যালেন্ডার, স্মৃতি সংরক্ষক এবং স্মার্ট অ্যালার্ম।"
    override val testAllAlarmsTitle = "সব অ্যালার্ম পরীক্ষা (ডিবাগ)"
    override val testAllAlarmsDesc = "সব ধরনের অ্যালার্ম, নোটিফিকেশন ও সময়সূচি পুনরুদ্ধার যাচাই করুন।"
    override val testNormalAlarmBtn = "সাধারণ"
    override val testRepeatingAlarmBtn = "পুনরাবৃত্তি"
    override val testVideoAlarmBtn = "ভিডিও"
    override val testCustomSoundAlarmBtn = "কাস্টম সাউন্ড"
    override val testNotificationAlarmBtn = "নোটিফিকেশন"
    override val testDiagnosticsBtn = "অ্যালার্ম স্ব-পরীক্ষা চালান"
    override val diagnosticsPassedFormat = "স্ব-পরীক্ষা সফল: {n}টি অ্যালার্ম ও রিবুট পুনরুদ্ধার যাচাই হয়েছে।"
    override val diagnosticsIssueNotice = "কিছু অ্যালার্ম ব্যাকআপ সময়সূচিতে আছে। নির্ভুল সময়ের জন্য অ্যালার্ম অনুমতি দিন।"
    override val muteLabel = "মিউট"
    override val unmuteLabel = "আনমিউট"
    override val monthNames = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    override val monthShortNames = listOf(
        "জানু", "ফেব্রু", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টে", "অক্টো", "নভে", "ডিসে"
    )
    override val weekdayShortNames = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")
    override val weekdaySingleLetters = listOf("র", "সো", "ম", "বু", "বৃ", "শু", "শ")
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnStrings }
