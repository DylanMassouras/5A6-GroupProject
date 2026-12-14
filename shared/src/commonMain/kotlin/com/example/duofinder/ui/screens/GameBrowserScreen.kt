package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import kotlin.time.Clock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.data.game.createFeaturedGames
import com.example.duofinder.di.AppModule
import com.example.duofinder.viewmodels.GameBrowserViewModel
import com.example.duofinder.models.Game
import com.example.duofinder.ui.components.GameGrid
import com.example.duofinder.ui.components.GameSearchBar
import com.example.duofinder.ui.components.RecentSearchesList

/**
 * Shows curated titles until a RAWG search is submitted. Selecting a title opens Find with a
 * game filter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameBrowserScreen(
    viewerId: String?,
    onCreate: () -> Unit,
    onLogin: () -> Unit,
    onFind: (String?) -> Unit,
    onOpenRequest: (GroupRequest) -> Unit
) {
    val signedIn = viewerId != null
    val provider = LocalRequestProvider.current
    val featured = remember { createFeaturedGames() }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val now by produceState(Clock.System.now().toEpochMilliseconds()) {
        while (true) {
            kotlinx.coroutines.delay(15_000)
            value = Clock.System.now().toEpochMilliseconds()
        }
    }
    val open = provider.requests.filter { session ->
        val spots = session.availableSpots ?: return@filter false
        spots > 0 && !session.isExpired(now)
    }
    val uriHandler = LocalUriHandler.current

    var searchText by rememberSaveable { mutableStateOf("") }
    val recentSearches = remember { mutableStateListOf<String>() }

    val model: GameBrowserViewModel = viewModel {
        GameBrowserViewModel(
            repository = AppModule.gameRepository,
            featuredGames = featured
        )
    }

    val state by model.state.collectAsState()

    val browsing = state.games == featured && searchText.isBlank()
    val showFeaturedStrip = browsing && !expanded
    val displayed = if (showFeaturedStrip) {
        val stripIds = listOf(-1, -3, -6, -7, -9)
        stripIds.mapNotNull { id -> featured.firstOrNull { game -> game.id == id } }
    } else {
        state.games
    }
    GameGrid(
        games = displayed,
        featuredStrip = showFeaturedStrip,
        onGame = { onFind(it.name) },
        availability = { game ->
            val count = open.count { it.gameName.equals(game.name, ignoreCase = true) }
            when {
                count == 0 -> null
                count == 1 -> "1 session open"
                else -> "$count sessions open"
            }
        },
        footer = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (browsing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Open sessions", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { onFind(null) }) { Text("View all  ›") }
                    }
                    if (!signedIn) {
                        TextButton(onClick = onLogin) { Text("Log in to see open sessions") }
                    } else if (provider.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    else if (open.isEmpty()) Text(provider.error ?: "No open sessions to show yet.")
                    if (signedIn) open.take(3).forEach { request ->
                        SessionRow(request, now, viewerId, onOpen = { onOpenRequest(request) })
                    }
                }
                TextButton(onClick = { uriHandler.openUri("https://rawg.io") }) {
                    Text("Games and artwork by RAWG")
                }
            }
        },
        showEmptyMessage = !state.isLoading && state.errorMessage == null,
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (signedIn) Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
                    com.example.duofinder.ui.components.DuoIcon("Create session")
                    Spacer(Modifier.width(8.dp))
                    Text("Create lobby")
                }
                GameSearchBar(
                    searchText = searchText,
                    onSearchTextChange = { newText ->
                        searchText = newText

                        if (newText.isBlank()) {
                            model.searchGames("")
                        }
                    },
                    onSearch = {
                        val trimmed = searchText.trim()

                        if (trimmed.isNotBlank()) {
                            recentSearches.remove(trimmed)
                            recentSearches.add(0, trimmed)

                            if (recentSearches.size > 5) {
                                recentSearches.removeLast()
                            }
                        }

                        model.searchGames(trimmed)
                    },
                )

                if (browsing) {
                    FeaturedBanner(featured, onFind)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Featured games", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { expanded = !expanded }) {
                            Text(if (expanded) "Show less" else "View all  ›")
                        }
                    }
                } else if (recentSearches.isNotEmpty()) {
                    RecentSearchesList(searches = recentSearches)
                }

                if (state.isLoading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Searching games…")
                }

                val errorMessage = state.errorMessage

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
    )
}


fun filterGames(games: List<Game>, query: String): List<Game> {
    val queryTrim = query.trim()
    if (queryTrim.isBlank()) return games
    return games.filter { it.name.contains(queryTrim, ignoreCase = true) }
}
