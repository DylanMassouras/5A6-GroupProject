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
import com.example.duofinder.models.filterSessions
import com.example.duofinder.ui.components.ProfileImageRender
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
    initialGame: String?,
    onCreate: () -> Unit,
    onLogin: () -> Unit,
    onOpenRequest: (GroupRequest) -> Unit
) {
    val provider = LocalRequestProvider.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(currentUserId) { if (currentUserId != null) provider.refresh() }
    var searchText by rememberSaveable { mutableStateOf("") }

    val currentTime by produceState(
        initialValue = Clock.System.now().toEpochMilliseconds()
    ) {
        while (true) {
            delay(1_000)
            value = Clock.System.now().toEpochMilliseconds()
        }
    }

    var selectedGame by rememberSaveable(initialGame) { mutableStateOf(initialGame) }
    var selectedPlatform by rememberSaveable { mutableStateOf<String?>(null) }

    var gameMenuExpanded by remember { mutableStateOf(false) }
    var platformMenuExpanded by remember { mutableStateOf(false) }

    // Expired sessions stay in the list only for the players still in their lobby.
    val listed = provider.requests.filter {
        !it.isExpired(currentTime) || (currentUserId != null && (it.hostId == currentUserId || currentUserId in it.memberIds))
    }

    val games = listed
        .map { it.gameName }
        .distinctBy { it.lowercase() }
        .sorted()

    val platforms = listed
        .map { it.platform }
        .distinctBy { it.lowercase() }
        .sorted()

    val visibleRequests = listed.filterSessions(
        searchText = searchText,
        game = selectedGame,
        platform = selectedPlatform
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                if (currentUserId != null) Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
                    com.example.duofinder.ui.components.DuoIcon("Create session")
                    Spacer(Modifier.width(8.dp))
                    Text("Create lobby")
                }
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Game, platform or player") },
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    leadingIcon = { com.example.duofinder.ui.components.DuoIcon("Search") },
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    TextButton(onClick = {
                        selectedGame = null
                        selectedPlatform = null
                        searchText = ""
                    }) { Text("Reset") }
                }
            }
        }

        if (currentUserId == null) {
            item {
                com.example.duofinder.ui.components.DuoPanel {
                    Text("Ready to play?", style = MaterialTheme.typography.titleLarge)
                    Text("Log in to see open sessions and request a spot.")
                    Button(onClick = onLogin) { Text("Log in") }
                }
            }
            return@LazyColumn
        }
        if (provider.loading) item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        provider.error?.let { message ->
            item { Text(message, color = MaterialTheme.colorScheme.error) }
        }
        if (visibleRequests.isEmpty() && !provider.loading && provider.error == null) {
            item { Text("No sessions match. Try another game or platform.") }
        }

        items(visibleRequests, key = { it.id }) { request ->
            SessionRow(request, currentTime, currentUserId, onOpen = { onOpenRequest(request) },
                onRemove = if (request.hostId == currentUserId) {
                    { scope.launch { provider.removeRequest(request.id) } }
                } else null
            )
        }
    }
}

@Composable
internal fun SessionRow(request: GroupRequest, now: Long, viewerId: String?, onOpen: () -> Unit, onRemove: (() -> Unit)? = null) {
    val expired = request.isExpired(now)
    val spots = request.availableSpots
    val status = when {
        expired -> "Expired"
        spots == null -> "Unknown"
        spots == 0 -> "Full"
        spots == 1 -> "1 spot left"
        else -> "$spots spots left"
    }
    val tint = when {
        expired -> MaterialTheme.colorScheme.error
        spots == null -> MaterialTheme.colorScheme.onSurfaceVariant
        spots == 0 -> androidx.compose.ui.graphics.Color(0xFFFFB454)
        else -> MaterialTheme.colorScheme.tertiary
    }
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(Modifier.padding(14.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (request.imageUrl.isBlank()) {
                ProfileImageRender(userName = request.playerName, size = 48.dp, avatarUrl = request.hostAvatarUrl)
            } else {
                Surface(shape = MaterialTheme.shapes.small) {
                    coil3.compose.AsyncImage(model = request.imageUrl, contentDescription = null,
                        modifier = Modifier.size(56.dp), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(request.gameName, style = MaterialTheme.typography.titleMedium)
                Text("${request.playerName} · ${request.platform}", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                val start = request.sessionStartTime
                if (start != null) Text(if (expired) "Lobby open" else
                    "${formatLocalStart(start, now)} · in ${(start - now + 59_999L) / 60_000L} min",
                    style = MaterialTheme.typography.bodySmall)
                if (request.description.isNotBlank()) Text(request.description, maxLines = 2,
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Surface(color = tint.copy(alpha = 0.1f), contentColor = tint, shape = MaterialTheme.shapes.small) {
                    Text(status, Modifier.padding(8.dp), style = MaterialTheme.typography.labelMedium)
                }
                Text("Capacity ${request.capacity}", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onOpen) {
                    Text(when {
                        viewerId == request.hostId || viewerId in request.memberIds -> "Open lobby"
                        expired || request.isFull -> "Details"
                        else -> "Join lobby"
                    })
                }
                if (onRemove != null) TextButton(onClick = onRemove) { Text("Remove") }
            }
        }
    }
}
