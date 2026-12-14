package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import com.example.duofinder.ui.components.DuoPanel
import com.example.duofinder.ui.components.InfoBadge
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.DetailRow
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.ui.components.UserFriendListDisplay
import com.example.duofinder.ui.components.UserInterestsDisplay

/** Shows the signed-in player's saved preferences, favourite games and friends. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDisplayScreen(
    userProfile: UserProfileData,
    onEditNavigate: () -> Unit = {},
    onAddFriend: () -> Unit = {},
    onFriendClick: ((User) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DuoPanel {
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
                        if (userProfile.platform.isNotBlank()) InfoBadge(userProfile.platform)
                        if (userProfile.skillLevel.isNotBlank()) InfoBadge(userProfile.skillLevel)
                        if (userProfile.mbti.isNotBlank()) InfoBadge(userProfile.mbti)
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
                userProfile.introduction?.takeIf { it.isNotBlank() }?.let { Text(it) }
                UserInterestsDisplay(interests = userProfile.interests)
                HorizontalDivider()
                if (userProfile.additionalPlatforms.isNotEmpty()) {
                    DetailRow("Other platforms", userProfile.additionalPlatforms.joinToString())
                }
                DetailRow("Play preferences", userProfile.playStyle)
            }
            Button(
                onClick = onEditNavigate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit profile")
            }
        }

        UserFriendListDisplay(friends = userProfile.friends, onAddFriendClick = onAddFriend, onFriendClick = onFriendClick)


    }
}
