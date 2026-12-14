package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.GroupRequest

/** Lists the host first and avoids repeating them when membership includes their ID. */
@Composable
internal fun SessionRoster(request: GroupRequest) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Session roster", style = MaterialTheme.typography.titleMedium)
            Text("Host: ${request.playerName}")
            val guests = request.memberIds.filterNot { it == request.hostId }
            if (guests.isEmpty()) {
                Text("No other players have joined yet.")
            } else {
                guests.forEach { id ->
                    Text(request.memberNames[id] ?: "Unknown player")
                }
            }
        }
    }
}
