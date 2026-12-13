package com.example.duofinder.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.navigation.NavigationIdentifier

private val glyphs = mapOf(
    "DuoFinder" to "M3 6h6l4 6-4 6H3l4-6z M13 6h5l4 6-4 6h-5",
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

@Composable
fun DuoIcon(name: String, description: String? = null) {
    val path = remember(name) { PathParser().parsePathString(glyphs.getValue(name)).toPath() }
    val color = if (name == "DuoFinder") MaterialTheme.colorScheme.primary else LocalContentColor.current
    Canvas(Modifier.size(if (name == "DuoFinder") 32.dp else 22.dp).semantics {
        if (description != null) contentDescription = description
    }) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            drawPath(path, color, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        DuoIcon("DuoFinder")
        Spacer(Modifier.width(5.dp))
        Text("Duo", style = MaterialTheme.typography.titleLarge)
        Text("Finder", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun DuoSidebar(items: List<NavigationIdentifier>, active: String, username: String?, select: (NavigationIdentifier) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.width(222.dp).fillMaxHeight().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Brand()
            items.forEach { item ->
                if (item.label == "Browse" || item.label == "Friends") {
                    Text(if (item.label == "Browse") "DISCOVER" else "COMMUNITY",
                        Modifier.padding(start = 12.dp, top = 24.dp, bottom = 6.dp),
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (item.label == "Profile") Spacer(Modifier.weight(1f))
                val title = when (item.label) {
                    "Browse" -> "Browse games"
                    "Find" -> "Find players"
                    "Profile" -> username?.ifBlank { "Profile" } ?: "Profile"
                    else -> item.label
                }
                NavigationDrawerItem(
                    label = { Text(title, maxLines = 1, fontWeight = FontWeight.SemiBold) },
                    icon = { DuoIcon(item.label) },
                    selected = active == item.label,
                    onClick = { select(item) },
                    shape = MaterialTheme.shapes.small
                )
            }
        }
    }
}
