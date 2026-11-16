package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.ProfileImageRender
import kotlinx.coroutines.delay
import kotlin.time.Clock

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
        else -> "In ${(startTime - currentTime + 59_999L) / 60_000L} min"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            if (expired) "Session expired" else "Looking for a group",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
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

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                ProfileImageRender(
                    userName = request.playerName,
                    size = 80.dp,
                    avatarUrl = request.hostAvatarUrl
                )
                Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(
                        request.gameName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text("Hosted by ${request.playerName}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        SuggestionChip(onClick = {}, label = { Text(request.platform) })
                        SuggestionChip(onClick = {}, label = { Text("Capacity: ${request.capacity}") })
                        SuggestionChip(onClick = {}, label = { Text(availabilityLabel) })
                    }
                }
            }
        }

        if (request.imageUrl.isNotBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                SubcomposeAsyncImage(
                    model = request.imageUrl,
                    contentDescription = "Image for ${request.gameName} request",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("Could not load this image. Check the image link.")
                        }
                    }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow("Platform", request.platform)
                DetailRow("Capacity", "${request.capacity} (including host)")
                DetailRow("Availability", availabilityLabel)
                DetailRow("Starts", startLabel)
                if (request.description.isNotBlank()) {
                    HorizontalDivider()
                    Text("About this request", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(request.description)
                }
            }
        }

        if (!expired) joinSection()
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

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "Not set" }, fontWeight = FontWeight.Medium)
    }
}
