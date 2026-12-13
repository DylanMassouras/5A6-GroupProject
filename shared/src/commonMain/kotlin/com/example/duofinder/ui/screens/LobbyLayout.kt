package com.example.duofinder.ui.screens

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class LobbySlot(val x: Float, val y: Float)

data class LobbyRing(val slots: List<LobbySlot>, val circleSize: Float)

/**
 * Places [capacity] circles evenly on a ring inside an area of [width] x [height], starting at
 * the top. Circles are sized so neighbours never touch, then clamped to [minSize]..[maxSize].
 * Offsets are measured from the centre of the area.
 */
fun lobbyRing(
    capacity: Int,
    width: Float,
    height: Float,
    minSize: Float = 40f,
    maxSize: Float = 96f
): LobbyRing {
    val count = capacity.coerceAtLeast(1)
    val radius = min(width, height) * 0.36f

    val slots = List(count) { index ->
        val angle = 2.0 * PI * index / count - PI / 2
        LobbySlot((radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat())
    }

    // Distance between neighbouring centres; a single circle can use the whole ring.
    val gap = if (count == 1) radius * 2 else 2 * radius * sin(PI / count).toFloat()
    val size = (gap * 0.85f).coerceIn(minSize, maxSize)

    return LobbyRing(slots, size)
}

/** Formats a countdown as m:ss, or h:mm:ss from an hour up. */
fun formatCountdown(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0) + 999) / 1000
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    val mm = minutes.toString().padStart(2, '0')
    val ss = seconds.toString().padStart(2, '0')
    return if (hours > 0) "$hours:$mm:$ss" else "${minutes}:$ss"
}
