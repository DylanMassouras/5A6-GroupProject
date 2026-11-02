package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.model.GroupRequest
import kotlinx.coroutines.delay
import kotlin.time.Clock

/**
 * Reads the shared observable requests and saves the current search through rotation.
 * Filters by game, platform, or player; only user-created posts offer removal.
 */
@Composable
fun FindPlayersScreen(onOpenRequest: (GroupRequest) -> Unit) {
    val provider = LocalRequestProvider.current
    var searchText by rememberSaveable { mutableStateOf("") }

    val currentTime by produceState(
        initialValue = Clock.System.now().toEpochMilliseconds()
    ) {
        while (true) {
            delay(1_000)
            value = Clock.System.now().toEpochMilliseconds()
        }
    }

    val visibleRequests = provider.requests.filter { request ->
        request.gameName.contains(searchText, ignoreCase = true) ||
                request.platform.contains(searchText, ignoreCase = true) ||
                request.playerName.contains(searchText, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Find Players",
                    style = MaterialTheme.typography.headlineSmall
                )
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search game, platform, or player") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (visibleRequests.isEmpty()) {
            item { Text("No matching requests.") }
        }

        items(visibleRequests, key = { it.id }) { request ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        request.gameName,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("${request.playerName} • ${request.platform}")
                    Text("Capacity: ${request.capacity} players, including the host")

                    val startTime = request.sessionStartTime
                    val expired = request.isExpired(currentTime)

                    if (startTime == null) {
                        Text("Start time not set")
                    } else if (expired) {
                        Text(
                            "Session expired",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        val minutesRemaining =
                            (startTime - currentTime + 59_999L) / 60_000L

                        Text("Starts in: $minutesRemaining min")
                    }

                    Text(request.description, maxLines = 2)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onOpenRequest(request) }) {
                            Text("View details")
                        }

                        if (request.isUserCreated) {
                            TextButton(
                                onClick = { provider.removeRequest(request.id) }
                            ) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }
        }
    }
}
