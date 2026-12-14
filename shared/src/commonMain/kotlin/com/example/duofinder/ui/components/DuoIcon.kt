package com.example.duofinder.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val glyphs = mapOf(
    "Browse" to "M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z",
    "Find" to "M21 12a9 9 0 1 1-18 0a9 9 0 1 1 18 0 M16 8l-2.5 5.5L8 16l2.5-5.5z",
    "Friends" to "M12 8a4 4 0 1 1-8 0a4 4 0 1 1 8 0 M1 21v-2q0-4 7-4t7 4v2 M16 4q6 4 0 8 M18 15q5 1 4 6",
    "Groups" to "M3 5h7l2 3h9v12H3z",
    "Chats" to "M3 4h18v13H9l-6 4z M8 9h8 M8 13h5",
    "Profile" to "M16 7a4 4 0 1 1-8 0a4 4 0 1 1 8 0 M4 21q0-7 8-7t8 7z",
    "Notifications" to "M4 17h16l-2-4V9a6 6 0 0 0-12 0v4z M10 21h4",
    "Create session" to "M12 4v16 M4 12h16",
    "Back" to "M15 5l-7 7 7 7",
    "Next" to "M9 5l7 7-7 7",
    "Search" to "M17 10a7 7 0 1 1-14 0a7 7 0 1 1 14 0 M15 15l6 6"
)

/**
 * Draws a named path on a 24-unit grid. Supply a description for standalone controls and omit it
 * beside a visible label.
 */
@Composable
fun DuoIcon(name: String, description: String? = null) {
    if (name == "DuoFinder") {
        DuoMark(Modifier.size(32.dp).semantics {
            if (description != null) contentDescription = description
        })
        return
    }
    val path = remember(name) { PathParser().parsePathString(glyphs.getValue(name)).toPath() }
    val color = LocalContentColor.current
    Canvas(Modifier.size(22.dp).semantics {
        if (description != null) contentDescription = description
    }) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            drawPath(path, color, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
internal fun DuoMark(modifier: Modifier, progress: Float = 1f) {
    Canvas(modifier) {
        val unit = size.minDimension / 100f
        fun person(x: Float, radius: Float, start: Float, color: androidx.compose.ui.graphics.Color) {
            val t = ((progress - start) / 0.54f).coerceIn(0f, 1f)
            val lift = 12f * 4f * t * (1f - t)
            drawCircle(color, radius * 0.6f * unit, Offset(x * unit, (62f - radius * 1.76f - lift) * unit))
            drawCircle(color, radius * unit, Offset(x * unit, (62f - lift) * unit))
        }
        person(27f, 23f, 0f, androidx.compose.ui.graphics.Color(0xFF69CBFF))
        person(75f, 20f, 0.18f, androidx.compose.ui.graphics.Color(0xFFC49BFA))
    }
}
