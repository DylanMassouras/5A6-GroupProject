package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.Game

/**
 * Spans the header and footer across the grid. The compact featured strip scrolls horizontally
 * on narrow displays.
 */
@Composable
fun GameGrid(
    games: List<Game>,
    modifier: Modifier = Modifier,
    showEmptyMessage: Boolean = true,
    featuredStrip: Boolean,
    onGame: (Game) -> Unit,
    availability: (Game) -> String?,
    footer: @Composable () -> Unit,
    header: @Composable () -> Unit = {},
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 148.dp),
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
            if (showEmptyMessage) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("No games found")
                }
            }
        } else if (featuredStrip) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                BoxWithConstraints {
                    if (maxWidth < 720.dp) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(games, key = { it.id }) { game ->
                                Box(Modifier.width(158.dp)) {
                                    GameCard(game, availability = availability(game)) { onGame(game) }
                                }
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            games.forEach { game ->
                                Box(Modifier.weight(1f)) {
                                    GameCard(game, availability = availability(game)) { onGame(game) }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            items(
                items = games,
                key = { game -> game.id },
            ) { game ->
                GameCard(game = game, availability = availability(game)) { onGame(game) }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { footer() }
    }
}
