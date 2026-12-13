package com.example.duofinder.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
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
import com.example.duofinder.viewmodels.GroupsViewModel
import kotlinx.coroutines.delay

/** Every group chat the user owns or was added to, including session lobby chats. */
@Composable
fun ChatsScreen(
    currentUserId: String?,
    modifier: Modifier = Modifier,
    onOpenChat: (SavedGroup) -> Unit = {}
) {
    val model = viewModel(key = "chats-$currentUserId") {
        GroupsViewModel(AppModule.groupRepository, AppModule.profileRepository, currentUserId)
    }
    val state by model.state.collectAsState()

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
        Text("Group chats (${state.groups.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = model::refresh) { Text("Retry") }
        }
        if (state.loading && state.groups.isEmpty()) CircularProgressIndicator()
        if (!state.loading && state.groups.isEmpty() && state.error == null) {
            Text("You are not in any group chats yet.", color = MaterialTheme.colorScheme.outline)
        }

        state.groups.forEach { group ->
            val memberCount = (state.members[group.id]?.size ?: 0) + 1
            val owner = if (group.ownerId == currentUserId) "You" else state.ownerNames[group.ownerId] ?: "A player"
            Card(Modifier.fillMaxWidth().clickable { onOpenChat(group) }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Owner: $owner · $memberCount members",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
