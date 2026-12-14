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
    val listed = provider.requests.filter { session ->
        if (!session.isExpired(currentTime)) return@filter true
        if (currentUserId == null) return@filter false

        val isHost = session.hostId == currentUserId
        val isMember = currentUserId in session.memberIds
        isHost || isMember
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
