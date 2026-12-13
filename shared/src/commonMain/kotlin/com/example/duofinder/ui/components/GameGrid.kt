package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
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

@Composable
fun GameGrid(
    games: List<Game>,
    modifier: Modifier = Modifier,
    showEmptyMessage: Boolean = true,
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
            if (showEmptyMessage) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("No games found")
                }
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
