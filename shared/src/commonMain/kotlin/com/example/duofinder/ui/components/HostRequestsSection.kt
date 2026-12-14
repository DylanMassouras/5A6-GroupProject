package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.viewmodels.JoinRequestState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Host-only list of join requests for a session, with Accept and Decline for pending ones. */
@Composable
fun HostRequestsSection(
    sessionId: String,
    isFull: Boolean,
    state: JoinRequestState,
    onLoad: (String) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onOpenProfile: (userId: String, name: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    LaunchedEffect(sessionId) {
        onLoad(sessionId)

        while (isActive) {
            delay(5_000)
            onLoad(sessionId)
        }
    }
    val requests = state.requests.filter { request ->
        request.sessionId == sessionId
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Join requests",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedButton(
                onClick = { onLoad(sessionId) },
                enabled = !state.busy
            ) {
                Text("Refresh")
            }
        }

        if (isFull) {
            Text("This session is full. Players must leave or capacity must increase before you can accept another request.")
        }
        if (requests.isEmpty()) {
            Text("No one has asked to join yet.", style = MaterialTheme.typography.bodyMedium)
        }
        requests.forEach { request ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val name = state.requesterNames[request.requesterId] ?: "Unknown player"
                    val applicant = state.requesterProfiles[request.requesterId]
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { onOpenProfile(request.requesterId, name) }) { Text("View profile") }
                    }
                    if (applicant != null) {
                        Text(
                            "Games: " + applicant.favouriteGames.joinToString().ifBlank { "Not set" },
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Skill: ${applicant.skillLevel ?: "Not set"} · Microphone: " +
                                when (applicant.hasMicrophone) {
                                    true -> "Yes"
                                    false -> "No"
                                    null -> "Not set"
                                },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (request.status == "pending") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            val canAccept: Boolean

                            if (state.busy) {
                                canAccept = false
                            } else if (isFull) {
                                canAccept = false
                            } else {
                                canAccept = true
                            }

                            Button(
                                onClick = { onAccept(request.id) },
                                enabled = canAccept
                            ) {
                                Text("Accept")
                            }
                            OutlinedButton(onClick = { onDecline(request.id) }, enabled = !state.busy) { Text("Decline") }
                        }
                    } else {
                        Text(request.status.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
