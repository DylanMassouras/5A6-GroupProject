package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.duofinder.models.GroupRequest

/** Shows the session cover and links back to RAWG when the artwork came from its catalog. */
@Composable
internal fun SessionArtwork(request: GroupRequest) {
    val uriHandler = LocalUriHandler.current
    if (request.imageUrl.isNotBlank()) {
        if (request.imageUrl.startsWith("https://media.rawg.io/")) {
            TextButton(onClick = { uriHandler.openUri("https://rawg.io") }) {
                Text("Game image provided by RAWG")
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            SubcomposeAsyncImage(
                model = request.imageUrl,
                contentDescription = "Image for ${request.gameName} request",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(220.dp),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                },
                error = {
                    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("Could not load this image. Check the image link.")
                    }
                }
            )
        }
    }
}
