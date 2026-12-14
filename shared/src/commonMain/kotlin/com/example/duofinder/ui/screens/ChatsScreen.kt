package com.example.duofinder.ui.screens

import com.example.duofinder.ui.components.EmptyPanel
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.ui.components.DuoIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.remember
import com.example.duofinder.viewmodels.GroupsViewModel
import kotlinx.coroutines.delay

/** Every group chat the user owns or was added to, including session lobby chats. */
@Composable
fun ChatsScreen(
    currentUserId: String?,
    modifier: Modifier = Modifier,
    friends: List<User> = emptyList(),
    onOpenChat: (SavedGroup) -> Unit = {}
) {
    val model = viewModel(key = "chats-$currentUserId") {
        GroupsViewModel(AppModule.groupRepository, AppModule.profileRepository, currentUserId)
    }
    val state by model.state.collectAsState()
    var creating by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }

    // Pick up chats the user is added to (for example when a host opens a lobby chat).
    LaunchedEffect(model) {
        while (true) {
            delay(10_000)
            model.refresh()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Group chats (${state.groups.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            FilledTonalIconButton(onClick = { creating = !creating }, modifier = Modifier.size(36.dp)) {
                Text(if (creating) "-" else "+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        if (creating) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 100) name = it },
                        label = { Text("Chat name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val invitable = friends.filter { it.id != null }
                    if (invitable.isEmpty()) {
                        Text("Add friends to invite them to this chat.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Add friends (${selected.size})", style = MaterialTheme.typography.labelLarge)
                        invitable.forEach { friend ->
                            val id = friend.id ?: return@forEach
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = id in selected,
                                    onCheckedChange = { selected = if (it) selected + id else selected - id }
                                )
                                Text(friend.userName)
                            }
                        }
                    }
                    Button(
                        enabled = name.isNotBlank() && !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            model.createWithMembers(name, selected) {
                                name = ""
                                selected = emptySet()
                                creating = false
                            }
                        }
                    ) { Text(if (state.busy) "Creating..." else "Create chat") }
                }
            }
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = model::refresh) { Text("Retry") }
        }
        if (state.loading && state.groups.isEmpty()) CircularProgressIndicator()
        if (!state.loading && state.groups.isEmpty() && state.error == null) {
            EmptyPanel("Chats", "No chats yet", "Tap + to start a group chat with friends.")
        }

        state.groups.forEach { group ->
            val memberCount = (state.members[group.id]?.size ?: 0) + 1
            val owner = if (group.ownerId == currentUserId) "You" else state.ownerNames[group.ownerId] ?: "A player"
            Card(onClick = { onOpenChat(group) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileImageRender(group.name, size = 44.dp)
                    Column(Modifier.weight(1f)) {
                        Text(group.name, style = MaterialTheme.typography.titleMedium)
                        val count = if (memberCount == 1) "1 member" else "$memberCount members"
                        Text("$owner · $count", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DuoIcon("Next")
                }
            }
        }
    }
}
