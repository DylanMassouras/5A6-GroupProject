package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.models.MinPlayersToProceed
import com.example.duofinder.ui.components.DuoPanel
import com.example.duofinder.ui.components.InfoBadge

/** Exposes host controls only before the start time. The parent owns pending operations. */
@Composable
internal fun LobbyActions(
    request: GroupRequest,
    started: Boolean,
    currentUserId: String?,
    busy: Boolean,
    error: String?,
    notice: String?,
    onProceed: (Boolean) -> Unit,
    onInvite: () -> Unit,
    onSaveTeam: () -> Unit,
    onLeave: () -> Unit
) {
    val isHost = currentUserId == request.hostId
    DuoPanel {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoBadge("${request.playerCount} / ${request.capacity} players")
            InfoBadge(when {
                started -> "Started"
                request.isFull -> "Full"
                else -> "Open"
            })
        }
        val goingAhead = request.proceedAnyway && request.playerCount > MinPlayersToProceed
        if (isHost && !started) {
            when {
                goingAhead -> {
                    Text(
                        "Going ahead with ${request.playerCount} players if the lobby doesn't fill.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(
                        enabled = !busy,
                        onClick = {
                            onProceed(false)
                        }
                    ) { Text("Don't go ahead") }
                }
                request.canProceedUnfilled -> Button(
                    enabled = !busy,
                    onClick = {
                        onProceed(true)
                    }
                ) { Text("Go ahead without a full lobby") }
                !request.isFull -> Text(
                    "You need more than $MinPlayersToProceed players, including you, to go ahead without a full lobby.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        notice?.let { Text(it, style = MaterialTheme.typography.bodySmall) }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isHost && !started) {
                OutlinedButton(enabled = !busy, onClick = onInvite) { Text("Invite") }
            }
            if (currentUserId != null) {
                OutlinedButton(
                    enabled = !busy,
                    onClick = onSaveTeam
                ) { Text("Save team") }
            }
        }

        OutlinedButton(enabled = !busy, onClick = onLeave) {
            Text(if (isHost) "Close lobby" else "Leave lobby", color = MaterialTheme.colorScheme.error)
        }
    }
}
