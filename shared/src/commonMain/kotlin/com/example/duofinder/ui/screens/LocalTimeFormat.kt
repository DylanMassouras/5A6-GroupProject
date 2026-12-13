package com.example.duofinder.ui.screens

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/**
 * Formats an absolute start time (epoch millis, stored as UTC) in [zone], e.g. "9:30 PM" for
 * today or "Dec 14, 9:30 PM" for another day.
 */
fun formatLocalStart(
    epochMillis: Long,
    nowMillis: Long,
    zone: TimeZone = TimeZone.currentSystemDefault()
): String {
    val start = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)
    val today = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(zone).date
    val hour12 = if (start.hour % 12 == 0) 12 else start.hour % 12
    val minute = start.minute.toString().padStart(2, '0')
    val time = "$hour12:$minute ${if (start.hour < 12) "AM" else "PM"}"
    return if (start.date == today) time else "${monthNames[start.month.number - 1]} ${start.day}, $time"
}
