package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Displays the supplied request without looking it up again, styled like the profile screen.
 * The optional image loads asynchronously through Coil.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RequestDetailsScreen(
    request: GroupRequest,
    currentUserId: String? = null,
    joinSection: @Composable () -> Unit = {}
) {
    val currentTime by produceState(
        initialValue = Clock.System.now().toEpochMilliseconds(),
        key1 = request.id,
        key2 = request.sessionStartTime
    ) {
        value = Clock.System.now().toEpochMilliseconds()

        while (
            request.sessionStartTime != null &&
            !request.isExpired(value)
        ) {
            delay(1_000)
            value = Clock.System.now().toEpochMilliseconds()
        }
    }

    val expired = request.isExpired(currentTime)

    val provider = LocalRequestProvider.current
    val scope = rememberCoroutineScope()

    var leaving by remember(request.id, currentUserId) {
        mutableStateOf(false)
    }

    var leaveError by remember(request.id, currentUserId) {
        mutableStateOf<String?>(null)
    }

    val canLeave: Boolean

    if (currentUserId == null) {
        canLeave = false
    } else if (currentUserId == request.hostId) {
        canLeave = false
    } else {
        canLeave = request.memberIds.contains(currentUserId)
    }

    var showEditDialog by rememberSaveable(request.id, currentUserId) {
        mutableStateOf(false)
    }

    val canEdit: Boolean

    if (currentUserId == null) {
        canEdit = false
    } else if (request.hostId != currentUserId) {
        canEdit = false
    } else if (expired) {
        canEdit = false
    } else {
        canEdit = true
    }

    val spots = request.availableSpots
    val availabilityLabel: String

    if (expired) {
        availabilityLabel = "Expired"
    } else if (spots == null) {
        availabilityLabel = "Available spots not loaded"
    } else if (request.isFull) {
        availabilityLabel = "Full"
    } else if (spots == 1) {
        availabilityLabel = "1 spot available"
    } else {
        availabilityLabel = "$spots spots available"
    }
    val startTime = request.sessionStartTime
    val startLabel = when {
        startTime == null -> "Not set"
        expired -> "Start time reached"
        else -> "${formatLocalStart(startTime, currentTime)} (in ${(startTime - currentTime + 59_999L) / 60_000L} min)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SessionArtwork(request)

        Text(
            if (expired) "Session expired" else "Looking for a group",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (expired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (canEdit) {
            Button(
                onClick = {
                    showEditDialog = true
                }
            ) {
                Text("Edit session")
            }
        }

        SessionSummary(request, availabilityLabel, startLabel)
        SessionRoster(request)

        if (canLeave) {
            Text("You have joined this session.")

            OutlinedButton(
                onClick = {
                    leaving = true
                    leaveError = null

                    scope.launch {
                        try {
                            val result = provider.leaveSession(request.id)

                            if (result.isFailure) {
                                leaveError = "Could not leave the session. Try again."
                            }
                        } finally {
                            leaving = false
                        }
                    }
                },
                enabled = !leaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (leaving) {
                    Text("Leaving…")
                } else {
                    Text("Leave session")
                }
            }

            val errorMessage = leaveError

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else if (!expired) {
            joinSection()
        }
    }

    if (showEditDialog && canEdit) {
        SessionEditDialog(
            request = request,
            onDismiss = {
                showEditDialog = false
            },
            onSaved = {
                showEditDialog = false
            }
        )
    }
}
