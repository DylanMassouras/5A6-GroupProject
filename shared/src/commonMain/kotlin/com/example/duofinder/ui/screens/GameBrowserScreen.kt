package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.animation.Crossfade
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.DuoIcon
import com.example.duofinder.ui.components.GameArtwork
import com.example.duofinder.ui.theme.Violet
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
    val open = provider.requests.filter { !it.isExpired(now) && !it.isFull && it.availableSpots != null }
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
    val displayed = if (browsing && !expanded) listOf(0, 2, 5, 6, 8).map { featured[it] } else state.games
    GameGrid(
        games = displayed,
        featuredStrip = browsing && !expanded,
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

@Composable
private fun FeaturedBanner(games: List<Game>, find: (String?) -> Unit) {
    val slides = listOf(4, 5, 0)
    val descriptions = listOf("Squad up for your next drop.", "Find a teammate for your next match.", "Build a world together.")
    var slide by rememberSaveable { mutableStateOf(0) }
    val game = games[slides[slide]]
    Surface(shape = MaterialTheme.shapes.extraLarge, color = Color(0xFF201735), contentColor = Color.White) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 620.dp
            Crossfade(targetState = game, modifier = Modifier.matchParentSize()) { featuredGame ->
                GameArtwork(featuredGame, Modifier.fillMaxSize())
            }
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                listOf(Color(0xFF1B1534), Color(0xBF201735), Color(0x10201735))
            )))
            Column(Modifier.fillMaxWidth().padding(if (wide) 38.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("✦   FEATURED GAME", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE2D7FF))
                Text(game.name, style = if (wide) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                Text(descriptions[slide])
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = { find(game.name) }, shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = Violet, contentColor = Color.White)) {
                        DuoIcon("Friends")
                        Text("  Find players")
                    }
                    Row {
                        FilledTonalIconButton(onClick = { slide = (slide + slides.size - 1) % slides.size }) { DuoIcon("Back", "Previous game") }
                        FilledTonalIconButton(onClick = { slide = (slide + 1) % slides.size }) { DuoIcon("Next", "Next game") }
                    }
                }
            }
        }
    }
}

fun filterGames(games: List<Game>, query: String): List<Game> {
    val queryTrim = query.trim()
    if (queryTrim.isBlank()) return games
    return games.filter { it.name.contains(queryTrim, ignoreCase = true) }
}
