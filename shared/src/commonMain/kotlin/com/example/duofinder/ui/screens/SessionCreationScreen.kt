package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.models.ProfilePlatforms
import com.example.duofinder.ui.components.GameCard
import kotlin.time.Clock
import kotlinx.coroutines.launch

/**
 * Owns saved form inputs, game selection, and up to five recent searches.
 * Creates a request through the shared provider and reports it to navigation.
 * HTTPS validation is basic; the details screen handles image loading failures.
 */
@Composable
fun SessionCreationScreen(onRequestCreated: (GroupRequest) -> Unit) {
    val provider = LocalRequestProvider.current
    val games = remember { createSampleGames() }

    var searchText by rememberSaveable { mutableStateOf("") }
    var recentSearches by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }
    var selectedGameId by rememberSaveable { mutableStateOf<Int?>(null) }
    var platform by rememberSaveable { mutableStateOf("") }
    var startInMinutes by rememberSaveable { mutableStateOf(30) }
    var capacityText by rememberSaveable { mutableStateOf("2") }
    var submitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val capacity = capacityText.toIntOrNull()

    val selectedGame = games.firstOrNull { it.id == selectedGameId }
    val visibleGames = games.filter {
        it.name.contains(searchText.trim(), ignoreCase = true)
    }

    val canSubmit = selectedGame != null &&
            !submitting &&
            platform.isNotBlank() &&
            capacity != null &&
            capacity >= 2

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Create a request",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            selectedGame?.name ?: "Pick a game to get started",
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Text(
                    "1. Choose your game",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "2. Describe your group",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                PlatformDropdown(platform = platform, onSelect = { platform = it })

                Text(
                    "Session starts",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                Text(
                    "A game, platform, and capacity are required.",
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

                        scope.launch {
                            submitting = true
                            submitError = null
                            provider.addRequest(
                                gameName = game.name,
                                platform = platform.trim(),
                                description = "",
                                imageUrl = "",
                                sessionStartTime = sessionStartTime,
                                capacity = sessionCapacity
                            ).onSuccess(onRequestCreated)
                                .onFailure { submitError = "Could not create the session. Check your connection and try again." }
                            submitting = false
                        }
                    }
                ) {
                    Text(if (submitting) "Creating…" else "Create request")
                }
                submitError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            }
        }
    }
}

// Platform choices match the profile form so players can be matched consistently.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlatformDropdown(platform: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = platform,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Gaming platform") },
            placeholder = { Text("Choose a platform") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ProfilePlatforms.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}
