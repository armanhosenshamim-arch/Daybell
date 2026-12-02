package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.EventCategory
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayEvent
import com.example.domain.SearchMatcher
import com.example.localization.LocalAppStrings
import com.example.ui.DayBellUiState
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SpecialDayCard
import com.example.ui.components.TopSettingsIconButton
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlarmAmber

@Composable
fun EventsScreen(
    uiState: DayBellUiState,
    onToggleLanguage: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (EventCategory?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onEventClick: (SpecialDayEvent) -> Unit,
    onPersonClick: (PersonProfile) -> Unit,
    onToggleAlarm: (SpecialDayEvent, Boolean) -> Unit,
    onOpenBuiltIn: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val q = uiState.searchQuery.trim()

    val matchingPeople = remember(
        uiState.people,
        uiState.activeEvents,
        uiState.allNotes,
        q,
        uiState.favoritesOnlyFilter,
        uiState.selectedCategoryFilter
    ) {
        if (q.isEmpty() && !uiState.favoritesOnlyFilter) {
            emptyList()
        } else if (uiState.selectedCategoryFilter != null) {
            emptyList()
        } else {
            uiState.people.filter { person ->
                val favOk = !uiState.favoritesOnlyFilter || person.isFavorite
                val queryOk = SearchMatcher.matchesPerson(
                    person = person,
                    query = q,
                    events = uiState.activeEvents,
                    notes = uiState.allNotes
                )
                favOk && queryOk
            }
        }
    }

    val filteredEntries = remember(
        uiState.upcomingEntries,
        uiState.peopleById,
        uiState.allNotes,
        q,
        uiState.selectedCategoryFilter,
        uiState.favoritesOnlyFilter
    ) {
        uiState.upcomingEntries.filter { entry ->
            val event = entry.event
            val matchesCat = uiState.selectedCategoryFilter == null || event.category == uiState.selectedCategoryFilter
            val matchesFav = !uiState.favoritesOnlyFilter || event.isFavorite
            val person = uiState.personById(event.personId)
            val matchesQuery = SearchMatcher.matchesEvent(
                event = event,
                query = q,
                person = person,
                notes = uiState.allNotes
            )
            matchesCat && matchesFav && matchesQuery
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.navUpcoming,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.allEventsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenBuiltIn,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("events_open_builtin_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.EventNote,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = strings.builtInHolidaysAction,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (onOpenSettings != null) {
                        TopSettingsIconButton(onClick = onOpenSettings)
                    }
                    LanguageSwitchChip(onClick = onToggleLanguage)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = strings.cancel)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("events_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.favoritesOnlyFilter,
                    onClick = onToggleFavoritesOnly,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = AlarmAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(strings.favoritesFilterLabel) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("events_favorites_chip")
                )
                FilterChip(
                    selected = uiState.selectedCategoryFilter == null,
                    onClick = { onCategoryFilterChange(null) },
                    label = { Text(strings.catAll) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                EventCategory.entries.forEach { category ->
                    FilterChip(
                        selected = uiState.selectedCategoryFilter == category,
                        onClick = {
                            onCategoryFilterChange(
                                if (uiState.selectedCategoryFilter == category) null else category
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(strings.categoryLabel(category)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredEntries.isEmpty() && matchingPeople.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    val isCompletelyEmpty = uiState.activeEvents.isEmpty()
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isCompletelyEmpty) Icons.Rounded.EventAvailable else Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = if (isCompletelyEmpty) strings.noSpecialDaysYet else strings.noMatchingEvents,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        if (isCompletelyEmpty) {
                            Text(
                                text = strings.noSpecialDaysSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (matchingPeople.isNotEmpty()) {
                        item {
                            Text(
                                text = strings.matchingPeopleSection,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(matchingPeople, key = { "search_person_${it.id}" }) { person ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onPersonClick(person) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PersonAvatar(
                                        name = person.name,
                                        photoPath = person.photoPath,
                                        size = 44.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = person.name,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = strings.relationshipDisplay(person),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (person.isFavorite) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = AlarmAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredEntries.isNotEmpty()) {
                        if (matchingPeople.isNotEmpty()) {
                            item {
                                Text(
                                    text = strings.matchingEventsSection,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                        filteredEntries.forEachIndexed { idx, entry ->
                            val prevDays = filteredEntries.getOrNull(idx - 1)?.daysUntil
                            if (prevDays != entry.daysUntil) {
                                item(key = "upcoming_bucket_${entry.daysUntil}_${entry.event.id}") {
                                    Text(
                                        text = strings.formatUpcomingBucket(entry.daysUntil),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                                    )
                                }
                            }
                            item(key = "all_${entry.event.id}") {
                                SpecialDayCard(
                                    event = entry.event,
                                    linkedPerson = uiState.personById(entry.event.personId),
                                    highlightToday = entry.daysUntil == 0,
                                    onClick = { onEventClick(entry.event) },
                                    onToggleAlarm = { enabled -> onToggleAlarm(entry.event, enabled) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
