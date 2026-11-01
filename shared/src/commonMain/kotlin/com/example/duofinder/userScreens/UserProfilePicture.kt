package com.example.duofinder.userScreens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * Renders the circular profile picture.
 * If [imageUrl] is provided and Coil/network loading is configured, it displays that.
 * Otherwise, it falls back to the default bunny drawable.
 */
@Composable
fun ProfileImage(
    userName: String = "",
    modifier: Modifier = Modifier
) {
    val imageModifier =
        modifier.size(100.dp).clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)


    Box(
            modifier = imageModifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (userName.isNotBlank()) userName.take(2).uppercase() else "PFP",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

}