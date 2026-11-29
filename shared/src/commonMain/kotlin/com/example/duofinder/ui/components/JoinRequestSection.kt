package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.request.JoinRequest
import com.example.duofinder.viewmodels.JoinRequestState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Join button for a live session. [sessionId] is null for sample posts that
 * are not stored in Supabase, so there is nothing to send a request to.
 */
@Composable
fun JoinRequestSection(
    sessionId: String?,
    signedIn: Boolean,
    isFull: Boolean,
    state: JoinRequestState,
    onLoad: () -> Unit,
    onRequest: (String) -> Unit,
    onCancel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(sessionId, signedIn) {
        if (signedIn && sessionId != null) {
            onLoad()

            while (isActive) {
                delay(5_000)
                onLoad()
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        var pending: JoinRequest? = null

        for (request in state.requests) {
            if (request.sessionId == sessionId && request.status == "pending") {
                pending = request
                break
            }
        }

        val pendingRequest = pending
        when {
            sessionId == null -> {
                Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Request to join") }
                Text(
                    "This is a sample post, so it can't receive join requests.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            !signedIn -> Text("Sign in to request to join.", style = MaterialTheme.typography.bodyMedium)
            pendingRequest != null -> {
                Text("Request pending", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = { onCancel(pendingRequest.id) },
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancel request") }
            }
            isFull -> {
                Text(
                    text = "This session is full.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> Button(
                onClick = { onRequest(sessionId) },
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.busy) "Sending…" else "Request to join") }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}
