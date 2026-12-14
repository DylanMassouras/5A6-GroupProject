package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Coordinates the lobby countdown, chat and roster. Host actions run one at a time so a
 * second tap cannot submit a duplicate operation.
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
                    val detail = e.message
                    error = if (detail.isNullOrBlank()) {
                        failure
                    } else {
                        "$failure ($detail)"
                    }
                }
            } finally {
                busy = false
            }
        }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        LobbyHeader(request, now, started, chatEnabled = !busy && (isHost || request.chatGroupId != null)) {
            if (busy) return@LobbyHeader
            if (!isHost) {
                request.chatGroupId?.let { onOpenChat(it, "${request.gameName} lobby") }
                return@LobbyHeader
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
        LobbyRoster(
            request, playerIds, currentUserId, started, ::nameOf, onOpenProfile,
            onReport = { reportTarget = it },
            onKick = { kickTarget = it }
        )
        LobbyActions(
            request, started, currentUserId, busy, error, notice,
            onProceed = { proceed ->
                run("Could not update the lobby.") { provider.setProceed(request.id, proceed) }
            },
            onInvite = { inviting = true },
            onSaveTeam = {
                teamName = "${request.gameName} team"
                savingTeam = true
            },
            onLeave = { confirmLeave = true }
        )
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
