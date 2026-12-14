package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.navigation.NavigationIdentifier

/** Renders the wide layout using the same destination list and selection callback as mobile. */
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
