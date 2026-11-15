package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.GameCard
import kotlin.time.Clock

/**
 * Owns saved form inputs, game selection, and up to five recent searches.
 * Creates a request through the shared provider and reports it to navigation.
 * HTTPS validation is basic; the details screen handles image loading failures.
 */
@Composable
fun HomeScreen(onRequestCreated: (GroupRequest) -> Unit) {
    val provider = LocalRequestProvider.current
    val games = remember { createSampleGames() }

    var searchText by rememberSaveable { mutableStateOf("") }
    var recentSearches by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }
    var selectedGameId by rememberSaveable { mutableStateOf<Int?>(null) }
    var playerName by rememberSaveable { mutableStateOf("") }
    var platform by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var imageUrl by rememberSaveable { mutableStateOf("") }
    var startInMinutes by rememberSaveable { mutableStateOf(30) }
    var capacityText by rememberSaveable { mutableStateOf("2") }

    val capacity = capacityText.toIntOrNull()

    val selectedGame = games.firstOrNull { it.id == selectedGameId }
    val visibleGames = games.filter {
        it.name.contains(searchText.trim(), ignoreCase = true)
    }

    val canSubmit = selectedGame != null &&
            playerName.isNotBlank() &&
            platform.isNotBlank() &&
            description.isNotBlank() &&
            imageUrl.trim().startsWith("https://") &&
            imageUrl.trim().length > 8 &&
            capacity != null &&
            capacity >= 2

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Create a request",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    "1. Choose your game",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search games") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    enabled = searchText.isNotBlank(),
                    onClick = {
                        val query = searchText.trim()

                        // Keep the five latest unique searches.
                        recentSearches = ArrayList(
                            (listOf(query) + recentSearches.filter {
                                !it.equals(query, ignoreCase = true)
                            }).take(5)
                        )
                    }
                ) {
                    Text("Search")
                }

                if (recentSearches.isNotEmpty()) {
                    Text(
                        "Recent searches",
                        style = MaterialTheme.typography.titleSmall
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recentSearches.size) { index ->
                            val search = recentSearches[index]

                            OutlinedButton(
                                onClick = { searchText = search }
                            ) {
                                Text(search)
                            }
                        }
                    }
                }
            }
        }

        items(visibleGames, key = { it.id }) { game ->
            GameCard(
                game = game,
                selected = game.id == selectedGameId,
                onClick = { selectedGameId = game.id }
            )
        }

        if (visibleGames.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text("No games match your search.")
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider()

                Text(
                    "2. Describe your group",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Selected game: ${selectedGame?.name ?: "Choose a game above"}"
                )

                RequestField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = "Display name",
                    hint = "Your gaming name",
                    help = "The name you want other players to see."
                )

                RequestField(
                    value = platform,
                    onValueChange = { platform = it },
                    label = "Gaming platform",
                    hint = "PC, PlayStation, Xbox, or Switch",
                    help = "The device or system you will play on."
                )

                Text(
                    "Session starts",
                    style = MaterialTheme.typography.titleMedium
                )

                Column {
                    listOf(
                        30 to "In 30 minutes",
                        60 to "In 1 hour",
                        120 to "In 2 hours"
                    ).forEach { (minutes, label) ->
                        FilterChip(
                            selected = startInMinutes == minutes,
                            onClick = { startInMinutes = minutes },
                            label = { Text(label) }
                        )
                    }
                }

                Text(
                    "Session expires once start time is reached",
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it },
                    label = { Text("Capacity") },
                    supportingText = {
                        Text("Enter A number 2 or greater for group size host included")
                    },
                    isError = capacity == null || capacity < 2,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                RequestField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Who are you looking for?",
                    hint = "Two casual players for tonight. Beginners welcome!",
                    help = "Mention group size, play style, and when you want to play.",
                    singleLine = false
                )

                RequestField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = "Image link",
                    hint = "https://...",
                    help = "Paste a direct HTTPS link to an avatar, team logo, " +
                            "or gaming image—not a search results page."
                )

                Text(
                    "All fields and a game selection are required.",
                    style = MaterialTheme.typography.bodySmall
                )

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSubmit,
                    onClick = {
                        val game = selectedGame ?: return@Button
                        val sessionCapacity = capacity ?: return@Button
                        if (sessionCapacity < 2) return@Button

                        val sessionStartTime =
                            Clock.System.now().toEpochMilliseconds() +
                                startInMinutes * 60_000L

                        val request = provider.addRequest(
                            gameName = game.name,
                            playerName = playerName.trim(),
                            platform = platform.trim(),
                            description = description.trim(),
                            imageUrl = imageUrl.trim(),
                            sessionStartTime = sessionStartTime,
                            capacity = sessionCapacity
                        )

                        onRequestCreated(request)
                    }
                ) {
                    Text("Create request")
                }
            }
        }
    }
}

// Stateless field reused throughout the form.
@Composable
private fun RequestField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    hint: String,
    help: String,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(hint) },
        supportingText = { Text(help) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        modifier = Modifier.fillMaxWidth()
    )
}
