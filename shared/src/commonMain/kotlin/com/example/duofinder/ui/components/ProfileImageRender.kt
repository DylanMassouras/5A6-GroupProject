package com.example.duofinder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Reserves a fixed avatar size and uses the player name when no image is available. */
@Composable
fun ProfileImageRender(
    userName: String,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        val initial: @Composable () -> Unit = {
            Text(
                text = if (userName.isNotBlank()) userName.take(1).uppercase() else "?",
                style = if (size >= 56.dp) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        if (avatarUrl.isNullOrBlank()) {
            initial()
        } else {
            SubcomposeAsyncImage(
                model = avatarUrl,
                contentDescription = "$userName's profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { initial() },
                error = { initial() }
            )
        }
    }
}
