package com.example.duofinder.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.ProfileImageRender

/** Places players into capacity-based slots and delegates moderation to the lobby owner. */
@Composable
internal fun LobbyRoster(
    request: GroupRequest,
    playerIds: List<String>,
    currentUserId: String?,
    started: Boolean,
    nameOf: (String) -> String,
    onOpenProfile: (String, String) -> Unit,
    onReport: (String) -> Unit,
    onKick: (String) -> Unit
) {
    var menuFor by remember(request.id) { mutableStateOf<String?>(null) }
    val isHost = currentUserId == request.hostId
    BoxWithConstraints(Modifier.fillMaxWidth().height(300.dp)) {
        val ring = lobbyRing(request.capacity, maxWidth.value, maxHeight.value)
        val circle = ring.circleSize.dp

        ring.slots.forEachIndexed { index, slot ->
            val playerId = playerIds.getOrNull(index)
            Box(
                Modifier.align(Alignment.Center).offset(slot.x.dp, slot.y.dp).size(circle)
            ) {
                if (playerId == null) {
                    val outline = MaterialTheme.colorScheme.outline
                    Box(
                        Modifier.fillMaxSize().drawBehind {
                            drawCircle(
                                color = outline,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                                )
                            )
                        }
                    )
                } else {
                    Box(
                        Modifier.fillMaxSize().clip(CircleShape)
                            .clickable(enabled = playerId != currentUserId) { menuFor = playerId }
                    ) {
                        ProfileImageRender(
                            userName = nameOf(playerId),
                            size = circle,
                            avatarUrl = if (playerId == request.hostId) request.hostAvatarUrl
                            else request.memberAvatarUrls[playerId]
                        )
                    }
                    DropdownMenu(expanded = menuFor == playerId, onDismissRequest = { menuFor = null }) {
                        DropdownMenuItem(
                            text = { Text("View profile") },
                            onClick = {
                                menuFor = null
                                onOpenProfile(playerId, nameOf(playerId))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Report") },
                            onClick = {
                                menuFor = null
                                onReport(playerId)
                            }
                        )
                        if (isHost && playerId != request.hostId) {
                            DropdownMenuItem(
                                text = { Text("Kick from session", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    menuFor = null
                                    onKick(playerId)
                                }
                            )
                        }
                    }
                }
            }
        }

        if (!request.isFull && !started) {
            Text(
                if (request.proceedAnyway) "Going ahead" else "Waiting…",
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
