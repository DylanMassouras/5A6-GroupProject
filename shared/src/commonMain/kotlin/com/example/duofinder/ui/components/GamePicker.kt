package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.data.game.createFeaturedGames
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.Game
import com.example.duofinder.viewmodels.GameBrowserViewModel

/**
 * Keeps search state separate for each picker key and delegates single or multiple selection to
 * the caller.
 */
@Composable
fun GamePicker(
    pickerKey: String,
    selectedNames: List<String>,
    onSelect: (Game) -> Unit
) {
    val model: GameBrowserViewModel = viewModel(key = pickerKey) {
        GameBrowserViewModel(AppModule.gameRepository, createFeaturedGames())
    }
    val state by model.state.collectAsState()
    var searchText by rememberSaveable { mutableStateOf("") }
    val recentSearches = remember { mutableStateListOf<String>() }
    val uriHandler = LocalUriHandler.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GameSearchBar(
            searchText = searchText,
            onSearchTextChange = { text ->
                searchText = text
                if (text.isBlank()) {
                    model.searchGames("")
                }
            },
            onSearch = {
                val query = searchText.trim()
                if (query.isNotBlank()) {
                    recentSearches.remove(query)
                    recentSearches.add(0, query)
                    if (recentSearches.size > 5) {
                        recentSearches.removeLast()
                    }
                }
                model.searchGames(query)
            }
        )
        for (query in recentSearches) {
            TextButton(onClick = {
                searchText = query
                model.searchGames(query)
            }) {
                Text(query)
            }
        }
        TextButton(onClick = { uriHandler.openUri("https://rawg.io") }) {
            Text("Game search data and images provided by RAWG")
        }
        if (state.isLoading) {
            CircularProgressIndicator()
        }
        val error = state.errorMessage
        if (error != null) {
            Text(error, color = MaterialTheme.colorScheme.error)
        } else if (!state.isLoading && state.games.isEmpty()) {
            Text("No games found")
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.games, key = { it.id }) { game ->
                Box(Modifier.width(158.dp)) {
                    GameCard(game, selected = game.name in selectedNames) { onSelect(game) }
                }
            }
        }
    }
}
