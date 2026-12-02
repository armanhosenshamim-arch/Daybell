package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Upcoming
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.alarm.AlarmNotifications
import com.example.alarm.AlarmReceiver
import com.example.alarm.AlarmScheduler
import com.example.alarm.AlarmTriggerKind
import com.example.domain.DayDate
import com.example.localization.AppStrings
import com.example.localization.LocalAppStrings
import com.example.ui.DayBellViewModel
import com.example.ui.UiNotice
import com.example.ui.screens.AddEditAlarmScreen
import com.example.ui.screens.AddEditEventScreen
import com.example.ui.screens.AddEditPersonScreen
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.BuiltInDaysScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.EventDetailsScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PeopleScreen
import com.example.ui.screens.PersonDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DayBellTheme
import com.example.ui.theme.resolveIsDarkTheme

object DayBellRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_CALENDAR = "calendar"
    const val ROUTE_PEOPLE = "people"
    const val ROUTE_ALARMS = "alarms"
    const val ROUTE_EVENTS = "events"
    const val ROUTE_BUILT_IN = "builtin"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_EVENT_DETAILS = "event_details/{eventId}"
    const val ROUTE_PERSON_DETAIL = "person_detail/{personId}"
    const val ROUTE_ADD_EDIT_PERSON = "add_edit_person?personId={personId}"
    const val ROUTE_ADD_EDIT = "add_edit?eventId={eventId}&year={year}&month={month}&day={day}&personId={personId}"
    const val ROUTE_ADD_EDIT_ALARM = "add_edit_alarm?alarmId={alarmId}"

    fun eventDetailsRoute(eventId: Long): String = "event_details/$eventId"

    fun personDetailRoute(personId: Long): String = "person_detail/$personId"

    fun addEditPersonRoute(personId: Long = -1L): String = "add_edit_person?personId=$personId"

    fun addEditRoute(
        eventId: Long = -1L,
        date: DayDate = DayDate.today(),
        personId: Long = -1L
    ): String = "add_edit?eventId=$eventId&year=${date.year}&month=${date.month}&day=${date.dayOfMonth}&personId=$personId"

    fun addEditAlarmRoute(alarmId: Long = -1L): String = "add_edit_alarm?alarmId=$alarmId"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    private var pendingEventDetailId by mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_DayBell)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingEventDetailId = intent?.getLongExtra(AlarmScheduler.EXTRA_EVENT_ID, -1L) ?: -1L

        val app = application as DayBellApplication

        setContent {
            val viewModel: DayBellViewModel = viewModel(
                factory = DayBellViewModel.Factory(app.repository, app.preferencesManager)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = AppStrings.forLanguage(uiState.preferences.language)
            val isDarkTheme = resolveIsDarkTheme(uiState.preferences.themeMode)

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            DayBellTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    DayBellRoot(
                        viewModel = viewModel,
                        alarmScheduler = app.alarmScheduler,
                        pendingEventDetailId = pendingEventDetailId,
                        onConsumedPendingEventDetail = { pendingEventDetailId = -1L }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val eventId = intent.getLongExtra(AlarmScheduler.EXTRA_EVENT_ID, -1L)
        if (eventId > 0L) {
            pendingEventDetailId = eventId
        }
    }
}

@Composable
private fun DayBellRoot(
    viewModel: DayBellViewModel,
    alarmScheduler: AlarmScheduler,
    pendingEventDetailId: Long,
    onConsumedPendingEventDetail: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    if (!uiState.preferencesLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    if (!uiState.preferences.hasCompletedOnboarding) {
        OnboardingScreen(
            currentLanguage = uiState.preferences.language,
            alarmScheduler = alarmScheduler,
            onSelectLanguage = { viewModel.setLanguage(it) },
            onComplete = { viewModel.completeOnboarding() }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pendingEventDetailId) {
        if (pendingEventDetailId > 0L) {
            navController.navigate(DayBellRoutes.eventDetailsRoute(pendingEventDetailId))
            onConsumedPendingEventDetail()
        }
    }

    LaunchedEffect(viewModel, strings.language) {
        viewModel.notices.collect { notice ->
            val message = when (notice) {
                UiNotice.ExactAlarmFallback -> strings.alarmScheduleFallbackNotice
                UiNotice.PhotoSaveError -> strings.photoSaveErrorNotice
                is UiNotice.DiagnosticsPassed -> strings.diagnosticsPassedFormat.replace(
                    "{n}",
                    strings.formatNumber(notice.scheduledCount)
                )
                UiNotice.DiagnosticsFallback -> strings.diagnosticsIssueNotice
                UiNotice.BackupExported -> strings.exportSuccessNotice
                UiNotice.BackupExportFailed -> strings.exportErrorNotice
                UiNotice.BackupInvalidFile -> strings.importInvalidError
                UiNotice.BackupReadFailed -> strings.importReadError
                UiNotice.DataResetComplete -> strings.resetSuccessNotice
                UiNotice.GenericError -> strings.genericErrorNotice
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !AlarmNotifications.hasNotificationPermission(context)
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val bottomBarItems = listOf(
        TopLevelNavItem(
            route = DayBellRoutes.ROUTE_HOME,
            label = strings.navHome,
            selectedIcon = Icons.Rounded.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_home"
        ),
        TopLevelNavItem(
            route = DayBellRoutes.ROUTE_CALENDAR,
            label = strings.navCalendar,
            selectedIcon = Icons.Rounded.CalendarMonth,
            unselectedIcon = Icons.Outlined.CalendarMonth,
            testTag = "nav_calendar"
        ),
        TopLevelNavItem(
            route = DayBellRoutes.ROUTE_ALARMS,
            label = strings.navAlarms,
            selectedIcon = Icons.Rounded.Alarm,
            unselectedIcon = Icons.Outlined.Alarm,
            testTag = "nav_alarms"
        ),
        TopLevelNavItem(
            route = DayBellRoutes.ROUTE_PEOPLE,
            label = strings.navPeople,
            selectedIcon = Icons.Rounded.Groups,
            unselectedIcon = Icons.Outlined.Groups,
            testTag = "nav_people"
        ),
        TopLevelNavItem(
            route = DayBellRoutes.ROUTE_EVENTS,
            label = strings.navUpcoming,
            selectedIcon = Icons.Rounded.Upcoming,
            unselectedIcon = Icons.Outlined.Upcoming,
            testTag = "nav_events"
        )
    )

    val railItems = bottomBarItems + TopLevelNavItem(
        route = DayBellRoutes.ROUTE_SETTINGS,
        label = strings.navSettings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )

    val showTopLevelBar = currentRoute in setOf(
        DayBellRoutes.ROUTE_HOME,
        DayBellRoutes.ROUTE_CALENDAR,
        DayBellRoutes.ROUTE_PEOPLE,
        DayBellRoutes.ROUTE_ALARMS,
        DayBellRoutes.ROUTE_EVENTS,
        DayBellRoutes.ROUTE_SETTINGS
    )
    val isAlarmsTab = currentRoute == DayBellRoutes.ROUTE_ALARMS
    val isPeopleTab = currentRoute == DayBellRoutes.ROUTE_PEOPLE
    val showFab = currentRoute in setOf(
        DayBellRoutes.ROUTE_HOME,
        DayBellRoutes.ROUTE_CALENDAR,
        DayBellRoutes.ROUTE_PEOPLE,
        DayBellRoutes.ROUTE_EVENTS,
        DayBellRoutes.ROUTE_ALARMS
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelBar && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        bottomBarItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showFab) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            when {
                                isAlarmsTab -> navController.navigate(DayBellRoutes.addEditAlarmRoute())
                                isPeopleTab -> navController.navigate(DayBellRoutes.addEditPersonRoute())
                                else -> navController.navigate(
                                    DayBellRoutes.addEditRoute(date = uiState.selectedDate)
                                )
                            }
                        },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = {
                            Text(
                                when {
                                    isAlarmsTab -> strings.createAlarm
                                    isPeopleTab -> strings.addPerson
                                    else -> strings.addSpecialDay
                                },
                                maxLines = 1
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag(
                            when {
                                isAlarmsTab -> "fab_create_alarm"
                                isPeopleTab -> "fab_add_person"
                                else -> "fab_add_special_day"
                            }
                        )
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelBar && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        railItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                val openSettingsCallback: (() -> Unit)? = if (!useRail) {
                    { navigateTopLevel(DayBellRoutes.ROUTE_SETTINGS) }
                } else null

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = DayBellRoutes.ROUTE_HOME,
                        enterTransition = { fadeIn(animationSpec = tween(180)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) }
                    ) {
                        composable(DayBellRoutes.ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onPrevMonth = { viewModel.previousMonth() },
                                onNextMonth = { viewModel.nextMonth() },
                                onJumpToday = { viewModel.jumpToToday() },
                                onSelectDate = { viewModel.selectDate(it) },
                                onAddSpecialDay = { date ->
                                    navController.navigate(
                                        DayBellRoutes.addEditRoute(date = date ?: uiState.selectedDate)
                                    )
                                },
                                onEventClick = { event ->
                                    navController.navigate(DayBellRoutes.eventDetailsRoute(event.id))
                                },
                                onToggleAlarm = { event, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleEventAlarm(event, enabled)
                                },
                                onOpenBuiltIn = { navController.navigate(DayBellRoutes.ROUTE_BUILT_IN) },
                                onOpenGlobalSearch = { navigateTopLevel(DayBellRoutes.ROUTE_EVENTS) },
                                onOpenFullCalendar = { navigateTopLevel(DayBellRoutes.ROUTE_CALENDAR) },
                                onOpenAlarms = { navigateTopLevel(DayBellRoutes.ROUTE_ALARMS) },
                                onPersonClick = { person ->
                                    navController.navigate(DayBellRoutes.personDetailRoute(person.id))
                                },
                                onOpenSettings = openSettingsCallback
                            )
                        }

                        composable(DayBellRoutes.ROUTE_CALENDAR) {
                            CalendarScreen(
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onPrevMonth = { viewModel.previousMonth() },
                                onNextMonth = { viewModel.nextMonth() },
                                onJumpToday = { viewModel.jumpToToday() },
                                onSelectDate = { viewModel.selectDate(it) },
                                onAddSpecialDay = { date ->
                                    navController.navigate(DayBellRoutes.addEditRoute(date = date))
                                },
                                onEventClick = { event ->
                                    navController.navigate(DayBellRoutes.eventDetailsRoute(event.id))
                                },
                                onToggleAlarm = { event, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleEventAlarm(event, enabled)
                                },
                                onOpenBuiltIn = { navController.navigate(DayBellRoutes.ROUTE_BUILT_IN) },
                                onOpenSettings = openSettingsCallback
                            )
                        }

                        composable(DayBellRoutes.ROUTE_PEOPLE) {
                            PeopleScreen(
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onAddPerson = {
                                    navController.navigate(DayBellRoutes.addEditPersonRoute())
                                },
                                onPersonClick = { person ->
                                    navController.navigate(DayBellRoutes.personDetailRoute(person.id))
                                },
                                onToggleFavorite = { person ->
                                    viewModel.togglePersonFavorite(person)
                                },
                                onOpenSettings = openSettingsCallback
                            )
                        }

                        composable(DayBellRoutes.ROUTE_ALARMS) {
                            AlarmsScreen(
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onCreateAlarm = {
                                    navController.navigate(DayBellRoutes.addEditAlarmRoute())
                                },
                                onEditCustomAlarm = { alarm ->
                                    navController.navigate(DayBellRoutes.addEditAlarmRoute(alarm.id))
                                },
                                onToggleCustomAlarm = { alarm, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleCustomAlarm(alarm, enabled)
                                },
                                onPreviewCustomAlarm = { alarm ->
                                    context.startActivity(
                                        AlarmScheduler.buildAlarmActivityIntent(
                                            context = context,
                                            kind = AlarmTriggerKind.CUSTOM_ALARM,
                                            targetId = alarm.id,
                                            isPreview = true
                                        )
                                    )
                                },
                                onEditSpecialDay = { event ->
                                    navController.navigate(DayBellRoutes.eventDetailsRoute(event.id))
                                },
                                onToggleSpecialDayAlarm = { event, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleEventAlarm(event, enabled)
                                },
                                onPreviewSpecialDayAlarm = { event ->
                                    context.startActivity(
                                        AlarmScheduler.buildAlarmActivityIntent(
                                            context = context,
                                            kind = AlarmTriggerKind.SPECIAL_DAY,
                                            targetId = event.id,
                                            isPreview = true
                                        )
                                    )
                                },
                                onOpenSettings = openSettingsCallback
                            )
                        }

                        composable(DayBellRoutes.ROUTE_EVENTS) {
                            EventsScreen(
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                onCategoryFilterChange = { viewModel.selectCategoryFilter(it) },
                                onToggleFavoritesOnly = { viewModel.toggleFavoritesOnlyFilter() },
                                onEventClick = { event ->
                                    navController.navigate(DayBellRoutes.eventDetailsRoute(event.id))
                                },
                                onPersonClick = { person ->
                                    navController.navigate(DayBellRoutes.personDetailRoute(person.id))
                                },
                                onToggleAlarm = { event, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleEventAlarm(event, enabled)
                                },
                                onOpenBuiltIn = { navController.navigate(DayBellRoutes.ROUTE_BUILT_IN) },
                                onOpenSettings = openSettingsCallback
                            )
                        }

                        composable(DayBellRoutes.ROUTE_BUILT_IN) {
                            BuiltInDaysScreen(
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleBuiltIn = { event, selected ->
                                    if (selected) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleBuiltInSelected(event, selected)
                                },
                                onEditEvent = { event ->
                                    navController.navigate(
                                        DayBellRoutes.addEditRoute(
                                            eventId = event.id,
                                            date = DayDate(event.year, event.month, event.dayOfMonth)
                                        )
                                    )
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(DayBellRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                alarmScheduler = alarmScheduler,
                                onSelectThemeMode = { viewModel.setThemeMode(it) },
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onSetAlarmCallMode = { viewModel.setAlarmCallMode(it) },
                                onSetFullScreenAlarm = { viewModel.setFullScreenAlarmEnabled(it) },
                                onSetSnoozeMinutes = { viewModel.setSnoozeMinutes(it) },
                                onSetVibrate = { viewModel.setVibrateOnAlarm(it) },
                                onSetDefaultBuiltInSound = { viewModel.setDefaultBuiltInSound(it) },
                                onSetDefaultVideoAudio = { viewModel.setDefaultVideoAudioEnabled(it) },
                                onSetDefaultBgMusicType = { viewModel.setDefaultBgMusicSourceType(it) },
                                onSetDefaultBuiltInMusic = { viewModel.setDefaultBuiltInMusic(it) },
                                onPreviewAlarm = { forceCallMode, previewVideo, previewCustomSound ->
                                    val previewEventId = uiState.activeEvents.firstOrNull()?.id ?: -1L
                                    context.startActivity(
                                        AlarmScheduler.buildAlarmActivityIntent(
                                            context = context,
                                            kind = AlarmTriggerKind.SPECIAL_DAY,
                                            targetId = previewEventId,
                                            forceCallMode = forceCallMode,
                                            isPreview = true,
                                            previewVideo = previewVideo,
                                            previewCustomSound = previewCustomSound
                                        )
                                    )
                                },
                                onTestNotificationAlarm = {
                                    ensureNotificationPermissionIfNeeded()
                                    val targetEvent = uiState.activeEvents.firstOrNull()
                                    if (targetEvent != null) {
                                        context.sendBroadcast(
                                            Intent(context, AlarmReceiver::class.java).apply {
                                                action = AlarmScheduler.ACTION_TRIGGER_ALARM
                                                putExtra(AlarmScheduler.EXTRA_TRIGGER_KIND, AlarmTriggerKind.SPECIAL_DAY.name)
                                                putExtra(AlarmScheduler.EXTRA_TARGET_ID, targetEvent.id)
                                                putExtra(AlarmScheduler.EXTRA_IS_PREVIEW, true)
                                            }
                                        )
                                    }
                                },
                                onRunDiagnostics = { viewModel.runAlarmDiagnostics() },
                                onOpenBuiltIn = { navController.navigate(DayBellRoutes.ROUTE_BUILT_IN) },
                                onExportBackupJson = { onReady ->
                                    viewModel.exportBackupJson(onReady = onReady)
                                },
                                onBackupExportSuccess = { viewModel.reportBackupExported() },
                                onBackupExportFailed = { viewModel.reportBackupExportFailed() },
                                onBackupReadFailed = { viewModel.reportBackupReadFailed() },
                                onImportBackupJson = { rawJson, onResult ->
                                    viewModel.importBackupJson(rawJson, onResult)
                                },
                                onResetAppData = { onComplete ->
                                    viewModel.resetAllAppData(onComplete)
                                }
                            )
                        }

                        composable(
                            route = DayBellRoutes.ROUTE_EVENT_DETAILS,
                            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val eventId = backStackEntry.arguments?.getLong("eventId") ?: -1L
                            val event = uiState.allEvents.firstOrNull { it.id == eventId }

                            EventDetailsScreen(
                                event = event,
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onNavigateBack = { navController.popBackStack() },
                                onEdit = { target ->
                                    navController.navigate(
                                        DayBellRoutes.addEditRoute(
                                            eventId = target.id,
                                            date = DayDate(target.year, target.month, target.dayOfMonth),
                                            personId = target.personId ?: -1L
                                        )
                                    )
                                },
                                onDelete = { id ->
                                    viewModel.deleteEvent(id) {
                                        navController.popBackStack()
                                    }
                                },
                                onToggleAlarm = { target, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleEventAlarm(target, enabled)
                                },
                                onToggleFavorite = { target ->
                                    viewModel.toggleEventFavorite(target)
                                },
                                onTestAlarm = { target ->
                                    context.startActivity(
                                        AlarmScheduler.buildAlarmActivityIntent(
                                            context = context,
                                            kind = AlarmTriggerKind.SPECIAL_DAY,
                                            targetId = target.id,
                                            isPreview = true
                                        )
                                    )
                                },
                                onOpenPerson = { person ->
                                    navController.navigate(DayBellRoutes.personDetailRoute(person.id))
                                },
                                onSaveNote = { note -> viewModel.saveNote(note) },
                                onDeleteNote = { noteId -> viewModel.deleteNote(noteId) }
                            )
                        }

                        composable(
                            route = DayBellRoutes.ROUTE_PERSON_DETAIL,
                            arguments = listOf(navArgument("personId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val personId = backStackEntry.arguments?.getLong("personId") ?: -1L
                            val person = uiState.personById(personId)

                            PersonDetailScreen(
                                person = person,
                                uiState = uiState,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onNavigateBack = { navController.popBackStack() },
                                onEditPerson = { p ->
                                    navController.navigate(DayBellRoutes.addEditPersonRoute(p.id))
                                },
                                onDeletePerson = { id ->
                                    viewModel.deletePerson(id) {
                                        navController.popBackStack()
                                    }
                                },
                                onToggleFavorite = { p -> viewModel.togglePersonFavorite(p) },
                                onAddSpecialDayForPerson = { pId ->
                                    navController.navigate(
                                        DayBellRoutes.addEditRoute(
                                            date = uiState.selectedDate,
                                            personId = pId
                                        )
                                    )
                                },
                                onEventClick = { event ->
                                    navController.navigate(DayBellRoutes.eventDetailsRoute(event.id))
                                },
                                onToggleEventAlarm = { event, enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleEventAlarm(event, enabled)
                                },
                                onSaveNote = { note -> viewModel.saveNote(note) },
                                onDeleteNote = { noteId -> viewModel.deleteNote(noteId) }
                            )
                        }

                        composable(
                            route = DayBellRoutes.ROUTE_ADD_EDIT_PERSON,
                            arguments = listOf(
                                navArgument("personId") { type = NavType.LongType; defaultValue = -1L }
                            )
                        ) { backStackEntry ->
                            val personId = backStackEntry.arguments?.getLong("personId") ?: -1L
                            val existingPerson = if (personId > 0L) uiState.personById(personId) else null

                            AddEditPersonScreen(
                                existingPerson = existingPerson,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onNavigateBack = { navController.popBackStack() },
                                onSave = { personToSave ->
                                    viewModel.savePerson(personToSave) {
                                        navController.popBackStack()
                                    }
                                },
                                onDelete = { id ->
                                    viewModel.deletePerson(id) {
                                        navController.popBackStack()
                                    }
                                },
                                onPhotoError = { viewModel.reportPhotoSaveError() }
                            )
                        }

                        composable(
                            route = DayBellRoutes.ROUTE_ADD_EDIT,
                            arguments = listOf(
                                navArgument("eventId") { type = NavType.LongType; defaultValue = -1L },
                                navArgument("year") { type = NavType.IntType; defaultValue = DayDate.today().year },
                                navArgument("month") { type = NavType.IntType; defaultValue = DayDate.today().month },
                                navArgument("day") { type = NavType.IntType; defaultValue = DayDate.today().dayOfMonth },
                                navArgument("personId") { type = NavType.LongType; defaultValue = -1L }
                            )
                        ) { backStackEntry ->
                            val eventId = backStackEntry.arguments?.getLong("eventId") ?: -1L
                            val argYear = backStackEntry.arguments?.getInt("year") ?: DayDate.today().year
                            val argMonth = backStackEntry.arguments?.getInt("month") ?: DayDate.today().month
                            val argDay = backStackEntry.arguments?.getInt("day") ?: DayDate.today().dayOfMonth
                            val argPersonId = backStackEntry.arguments?.getLong("personId") ?: -1L

                            val existingEvent = if (eventId > 0L) {
                                uiState.allEvents.firstOrNull { it.id == eventId }
                            } else null
                            val existingReminders = if (eventId > 0L) {
                                uiState.remindersForEvent(eventId)
                            } else emptyList()

                            AddEditEventScreen(
                                existingEvent = existingEvent,
                                existingReminders = existingReminders,
                                initialDate = DayDate(argYear, argMonth, argDay),
                                people = uiState.people,
                                initialPersonId = argPersonId.takeIf { it > 0L },
                                defaultPreferences = uiState.preferences,
                                onAddPersonQuick = {
                                    navController.navigate(DayBellRoutes.addEditPersonRoute())
                                },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onNavigateBack = { navController.popBackStack() },
                                onSave = { eventToSave, pendingReminders, deletedReminderIds ->
                                    if (eventToSave.isAlarmEnabled || pendingReminders.any { it.isEnabled }) {
                                        ensureNotificationPermissionIfNeeded()
                                    }
                                    viewModel.saveEventWithReminders(
                                        event = eventToSave,
                                        pendingReminders = pendingReminders,
                                        deletedReminderIds = deletedReminderIds
                                    ) {
                                        navController.popBackStack()
                                    }
                                },
                                onDelete = { id ->
                                    viewModel.deleteEvent(id) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable(
                            route = DayBellRoutes.ROUTE_ADD_EDIT_ALARM,
                            arguments = listOf(
                                navArgument("alarmId") { type = NavType.LongType; defaultValue = -1L }
                            )
                        ) { backStackEntry ->
                            val alarmId = backStackEntry.arguments?.getLong("alarmId") ?: -1L
                            val existingAlarm = if (alarmId > 0L) {
                                uiState.customAlarms.firstOrNull { it.id == alarmId }
                            } else null

                            AddEditAlarmScreen(
                                existingAlarm = existingAlarm,
                                defaultPreferences = uiState.preferences,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onNavigateBack = { navController.popBackStack() },
                                onSave = { alarmToSave ->
                                    if (alarmToSave.isEnabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.saveCustomAlarm(alarmToSave) {
                                        navController.popBackStack()
                                    }
                                },
                                onDelete = { id ->
                                    viewModel.deleteCustomAlarm(id) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
