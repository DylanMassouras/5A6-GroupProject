package com.example.duofinder.ui.components

import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.duofinder.models.Game
import org.jetbrains.compose.resources.painterResource

/** Prefers bundled artwork and uses Coil for remote covers, including loading and error states. */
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
