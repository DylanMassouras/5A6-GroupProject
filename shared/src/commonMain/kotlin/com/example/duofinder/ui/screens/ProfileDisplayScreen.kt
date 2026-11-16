package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.ui.components.ProfileHeaderRender
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.ui.components.UserFriendListDisplay
import com.example.duofinder.ui.components.UserInterestsDisplay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDisplayScreen(
    userProfile: UserProfileData,
    onEditNavigate: () -> Unit = {},
    onAddFriend: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileHeaderRender(userName = userProfile.username)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileImageRender(userName = userProfile.username, size = 80.dp, avatarUrl = userProfile.avatarUrl)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = userProfile.username,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        SuggestionChip(onClick = {},
                            label = { Text("MBTI: ${userProfile.mbti}") })
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserInterestsDisplay(interests = userProfile.interests)
                HorizontalDivider()
                DetailRow("Platform", userProfile.platform)
                DetailRow("Skill level", userProfile.skillLevel)
                DetailRow("Play preferences", userProfile.playStyle)
            }
            Button(
                onClick = onEditNavigate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Profile Details")
            }
        }

        UserFriendListDisplay(friends = userProfile.friends, onAddFriendClick = onAddFriend)


    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "Not set" }, fontWeight = FontWeight.Medium)
    }
}
