package com.example.duofinder.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.duofinder.ui.components.DuoPanel
import com.example.duofinder.ui.components.InfoBadge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.models.MinPlayersToProceed
import com.example.duofinder.ui.components.ProfileImageRender
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock

/**
 * The host's view of their lobby: one circle per slot (sized from the capacity), a countdown to
 * the start, a button to the lobby chat, and a menu on each player to view or remove them.
 */
@Composable
fun LobbyScreen(
    request: GroupRequest,
    currentUserId: String?,
    onOpenProfile: (userId: String, name: String) -> Unit,
    onOpenChat: (groupId: String, name: String) -> Unit,
    onLeft: () -> Unit = {},
    friends: List<com.example.duofinder.models.User> = emptyList(),
    modifier: Modifier = Modifier
) {
    val provider = LocalRequestProvider.current
    val scope = rememberCoroutineScope()
    val isHost = currentUserId == request.hostId

    val now by produceState(Clock.System.now().toEpochMilliseconds(), request.id) {
        while (true) {
            value = Clock.System.now().toEpochMilliseconds()
            delay(1_000)
        }
    }
    val started = request.isExpired(now)

    var menuFor by remember(request.id) { mutableStateOf<String?>(null) }
    var inviting by remember(request.id) { mutableStateOf(false) }
    var savingTeam by remember(request.id) { mutableStateOf(false) }
    var teamName by remember(request.id) { mutableStateOf("") }
    var notice by remember(request.id) { mutableStateOf<String?>(null) }
    var reportTarget by remember(request.id) { mutableStateOf<String?>(null) }
    var kickTarget by remember(request.id) { mutableStateOf<String?>(null) }
    var confirmLeave by remember(request.id) { mutableStateOf(false) }
    var busy by remember(request.id) { mutableStateOf(false) }
    var error by remember(request.id) { mutableStateOf<String?>(null) }

    val playerIds = listOf(request.hostId) + request.memberIds.filter { it != request.hostId }.distinct()
    fun nameOf(id: String) =
        if (id == request.hostId) request.playerName else request.memberNames[id] ?: "Player"

    fun run(failure: String, call: suspend () -> Result<Unit>) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            try {
                val result = call()
                result.exceptionOrNull()?.let { e ->
                    error = e.message?.takeIf { it.isNotBlank() }?.let { "$failure ($it)" } ?: failure
                }
            } finally {
                busy = false
            }
        }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(request.gameName, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Text(request.platform, style = MaterialTheme.typography.bodySmall)
            }
            request.sessionStartTime?.let { start ->
                Column(horizontalAlignment = Alignment.End) {
                    Text("Starts in", style = MaterialTheme.typography.labelSmall)
                    Text(
                        if (started) "Started" else formatCountdown(start - now),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(formatLocalStart(start, now), style = MaterialTheme.typography.labelSmall)
                }
            }
            FilledTonalButton(
                enabled = !busy && (isHost || request.chatGroupId != null),
                onClick = {
                    if (busy) return@FilledTonalButton
                    if (!isHost) {
                        request.chatGroupId?.let { onOpenChat(it, "${request.gameName} lobby") }
                        return@FilledTonalButton
                    }
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            provider.ensureChat(request.id)
                                .onSuccess { onOpenChat(it, "${request.gameName} lobby") }
                                .onFailure { error = "Could not open the lobby chat." }
                        } finally {
                            busy = false
                        }
                    }
                }
            ) { Text("Chat") }
        }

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
                                    reportTarget = playerId
                                }
                            )
                            if (isHost && playerId != request.hostId) {
                                DropdownMenuItem(
                                    text = { Text("Kick from session", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        menuFor = null
                                        kickTarget = playerId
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

        DuoPanel {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoBadge("${request.playerCount} / ${request.capacity} players")
                InfoBadge(when {
                    started -> "Started"
                    request.isFull -> "Full"
                    else -> "Open"
                })
            }
            val goingAhead = request.proceedAnyway && request.playerCount > MinPlayersToProceed
            if (isHost && !started) {
                when {
                    goingAhead -> {
                        Text(
                            "Going ahead with ${request.playerCount} players if the lobby doesn't fill.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                run("Could not update the lobby.") { provider.setProceed(request.id, false) }
                            }
                        ) { Text("Don't go ahead") }
                    }
                    request.canProceedUnfilled -> Button(
                        enabled = !busy,
                        onClick = {
                            run("Could not update the lobby.") { provider.setProceed(request.id, true) }
                        }
                    ) { Text("Go ahead without a full lobby") }
                    !request.isFull -> Text(
                        "You need more than $MinPlayersToProceed players, including you, to go ahead without a full lobby.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            notice?.let { Text(it, style = MaterialTheme.typography.bodySmall) }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isHost && !started) {
                    OutlinedButton(enabled = !busy, onClick = { inviting = true }) { Text("Invite") }
                }
                if (currentUserId != null) {
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { teamName = "${request.gameName} team"; savingTeam = true }
                    ) { Text("Save team") }
                }
            }

            OutlinedButton(enabled = !busy, onClick = { confirmLeave = true }) {
                Text(if (isHost) "Close lobby" else "Leave lobby", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(if (isHost) "Close this lobby?" else "Leave this lobby?") },
            text = {
                Text(
                    if (isHost) "Leaving as the host removes every player and closes the lobby."
                    else "You can send a new request to join if the session is still open."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    run(if (isHost) "Could not close the lobby." else "Could not leave the lobby.") {
                        val result = if (isHost) provider.closeLobby(request.id) else provider.leaveSession(request.id)
                        result.onSuccess { onLeft() }
                    }
                }) { Text(if (isHost) "Close lobby" else "Leave", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Cancel") } }
        )
    }

    if (inviting && currentUserId != null) {
        com.example.duofinder.ui.components.InviteToSessionDialog(
            sessionId = request.id,
            currentUserId = currentUserId,
            friends = friends.filter { it.id != null && it.id !in playerIds },
            onDismiss = { inviting = false }
        )
    }

    if (savingTeam) {
        AlertDialog(
            onDismissRequest = { savingTeam = false },
            title = { Text("Save team") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = teamName,
                    onValueChange = { if (it.length <= 100) teamName = it },
                    label = { Text("Group name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(enabled = teamName.isNotBlank() && !busy, onClick = {
                    savingTeam = false
                    notice = null
                    run("Could not save the team.") {
                        com.example.duofinder.di.AppModule.sessionTeamRepository.saveTeam(request.id, teamName)
                            .onSuccess { notice = "Team saved to your Groups tab." }
                            .map { }
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { savingTeam = false }) { Text("Cancel") } }
        )
    }

    reportTarget?.let { target ->
        com.example.duofinder.ui.components.ReportUserDialog(
            userId = target,
            userName = nameOf(target),
            onDismiss = { reportTarget = null }
        )
    }

    kickTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { kickTarget = null },
            title = { Text("Remove ${nameOf(target)}?") },
            text = { Text("They can send a new request to join this session.") },
            confirmButton = {
                TextButton(onClick = {
                    kickTarget = null
                    run("Could not remove this player.") { provider.kickMember(request.id, target) }
                }) { Text("Kick", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { kickTarget = null }) { Text("Cancel") } }
        )
    }
}
