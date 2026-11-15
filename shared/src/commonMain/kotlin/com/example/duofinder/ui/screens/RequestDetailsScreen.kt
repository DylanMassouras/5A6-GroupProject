package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.duofinder.models.GroupRequest
import kotlinx.coroutines.delay
import kotlin.time.Clock

/**
 * Displays the supplied request without looking it up again. Coil loads its URL
 * asynchronously, with separate loading, missing-image, and failure states.
 */
@Composable
fun RequestDetailsScreen(request: GroupRequest) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            request.gameName,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            if (expired) "Session expired" else "Looking for a group",
            style = MaterialTheme.typography.titleMedium,
            color = if (expired) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            if (request.imageUrl.isBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No image supplied")
                }
            } else {
                SubcomposeAsyncImage(
                    model = request.imageUrl,
                    contentDescription = "Image for ${request.gameName} request",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Could not load this image. Check the image link.")
                        }
                    }
                )
            }
        }

        Text(
            request.playerName,
            style = MaterialTheme.typography.titleLarge
        )

        Text("Platform: ${request.platform}")
        Text("Capacity: ${request.capacity} players, including the host")

        val startTime = request.sessionStartTime

        if (startTime == null) {
            Text("Start time not set")
        } else if (expired) {
            Text("Session start time has been reached")
        } else {
            val minutesRemaining =
                (startTime - currentTime + 59_999L) / 60_000L

            Text("Starts in: $minutesRemaining min")
        }

        HorizontalDivider()

        Text(
            "About this request",
            style = MaterialTheme.typography.titleMedium
        )

        Text(request.description)

        if (!request.isUserCreated) {
            Text(
                "Sample player request",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
