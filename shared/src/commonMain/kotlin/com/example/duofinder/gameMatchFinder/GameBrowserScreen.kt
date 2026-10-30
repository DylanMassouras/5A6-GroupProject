package com.example.duofinder.gameMatchFinder
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import com.example.duofinder.AppScreen
import duofinder.shared.generated.resources.*

data class Game(
    val id: Int,
    val name: String,
    val imageResId: org.jetbrains.compose.resources.DrawableResource? = null,
)

fun createSampleGames(): List<Game> =
    listOf(
        Game(1, "Moon Quest", Res.drawable.moon),
        Game(2, "Pixel Racer", Res.drawable.pixelcar),
        Game(3, "Forest Keeper", Res.drawable.forest),
        Game(4, "Star Village", Res.drawable.star),
        Game(5, "Crystal Caverns", Res.drawable.crystal),
        Game(6, "Cloud Captain", Res.drawable.cloud),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameBrowserScreen(
    currentScreen: AppScreen = AppScreen.Home,
    onNavigate: (AppScreen) -> Unit = {},
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var recentSearches by rememberSaveable {
        mutableStateOf(arrayListOf<String>())
    }

    val games = remember { createSampleGames() }
    val visibleGames = filterGames(games, searchText)

    Scaffold(
        topBar = { AppTopBar(appName = "Game Browser") },
    ) { innerPadding ->
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            NavigationSidebar(
                currentScreen = currentScreen,
                onNavigate = onNavigate,
                modifier = Modifier.width(96.dp),
            )

            GameGrid(
                games = visibleGames,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                header = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Select your game",
                            style = MaterialTheme.typography.titleLarge,
                        )

                        GameSearchBar(
                            searchText = searchText,
                            onSearchTextChange = { searchText = it },
                            onSearch = {
                                recentSearches =
                                    addRecentSearch(
                                        recentSearches,
                                        searchText,
                                    )
                            },
                        )

                        RecentSearchesList(
                            searches = recentSearches,
                        )
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(appName: String) {
    TopAppBar(
        title = { Text(appName) },
        colors =
            TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    )
}

@Composable
fun NavigationSidebar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxHeight(),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Menu",
                style = MaterialTheme.typography.titleSmall,
            )

            TextButton(
                onClick = { onNavigate(AppScreen.Home) },
                enabled = currentScreen != AppScreen.Home,
            ) {
                Text("Home")
            }

            TextButton(
                onClick = { onNavigate(AppScreen.Profile) },
                enabled = currentScreen != AppScreen.Profile,
            ) {
                Text("Profile")
            }

            TextButton(
                onClick = { onNavigate(AppScreen.FindOthers) },
                enabled = currentScreen != AppScreen.FindOthers,
            ) {
                Text("Players")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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

        Button(onClick = onSearch) {
            Text("Search")
        }
    }
}

@Composable
fun RecentSearchesList(searches: List<String>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Recent searches",
            style = MaterialTheme.typography.titleSmall,
        )

        if (searches.isEmpty()) {
            Text(
                text = "Press Search to save a search.",
                style = MaterialTheme.typography.bodySmall,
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
                            modifier =
                                Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp,
                                ),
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
        columns = GridCells.Adaptive(minSize = 120.dp),
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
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
            val imageResId = game.imageResId

            if (imageResId != null) {
                Image(
                    painter = painterResource(imageResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                )
            } else {
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("No image")
                    }
                }
            }

            Text(text = game.name)
        }
    }
}

fun filterGames(
    games: List<Game>,
    query: String,
): List<Game> {
    val queryTrim = query.trim()
    if (queryTrim.isBlank()) return games
    return games.filter { it.name.contains(queryTrim, ignoreCase = true) }
}

fun addRecentSearch(
    currentSearches: List<String>,
    query: String,
): ArrayList<String> {
    val queryTrim = query.trim()
    if (queryTrim.isBlank()) return ArrayList(currentSearches)

    val updatedSearches = currentSearches.toMutableList()
    updatedSearches.add(0, queryTrim)
    return ArrayList(updatedSearches.take(5))
}
