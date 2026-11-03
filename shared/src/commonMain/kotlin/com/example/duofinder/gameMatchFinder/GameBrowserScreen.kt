package com.example.duofinder.gameMatchFinder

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
import org.jetbrains.compose.resources.painterResource

data class Game(
    val id: Int,
    val name: String,
    val imageResId: org.jetbrains.compose.resources.DrawableResource? = null,
)

fun createSampleGames(): List<Game> = listOf(
    Game(1, "Moon Quest", null),
    Game(2, "Pixel Racer", null),
    Game(3, "Forest Keeper", null),
    Game(4, "Star Village", null),
    Game(5, "Crystal Caverns", null),
    Game(6, "Cloud Captain", null),
)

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

@Composable
fun GameSearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = searchText,
            onValueChange = onSearchTextChange,
            label = { Text("Search games") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Search")
        }
    }
}

@Composable
fun RecentSearchesList(searches: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Recent searches",
            style = MaterialTheme.typography.titleSmall,
        )

        if (searches.isEmpty()) {
            Text(
                text = "Press Search to save a search query.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(searches) { search ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = search,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameGrid(
    games: List<Game>,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 130.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(
            key = "header",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            header()
        }

        if (games.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text("No games found")
            }
        } else {
            items(
                items = games,
                key = { game -> game.id },
            ) { game ->
                GameCard(game = game)
            }
        }
    }
}

@Composable
fun GameCard(game: Game) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (game.imageResId != null) {
                Image(
                    painter = painterResource(game.imageResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                )
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = game.name.take(2).uppercase(),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }

            Text(
                text = game.name,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

fun filterGames(games: List<Game>, query: String): List<Game> {
    val queryTrim = query.trim()
    if (queryTrim.isBlank()) return games
    return games.filter { it.name.contains(queryTrim, ignoreCase = true) }
}