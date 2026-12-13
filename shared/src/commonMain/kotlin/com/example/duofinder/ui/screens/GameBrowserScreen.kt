package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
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
fun GameBrowserScreen() {
    val uriHandler = LocalUriHandler.current

    var searchText by rememberSaveable { mutableStateOf("") }
    val recentSearches = remember { mutableStateListOf<String>() }

    val model: GameBrowserViewModel = viewModel {
        GameBrowserViewModel(
            repository = AppModule.gameRepository,
            featuredGames = createFeaturedGames()
        )
    }

    val state by model.state.collectAsState()

    GameGrid(
        games = state.games,
        showEmptyMessage = !state.isLoading && state.errorMessage == null,
        header = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Select your game",
                    style = MaterialTheme.typography.headlineSmall,
                )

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

                RecentSearchesList(searches = recentSearches)

                TextButton(
                    onClick = {
                        uriHandler.openUri("https://rawg.io")
                    }
                ) {
                    Text("Game search data and images provided by RAWG")
                }

                if (state.isLoading) {
                    CircularProgressIndicator()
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
