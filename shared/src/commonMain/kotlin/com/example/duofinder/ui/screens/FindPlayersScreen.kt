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
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.ProfileImageRender
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock

/**
 * Reads the shared observable requests and saves the current search through rotation.
 * Filters by game, platform, or player; only user-created posts offer removal.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FindPlayersScreen(
    currentUserId: String?,
    onCreate: () -> Unit,
    onOpenRequest: (GroupRequest) -> Unit
) {
    val provider = LocalRequestProvider.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(currentUserId) { provider.refresh() }
    var searchText by rememberSaveable { mutableStateOf("") }

    val currentTime by produceState(
        initialValue = Clock.System.now().toEpochMilliseconds()
    ) {
        while (true) {
            delay(1_000)
            value = Clock.System.now().toEpochMilliseconds()
        }
    }

    var selectedGame by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedPlatform by rememberSaveable { mutableStateOf<String?>(null) }

    var gameMenuExpanded by remember { mutableStateOf(false) }
    var platformMenuExpanded by remember { mutableStateOf(false) }

    val games = provider.requests
        .map { it.gameName }
        .distinctBy { it.lowercase() }
        .sorted()

    val platforms = provider.requests
        .map { it.platform }
        .distinctBy { it.lowercase() }
        .sorted()

    val visibleRequests = provider.requests.filter { request ->
        val matchesSearch =
            request.gameName.contains(searchText.trim(), ignoreCase = true) ||
            request.platform.contains(searchText.trim(), ignoreCase = true) ||
            request.playerName.contains(searchText.trim(), ignoreCase = true)

        val matchesGame =
            selectedGame == null ||
            request.gameName.equals(selectedGame, ignoreCase = true)

        val matchesPlatform =
            selectedPlatform == null ||
            request.platform.equals(selectedPlatform, ignoreCase = true)

        matchesSearch && matchesGame && matchesPlatform
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Button(onClick = onCreate, enabled = currentUserId != null) {
                    Text(if (currentUserId == null) "Log in to create a session" else "Create a session")
                }
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search game, platform, or player") },
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedButton(onClick = { gameMenuExpanded = true }) {
                        Text("Game: ${selectedGame ?: "All games"}")
                    }

                    DropdownMenu(
                        expanded = gameMenuExpanded,
                        onDismissRequest = { gameMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All games") },
                            onClick = {
                                selectedGame = null
                                gameMenuExpanded = false
                            }
                        )

                        games.forEach { game ->
                            DropdownMenuItem(
                                text = { Text(game) },
                                onClick = {
                                    selectedGame = game
                                    gameMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Box {
                    OutlinedButton(onClick = { platformMenuExpanded = true }) {
                        Text("Platform: ${selectedPlatform ?: "All platforms"}")
                    }

                    DropdownMenu(
                        expanded = platformMenuExpanded,
                        onDismissRequest = { platformMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All platforms") },
                            onClick = {
                                selectedPlatform = null
                                platformMenuExpanded = false
                            }
                        )

                        platforms.forEach { platform ->
                            DropdownMenuItem(
                                text = { Text(platform) },
                                onClick = {
                                    selectedPlatform = platform
                                    platformMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (provider.loading) item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        provider.error?.let { message ->
            item { Text(message, color = MaterialTheme.colorScheme.error) }
        }
        if (visibleRequests.isEmpty() && !provider.loading) {
            item { Text("No matching requests.") }
        }

        items(visibleRequests, key = { it.id }) { request ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val startTime = request.sessionStartTime
                    val expired = request.isExpired(currentTime)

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

                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        ProfileImageRender(
                            userName = request.playerName,
                            size = 56.dp,
                            avatarUrl = request.hostAvatarUrl
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        ) {
                            Text(
                                request.gameName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Hosted by ${request.playerName}",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SuggestionChip(onClick = {}, label = { Text(request.platform) })
                        SuggestionChip(onClick = {}, label = { Text("Capacity: ${request.capacity}") })
                        SuggestionChip(onClick = {}, label = { Text(availabilityLabel) })
                        SuggestionChip(onClick = {}, label = {
                            Text(
                                when {
                                    startTime == null -> "No start time"
                                    expired -> "Expired"
                                    else -> "Starts in ${(startTime - currentTime + 59_999L) / 60_000L} min"
                                }
                            )
                        })
                    }

                    if (request.description.isNotBlank()) {
                        Text(
                            request.description,
                            maxLines = 2,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onOpenRequest(request) }) {
                            Text("View details")
                        }

                        if (request.hostId == currentUserId) {
                            TextButton(
                                onClick = { scope.launch { provider.removeRequest(request.id) } }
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
