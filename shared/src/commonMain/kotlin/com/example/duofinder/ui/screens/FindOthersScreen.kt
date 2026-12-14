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
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.ui.components.PlayerCard
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.viewmodels.FindOthersViewModel
import com.example.duofinder.viewmodels.FriendStatus
import com.example.duofinder.viewmodels.PlayerEntry

/** Filters player search results and forwards friendship changes to the account screen. */
@Composable
fun FindOthersScreen(
    currentUserId: String?,
    onFriendsChanged: () -> Unit = {},
    onOpenProfile: (Profile) -> Unit = {},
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
            com.example.duofinder.ui.components.EmptyPanel("Friends", "No players found", "Try a different username or game.")
        }
        LazyColumn(Modifier.fillMaxWidth()) {
            items(visible, key = { it.profile.id }) { entry ->
                PlayerCard(entry, busy = state.busyUserId != null, model = model, onOpen = { onOpenProfile(entry.profile) })
            }
        }
    }
}
