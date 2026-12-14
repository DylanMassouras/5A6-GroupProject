package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.ProfileImageRender

/**
 * Displays a session at the supplied time. An unknown roster count is distinct from a full
 * lobby.
 */
@Composable
internal fun SessionRow(request: GroupRequest, now: Long, viewerId: String?, onOpen: () -> Unit, onRemove: (() -> Unit)? = null) {
    val expired = request.isExpired(now)
    val spots = request.availableSpots
    val status = when {
        expired -> "Expired"
        spots == null -> "Unknown"
        spots == 0 -> "Full"
        spots == 1 -> "1 spot left"
        else -> "$spots spots left"
    }
    val tint = when {
        expired -> MaterialTheme.colorScheme.error
        spots == null -> MaterialTheme.colorScheme.onSurfaceVariant
        spots == 0 -> androidx.compose.ui.graphics.Color(0xFFFFB454)
        else -> MaterialTheme.colorScheme.tertiary
    }
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(Modifier.padding(14.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (request.imageUrl.isBlank()) {
                ProfileImageRender(userName = request.playerName, size = 48.dp, avatarUrl = request.hostAvatarUrl)
            } else {
                Surface(shape = MaterialTheme.shapes.small) {
                    coil3.compose.AsyncImage(model = request.imageUrl, contentDescription = null,
                        modifier = Modifier.size(56.dp), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(request.gameName, style = MaterialTheme.typography.titleMedium)
                Text("${request.playerName} · ${request.platform}", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                val start = request.sessionStartTime
                if (start != null) Text(if (expired) "Lobby open" else
                    "${formatLocalStart(start, now)} · in ${(start - now + 59_999L) / 60_000L} min",
                    style = MaterialTheme.typography.bodySmall)
                if (request.description.isNotBlank()) Text(request.description, maxLines = 2,
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Surface(color = tint.copy(alpha = 0.1f), contentColor = tint, shape = MaterialTheme.shapes.small) {
                    Text(status, Modifier.padding(8.dp), style = MaterialTheme.typography.labelMedium)
                }
                Text("Capacity ${request.capacity}", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onOpen) {
                    Text(when {
                        viewerId == request.hostId || viewerId in request.memberIds -> "Open lobby"
                        expired || request.isFull -> "Details"
                        else -> "Join lobby"
                    })
                }
                if (onRemove != null) TextButton(onClick = onRemove) { Text("Remove") }
            }
        }
    }
}
