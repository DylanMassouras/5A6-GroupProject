package com.example.duofinder.scheduling

import kotlinx.serialization.Serializable

/** Day 0 = Monday ... 6 = Sunday; minutes are counted from midnight. */
@Serializable
data class AvailabilityWindow(
    val userId: String,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int
)

data class SuggestedSlot(
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
    val userIds: Set<String>,
    val everyone: Boolean
) {
    val durationMinutes get() = endMinute - startMinute
}

val DayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

fun formatMinute(minute: Int): String {
    val hour = (minute / 60) % 24
    val suffix = if (hour < 12) "AM" else "PM"
    val display = if (hour % 12 == 0) 12 else hour % 12
    val rest = minute % 60
    return if (rest == 0) "$display $suffix" else "$display:${rest.toString().padStart(2, '0')} $suffix"
}

fun SuggestedSlot.label(): String =
    "${DayNames[dayOfWeek]} ${formatMinute(startMinute)} - ${formatMinute(endMinute)}"

/**
 * Finds the time ranges in which the most members are free together.
 * Ranges shorter than [minMinutes] or with fewer than two members are ignored. Slots where
 * everyone is free come first, then by member count and length.
 */
fun findOverlaps(
    windows: List<AvailabilityWindow>,
    memberIds: Collection<String>,
    minMinutes: Int = 60,
    limit: Int = 5
): List<SuggestedSlot> {
    val members = memberIds.toSet()
    if (members.size < 2) return emptyList()
    val slots = mutableListOf<SuggestedSlot>()

    for (day in DayNames.indices) {
        val today = windows.filter { window ->
            window.dayOfWeek == day &&
                window.userId in members &&
                window.endMinute > window.startMinute
        }
        val points = today.flatMap { listOf(it.startMinute, it.endMinute) }.distinct().sorted()
        var current: SuggestedSlot? = null

        for (index in 0 until points.size - 1) {
            val start = points[index]
            val end = points[index + 1]
            val free = today.filter { it.startMinute <= start && it.endMinute >= end }.map { it.userId }.toSet()
            val open = current
            if (open != null && open.userIds == free && open.endMinute == start) {
                current = open.copy(endMinute = end)
            } else {
                if (open != null && open.durationMinutes >= minMinutes) slots += open
                current = if (free.size >= 2) SuggestedSlot(day, start, end, free, free.size == members.size) else null
            }
        }
        current?.let { if (it.durationMinutes >= minMinutes) slots += it }
    }

    return slots
        .sortedWith(
            compareByDescending<SuggestedSlot> { it.everyone }
                .thenByDescending { it.userIds.size }
                .thenByDescending { it.durationMinutes }
                .thenBy { it.dayOfWeek }
                .thenBy { it.startMinute }
        )
        .take(limit)
}

const val BlockMinutes = 120

/** Merges the two-hour blocks (day to block index) selected in the editor into windows. */
fun mergeBlocks(userId: String, blocks: Set<Pair<Int, Int>>): List<AvailabilityWindow> {
    val result = mutableListOf<AvailabilityWindow>()
    blocks.groupBy { it.first }.forEach { (day, entries) ->
        var start = -1
        var end = -1
        entries.map { it.second }.sorted().forEach { block ->
            val blockStart = block * BlockMinutes
            if (start >= 0 && blockStart == end) {
                end += BlockMinutes
            } else {
                if (start >= 0) result += AvailabilityWindow(userId, day, start, end)
                start = blockStart
                end = blockStart + BlockMinutes
            }
        }
        if (start >= 0) result += AvailabilityWindow(userId, day, start, end)
    }
    return result
}

fun windowsToBlocks(windows: List<AvailabilityWindow>): Set<Pair<Int, Int>> =
    windows.flatMap { window ->
        (window.startMinute / BlockMinutes until (window.endMinute + BlockMinutes - 1) / BlockMinutes)
            .map { window.dayOfWeek to it }
    }.toSet()
