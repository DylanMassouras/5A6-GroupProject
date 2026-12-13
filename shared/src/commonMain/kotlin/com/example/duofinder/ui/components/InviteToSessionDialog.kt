package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import kotlinx.coroutines.launch

/** Lets the host send a game invite to one friend, or to a whole saved group with one tap. */
@Composable
fun InviteToSessionDialog(
    sessionId: String,
    currentUserId: String,
    friends: List<User>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var groups by remember { mutableStateOf<List<SavedGroup>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        AppModule.groupRepository.listGroups().onSuccess { groups = it.filter { g -> g.ownerId == currentUserId } }
    }

    fun send(userIds: List<String>) {
        if (busy || userIds.isEmpty()) return
        busy = true
        message = null
        scope.launch {
            AppModule.sessionTeamRepository.invite(sessionId, userIds)
                .onSuccess { count ->
                    message = if (count == 0) "Nobody new to invite (already in the lobby or not a friend)."
                    else "Invited $count player${if (count == 1) "" else "s"}."
                }
                .onFailure { message = "Could not send invites. Try again." }
            busy = false
        }
    }

    fun inviteGroup(group: SavedGroup) {
        if (busy) return
        scope.launch {
            val members = AppModule.groupRepository.listMembers(group.id).getOrNull()
            if (members == null) message = "Could not load that group."
            else send((members.map { it.userId } + group.ownerId).filter { it != currentUserId })
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Invite to lobby") },
        text = {
            Column(
                Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (groups.isNotEmpty()) {
                    Text("Saved groups", style = MaterialTheme.typography.titleSmall)
                    groups.forEach { group ->
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { inviteGroup(group) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Invite ${group.name}") }
                    }
                }
                Text("Friends", style = MaterialTheme.typography.titleSmall)
                if (friends.isEmpty()) Text("You have no friends to invite yet.")
                friends.forEach { friend ->
                    val id = friend.id ?: return@forEach
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { send(listOf(id)) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(friend.userName) }
                }
                message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}
