package com.example.duofinder.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.models.Game
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.models.Game
import com.example.duofinder.ui.components.GameGrid
import com.example.duofinder.ui.components.GameSearchBar
import com.example.duofinder.ui.components.RecentSearchesList



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameBrowserScreen() {
    var searchText by rememberSaveable { mutableStateOf("") }
    val recentSearches = remember { mutableStateListOf<String>() }

    val games = remember { createSampleGames() }
    val visibleGames = filterGames(games, searchText)

    GameGrid(
        games = visibleGames,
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
                    onSearchTextChange = { searchText = it },
                    onSearch = {
                        val trimmed = searchText.trim()
                        if (trimmed.isNotBlank()) {
                            recentSearches.remove(trimmed)
                            recentSearches.add(0, trimmed)
                            if (recentSearches.size > 5) {
                                recentSearches.removeLast()
                            }
                        }
                    },
                )

                RecentSearchesList(searches = recentSearches)
            }
        },
    )
}








fun filterGames(games: List<Game>, query: String): List<Game> {
    val queryTrim = query.trim()
    if (queryTrim.isBlank()) return games
    return games.filter { it.name.contains(queryTrim, ignoreCase = true) }
}