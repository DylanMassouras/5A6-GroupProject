package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import com.example.duofinder.data.game.createFeaturedGames
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.Game

/** Matches saved game names to featured artwork when a profile has no cover URL. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserInterestsDisplay(interests: List<Game>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Favourite games",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (interests.isEmpty()) {
            Text(
                text = "No interests selected",
                color = MaterialTheme.colorScheme.outline,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val featured = remember { createFeaturedGames() }
            interests.forEach { interest ->
                val game = if (interest.imageUrl.isNullOrBlank()) {
                    featured.firstOrNull { it.name.equals(interest.name, ignoreCase = true) } ?: interest
                } else interest
                if (game.image != null || !game.imageUrl.isNullOrBlank()) {
                    Box(Modifier.width(140.dp)) { GameCard(game, onClick = null) }
                } else {
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        Text(game.name, Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}
