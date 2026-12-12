package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.DetailRow
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.ui.components.UserFriendListDisplay
import com.example.duofinder.ui.components.UserInterestsDisplay
import com.example.duofinder.viewmodels.OtherProfileViewModel

/** Read-only profile of another user, including their friend list. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OtherProfileScreen(
    userId: String,
    onOpenProfile: (User) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val model = viewModel(key = "other-profile-$userId") {
        OtherProfileViewModel(userId, AppModule.profileRepository, AppModule.publicFriendsRepository)
    }
    val state by model.state.collectAsState()
    val profile = state.profile

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (state.loading) CircularProgressIndicator()
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = model::refresh) { Text("Retry") }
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
                        SuggestionChip(onClick = {}, label = { Text("MBTI: ${profile.mbti}") })
                    }
                }
            }

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserInterestsDisplay(interests = profile.interests)
                    HorizontalDivider()
                    DetailRow("Platform", profile.platform)
                    DetailRow("Skill level", profile.skillLevel)
                    DetailRow("Play preferences", profile.playStyle)
                }
            }

            UserFriendListDisplay(
                friends = state.friends,
                showAddButton = false,
                onFriendClick = onOpenProfile
            )
        }
    }
}
