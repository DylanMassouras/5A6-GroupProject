package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.GroupRequest

/** Shows the live countdown. Chat creation stays with the host screen. */
@Composable
internal fun LobbyHeader(
    request: GroupRequest,
    now: Long,
    started: Boolean,
    chatEnabled: Boolean,
    openChat: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(request.gameName, style = MaterialTheme.typography.titleMedium, maxLines = 2)
            Text(request.platform, style = MaterialTheme.typography.bodySmall)
        }
        request.sessionStartTime?.let { start ->
            Column(horizontalAlignment = Alignment.End) {
                Text("Starts in", style = MaterialTheme.typography.labelSmall)
                Text(
                    if (started) "Started" else formatCountdown(start - now),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(formatLocalStart(start, now), style = MaterialTheme.typography.labelSmall)
            }
        }
        FilledTonalButton(enabled = chatEnabled, onClick = openChat) { Text("Chat") }
    }
}
