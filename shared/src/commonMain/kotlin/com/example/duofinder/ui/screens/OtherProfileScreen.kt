package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.duofinder.ui.components.ReportUserDialog
import com.example.duofinder.viewmodels.FriendStatus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.DetailRow
import com.example.duofinder.ui.components.LocalPresence
import com.example.duofinder.ui.components.PlayerActions
import com.example.duofinder.viewmodels.FindOthersViewModel
import com.example.duofinder.viewmodels.UiState
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.ui.components.UserFriendListDisplay
import com.example.duofinder.ui.components.UserInterestsDisplay
import com.example.duofinder.viewmodels.OtherProfileViewModel

/** Read-only profile of another user, including their friend list. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OtherProfileScreen(
    userId: String,
    currentUserId: String? = null,
    onFriendsChanged: () -> Unit = {},
    onOpenProfile: (User) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val model = viewModel(key = "other-profile-$userId") {
        OtherProfileViewModel(userId, AppModule.profileRepository, AppModule.publicFriendsRepository)
    }
    val state by model.state.collectAsState()
    val content = (state as? UiState.Success)?.data
    val profile = content?.profile
    val actions = currentUserId?.let { me ->
        viewModel(key = "other-profile-actions-$me-$userId") {
            FindOthersViewModel(
                AppModule.profileRepository, AppModule.friendshipRepository, AppModule.blockRepository,
                me
            ) {
                onFriendsChanged()
                model.refresh()
            }
        }
    }
    val actionState = actions?.state?.collectAsState()?.value
    val entry = actionState?.players?.firstOrNull { it.profile.id == userId }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (val current = state) {
            UiState.Loading -> CircularProgressIndicator()
            is UiState.Error -> {
                Text(current.message, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = model::refresh) { Text("Retry") }
            }
            is UiState.Success -> Unit
        }
        if (profile != null) {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProfileImageRender(userName = profile.username, size = 80.dp, avatarUrl = profile.avatarUrl)
                    Column(Modifier.weight(1f).padding(start = 16.dp)) {
                        Text(
                            profile.username,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        com.example.duofinder.ui.components.InfoBadge(profile.mbti)
                        LocalPresence.current[userId]?.let {
                            Text("Online" + (it.activity?.let { a -> " · $a" } ?: ""), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (actions != null && entry != null) {
                        var menu by remember(userId) { mutableStateOf(false) }
                        var reporting by remember(userId) { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { menu = true }) { Text("⋮", style = MaterialTheme.typography.titleLarge) }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text(if (entry.status == FriendStatus.Blocked) "Unblock" else "Block") },
                                    onClick = {
                                        menu = false
                                        if (entry.status == FriendStatus.Blocked) actions.unblock(entry) else actions.block(entry)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Report", color = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        menu = false
                                        reporting = true
                                    }
                                )
                            }
                        }
                        if (reporting) ReportUserDialog(userId, profile.username, onDismiss = { reporting = false })
                    }
                }
            }

            if (actions != null && entry != null) {
                PlayerActions(entry, busy = actionState.busyUserId != null, model = actions)
            }
            actionState?.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profile.introduction?.takeIf { it.isNotBlank() }?.let { Text(it) }
                    UserInterestsDisplay(interests = profile.interests)
                    HorizontalDivider()
                    DetailRow("Platform", profile.platform)
                    DetailRow("Skill level", profile.skillLevel)
                    DetailRow("Microphone", if (profile.hasMicrophone) "Yes" else "No")
                    DetailRow("Play preferences", profile.playStyle)
                }
            }

            UserFriendListDisplay(
                friends = content.friends.orEmpty(),
                showAddButton = false,
                onFriendClick = onOpenProfile
            )
        }
    }
}
