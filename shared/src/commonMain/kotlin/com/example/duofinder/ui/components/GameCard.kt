package com.example.duofinder.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.duofinder.models.Game
import org.jetbrains.compose.resources.painterResource

@Composable
fun GameArtwork(game: Game, modifier: Modifier) {
    val image = game.image
    if (image != null) {
        Image(painterResource(image), null, modifier, contentScale = ContentScale.Crop)
    } else if (!game.imageUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = game.imageUrl, contentDescription = null,
            contentScale = ContentScale.Crop, modifier = modifier,
            loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } },
            error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { DuoIcon("DuoFinder") } }
        )
    }
}

@Composable
fun GameCard(
    game: Game,
    selected: Boolean = false,
    availability: String? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(if (selected) 3.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.12f), contentAlignment = Alignment.BottomStart) {
            GameArtwork(game, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                listOf(Color.Transparent, Color(0x44060712), Color(0xFC080916))
            )))
            Column(Modifier.padding(12.dp)) {
                Text(game.name, color = Color.White, style = MaterialTheme.typography.titleMedium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (selected) Text("✓ Selected", color = Color.White)
                else if (availability != null) Text(availability, color = Color(0xFFDDDDEF),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
