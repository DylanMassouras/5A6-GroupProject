package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.viewmodels.FindOthersViewModel
import com.example.duofinder.viewmodels.FriendStatus
import com.example.duofinder.viewmodels.PlayerEntry

@Composable
fun FindOthersScreen(
    currentUserId: String?,
    onFriendsChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (currentUserId == null) {
        Text("Log in to find other players.", modifier.padding(16.dp))
        return
    }
    val model = viewModel(key = "find-others-$currentUserId") {
        FindOthersViewModel(
            AppModule.profileRepository, AppModule.friendshipRepository, AppModule.blockRepository,
            currentUserId, onFriendsChanged
        )
    }
    val state by model.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    val visible = state.players.filter {
        query.isBlank() || it.profile.username.contains(query.trim(), ignoreCase = true) ||
            it.profile.favouriteGames.any { game -> game.contains(query.trim(), ignoreCase = true) }
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Find Others", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search by username or game") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Players (${visible.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = model::refresh) { Text("Retry") }
        }
        if (state.loading && state.players.isEmpty()) CircularProgressIndicator()
        if (!state.loading && visible.isEmpty() && state.error == null) {
            Text("No players found.", color = MaterialTheme.colorScheme.outline)
        }
        LazyColumn(Modifier.fillMaxWidth()) {
            items(visible, key = { it.profile.id }) { entry ->
                PlayerCard(entry, busy = state.busyUserId != null, model = model)
            }
        }
    }
}

@Composable
private fun PlayerCard(entry: PlayerEntry, busy: Boolean, model: FindOthersViewModel) {
    val profile = entry.profile
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileImageRender(userName = profile.username, size = 44.dp, avatarUrl = profile.avatarUrl)
            Column(Modifier.weight(1f)) {
                Text(profile.username, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                val details = listOfNotNull(
                    profile.platforms.firstOrNull(),
                    profile.skillLevel,
                    profile.favouriteGames.take(2).joinToString().ifBlank { null }
                ).joinToString(" | ")
                if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                when (entry.status) {
                    FriendStatus.None -> Button(onClick = { model.sendRequest(entry) }, enabled = !busy) { Text("Add friend") }
                    FriendStatus.RequestSent -> {
                        OutlinedButton(onClick = { model.cancelRequest(entry) }, enabled = !busy) { Text("Cancel request") }
                    }
                    FriendStatus.RequestReceived -> Row {
                        Button(onClick = { model.respond(entry, true) }, enabled = !busy) { Text("Accept") }
                        TextButton(onClick = { model.respond(entry, false) }, enabled = !busy) { Text("Decline") }
                    }
                    FriendStatus.Friends -> OutlinedButton(onClick = { model.removeFriend(entry) }, enabled = !busy) { Text("Remove friend") }
                    FriendStatus.Blocked -> {
                        Text("Blocked", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = { model.unblock(entry) }, enabled = !busy) { Text("Unblock") }
                    }
                }
                if (entry.status != FriendStatus.Blocked) {
                    TextButton(onClick = { model.block(entry) }, enabled = !busy) { Text("Block") }
                }
            }
        }
    }
}
