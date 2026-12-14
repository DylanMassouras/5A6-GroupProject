package com.example.duofinder.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.duofinder.ui.components.DuoIcon
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.models.MinPlayersToProceed
import com.example.duofinder.ui.components.ProfileImageRender
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock

/** A scrollable lobby with a compact roster and separate host controls. */
@Composable
fun LobbyScreen(
    request: GroupRequest,
    currentUserId: String?,
    onOpenProfile: (userId: String, name: String) -> Unit,
    onOpenChat: (groupId: String, name: String) -> Unit,
    onReviewRequests: () -> Unit,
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
    var editing by remember(request.id, currentUserId, started) { mutableStateOf(false) }
    var edited by remember(request.id) { mutableStateOf(false) }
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
                if (result.isFailure) error = failure
            } finally {
                busy = false
            }
        }
    }

    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val spots = (request.capacity - playerIds.size).coerceAtLeast(0)
    val status = when {
        started -> "Started"
        request.isFull -> "Full"
        request.proceedAnyway -> "Going ahead"
        spots == 1 -> "1 spot open"
        else -> "$spots spots open"
    }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 740.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(request.gameName, style = type.headlineSmall)
                        Text(request.platform, style = type.bodyLarge, color = colors.onSurfaceVariant)
                    }
                    if (isHost && !started) {
                        FilledTonalButton(enabled = !busy, onClick = {
                            edited = false
                            error = null
                            editing = true
                        }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Edit lobby") }
                    }
                }
                if (request.description.isNotBlank()) Text(request.description, style = type.bodyMedium)
                if (edited) Text(if (provider.error == null) "Lobby updated." else
                    "Lobby saved. Reopen it to refresh the details.", color = colors.tertiary)
            }
            Surface(shape = MaterialTheme.shapes.large, color = colors.primaryContainer) {
                FlowRow(Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.padding(end = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (started) "Session" else "Starts in", style = type.labelLarge)
                        val start = request.sessionStartTime
                        Text(when {
                            started -> "In progress"
                            start == null -> "Unscheduled"
                            else -> formatCountdown(start - now)
                        }, style = type.headlineSmall, color = colors.primary)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(status, color = colors.tertiary, style = type.titleMedium)
                        request.sessionStartTime?.let { Text(formatLocalStart(it, now), style = type.bodyMedium) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isHost && !started && !request.isFull) {
                    FilledTonalButton(onClick = { inviting = true }, enabled = !busy,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        DuoIcon("Friends")
                        Spacer(Modifier.width(8.dp))
                        Text("Invite")
                    }
                }
                Button(
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    enabled = !busy && (isHost || request.chatGroupId != null),
                    onClick = {
                        if (busy) return@Button
                        if (!isHost) {
                            request.chatGroupId?.let { onOpenChat(it, "${request.gameName} lobby") }
                            return@Button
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
                ) { DuoIcon("Chats"); Spacer(Modifier.width(8.dp)); Text("Chat") }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Players", Modifier.weight(1f), style = type.titleLarge)
                    Text("${playerIds.size} of ${request.capacity}", style = type.labelLarge, color = colors.onSurfaceVariant)
                }
                Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = colors.surfaceContainer) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    val seat: @Composable (Int, Dp, Modifier) -> Unit = { index, diameter, position ->
                        val id = playerIds.getOrNull(index)
                        val slot = position.size(diameter).clip(CircleShape)
                        if (id == null) {
                            val invite = isHost && !started && !request.isFull && !busy
                            Box(slot.semantics {
                                contentDescription = if (invite) "Invite a player" else "Empty spot"
                            }.clickable(enabled = invite) { inviting = true }.drawBehind {
                                drawCircle(colors.outline, radius = size.minDimension / 2 - 1.dp.toPx(),
                                    style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(5.dp.toPx(), 5.dp.toPx()))))
                            })
                        } else {
                            val playerId = id
                            val host = playerId == request.hostId
                            val name = nameOf(playerId)
                            val ring = if (host) slot.border(2.dp, colors.primary, CircleShape).padding(4.dp) else slot
                            Box(ring.semantics {
                                contentDescription = if (host) "$name, host" else name
                            }.clickable(enabled = playerId != currentUserId) { menuFor = playerId }) {
                                ProfileImageRender(name, size = if (host) diameter - 8.dp else diameter,
                                    avatarUrl = if (host) request.hostAvatarUrl else request.memberAvatarUrls[playerId])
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
                    BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                        val side = minOf(maxWidth, 360.dp)
                        val count = maxOf(request.capacity, playerIds.size)
                        val ring = if (count <= 16 && side >= 192.dp) {
                            lobbyRing(count, side.value, side.value, minSize = 0f, maxSize = side.value * 0.26f)
                        } else null
                        if (ring != null && ring.circleSize >= 48f) {
                            Box(Modifier.align(Alignment.Center).size(side), contentAlignment = Alignment.Center) {
                                ring.slots.forEachIndexed { index, point ->
                                    seat(index, ring.circleSize.dp, Modifier.offset(point.x.dp, point.y.dp))
                                }
                                Text(when {
                                    started -> "Started"
                                    request.isFull -> "Full"
                                    request.proceedAnyway -> "Going ahead"
                                    else -> "Waiting..."
                                }, style = type.titleMedium, modifier = Modifier.widthIn(max = side * 0.42f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        } else {
                            // Keep every player tappable when a single ring would be too tight.
                            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                repeat(minOf(count, playerIds.size + 16)) { seat(it, 56.dp, Modifier) }
                                if (count > playerIds.size + 16) Text("+${count - playerIds.size - 16} open spots")
                            }
                        }
                    }
                    if (isHost && !started) {
                        HorizontalDivider(color = colors.outlineVariant)
                        TextButton(onClick = onReviewRequests, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                            Text("Review join requests", Modifier.weight(1f))
                            DuoIcon("Next")
                        }
                    }
                    }
                }
            }
            if (isHost && !started && !request.isFull && request.playerCount > MinPlayersToProceed) {
                OutlinedButton(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
                    run("Could not update the lobby.") { provider.setProceed(request.id, !request.proceedAnyway) }
                }) {
                    Text(if (request.proceedAnyway) "Wait for a full lobby" else "Go ahead with ${request.playerCount} players")
                }
            }
            error?.let { Text(it, color = colors.error) }
            notice?.let { Text(it, color = colors.tertiary) }
            if (currentUserId != null) {
                Text("Save the current players as a group so you can play together again.",
                    style = type.bodyMedium, color = colors.onSurfaceVariant)
                OutlinedButton(enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    onClick = { teamName = "${request.gameName} team".take(100); savingTeam = true }) {
                    DuoIcon("Groups")
                    Spacer(Modifier.width(10.dp))
                    Text("Save team")
                }
            }
            TextButton(enabled = !busy, onClick = { confirmLeave = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (isHost) "Close lobby" else "Leave lobby", color = colors.error)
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

    if (editing && isHost && !started) {
        SessionEditDialog(request = request, onDismiss = { editing = false }, onSaved = {
            editing = false
            edited = true
        })
    }

    if (savingTeam) {
        AlertDialog(
            onDismissRequest = { savingTeam = false },
            title = { Text("Save team") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This creates a new group in Groups with you and the current players, excluding blocked players. The game and platform become its description.")
                    Text("The group stays after the lobby closes. Saving does not change this lobby or copy its chat.")
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { if (it.length <= 100) teamName = it },
                        label = { Text("Group name") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = teamName.isNotBlank() && !busy, onClick = {
                    savingTeam = false
                    notice = null
                    run("Could not save the team.") {
                        com.example.duofinder.di.AppModule.sessionTeamRepository.saveTeam(request.id, teamName.trim())
                            .onSuccess { notice = "${teamName.trim()} saved in Groups." }
                            .map { }
                    }
                }) { Text("Create group") }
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
