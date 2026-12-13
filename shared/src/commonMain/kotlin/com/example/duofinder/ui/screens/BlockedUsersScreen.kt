package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.di.AppModule
import com.example.duofinder.ui.components.ProfileImageRender
import kotlinx.coroutines.launch

/** Lists the players the signed-in user has blocked, with a button to unblock each. */
@Composable
fun BlockedUsersScreen(modifier: Modifier = Modifier) {
    val blocks = AppModule.blockRepository
    val scope = rememberCoroutineScope()
    var blocked by remember { mutableStateOf<List<Profile>?>(null) }
    var busyId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun load() {
        val ids = blocks.listBlockedUserIds().getOrElse {
            error = "Could not load blocked users."
            return
        }
        blocked = if (ids.isEmpty()) emptyList()
        else AppModule.profileRepository.findProfiles(ids).getOrElse {
            error = "Could not load blocked users."
            return
        }.sortedBy { it.username.lowercase() }
    }

    LaunchedEffect(Unit) { load() }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Blocked users", style = MaterialTheme.typography.titleLarge)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val list = blocked
        when {
            list == null -> if (error == null) Text("Loading…")
            list.isEmpty() -> Text("You haven't blocked anyone.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { profile ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfileImageRender(userName = profile.username, size = 40.dp, avatarUrl = profile.avatarUrl)
                        Text(profile.username, Modifier.weight(1f))
                        OutlinedButton(
                            enabled = busyId == null,
                            onClick = {
                                busyId = profile.id
                                error = null
                                scope.launch {
                                    try {
                                        blocks.unblockUser(profile.id)
                                            .onSuccess { load() }
                                            .onFailure { error = "Could not unblock ${profile.username}." }
                                    } finally {
                                        busyId = null
                                    }
                                }
                            }
                        ) { Text("Unblock") }
                    }
                }
            }
        }
    }
}
