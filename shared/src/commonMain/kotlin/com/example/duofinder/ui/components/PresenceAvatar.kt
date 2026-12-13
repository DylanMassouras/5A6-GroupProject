package com.example.duofinder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.presence.PresenceInfo

/** Who is online right now, keyed by user id. Provided by MainLayout. */
val LocalPresence = compositionLocalOf<Map<String, PresenceInfo>> { emptyMap() }

/** Profile picture with a green dot when [online]. */
@Composable
fun PresenceAvatar(userName: String, avatarUrl: String?, size: Dp, online: Boolean) {
    Box {
        ProfileImageRender(userName = userName, size = size, avatarUrl = avatarUrl)
        if (online) {
            Box(
                Modifier.align(Alignment.BottomEnd).size(size / 3)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(2.dp)
                    .background(Color(0xFF2ECC71), CircleShape)
            )
        }
    }
}
