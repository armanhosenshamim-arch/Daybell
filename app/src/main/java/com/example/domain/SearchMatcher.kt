package com.example.domain

import com.example.data.model.MemoryNote
import com.example.data.model.PersonProfile
import com.example.data.model.SpecialDayEvent
import com.example.localization.AppStrings
import com.example.localization.BnStrings
import com.example.localization.EnStrings

object SearchMatcher {

    fun matchesPerson(
        person: PersonProfile,
        query: String,
        events: List<SpecialDayEvent>,
        notes: List<MemoryNote>
    ): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true

        if (person.name.lowercase().contains(q)) return true
        if (person.customRelationship.lowercase().contains(q)) return true
        if (EnStrings.relationshipDisplay(person).lowercase().contains(q)) return true
        if (BnStrings.relationshipDisplay(person).lowercase().contains(q)) return true

        val personNotes = notes.filter { it.personId == person.id }
        if (personNotes.any { it.content.lowercase().contains(q) }) return true

        val personEvents = events.filter { it.personId == person.id }
        if (personEvents.any { eventMatchesQuery(it, q, person = null, notes = notes) }) return true

        return false
    }

    fun matchesEvent(
        event: SpecialDayEvent,
        query: String,
        person: PersonProfile?,
        notes: List<MemoryNote>
    ): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return eventMatchesQuery(event, q, person, notes)
    }

    private fun eventMatchesQuery(
        event: SpecialDayEvent,
        q: String,
        person: PersonProfile?,
        notes: List<MemoryNote>
    ): Boolean {
        if (event.title.lowercase().contains(q)) return true
        if (event.titleBn.lowercase().contains(q)) return true
        if (event.description.lowercase().contains(q)) return true
        if (event.descriptionBn.lowercase().contains(q)) return true
        if (event.customCategoryName.lowercase().contains(q)) return true

        // Match English & Bangla category labels
        if (EnStrings.categoryLabel(event.category, event.customCategoryName).lowercase().contains(q)) return true
        if (BnStrings.categoryLabel(event.category, event.customCategoryName).lowercase().contains(q)) return true

        // Match formatted dates in both English & Bangla (e.g., "15 Dec", "ডিসে", "2026")
        if (dateMatches(event, EnStrings, q) || dateMatches(event, BnStrings, q)) return true

        // Match linked person name & relationship
        if (person != null) {
            if (person.name.lowercase().contains(q)) return true
            if (person.customRelationship.lowercase().contains(q)) return true
            if (EnStrings.relationshipDisplay(person).lowercase().contains(q)) return true
            if (BnStrings.relationshipDisplay(person).lowercase().contains(q)) return true
        }

        // Match unlimited notes attached to this special day
        if (notes.any { it.specialDayId == event.id && it.content.lowercase().contains(q) }) {
            return true
        }

        return false
    }

    private fun dateMatches(event: SpecialDayEvent, strings: AppStrings, q: String): Boolean {
        val shortDate = strings.formatDate(event.month, event.dayOfMonth, null).lowercase()
        val fullDate = strings.formatDate(event.month, event.dayOfMonth, event.year).lowercase()
        val fullMonth = strings.monthNames.getOrElse(event.month - 1) { "" }.lowercase()
        return shortDate.contains(q) || fullDate.contains(q) || fullMonth.contains(q)
    }
}
