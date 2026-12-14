package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.ProfileImageRender
import com.example.duofinder.ui.components.LocalPresence
import com.example.duofinder.ui.components.PresenceAvatar

/** Shows friends with presence indicators derived from the active presence subscription. */
@Composable
fun FriendsScreen(
    currentProfile: UserProfileData,
    onRemoveFriend: (User) -> Unit,
    onBlockFriend: (User) -> Unit = {},
    onAddFriend: () -> Unit = {},
    onFriendClick: ((User) -> Unit)? = null,
    busy: Boolean = false,
    modifier: Modifier = Modifier
) {
    val userFriends = currentProfile.friends
    Column(modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Friends (${userFriends.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            FilledTonalIconButton(
                onClick = onAddFriend,
                modifier = Modifier.size(36.dp)
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (userFriends.isEmpty()) {
            com.example.duofinder.ui.components.EmptyPanel("Friends", "Find your first teammate",
                "Tap + to search for players and send a friend request.")
        }

        userFriends.forEach { friend ->
            Card(
                onClick = { onFriendClick?.invoke(friend) },
                enabled = onFriendClick != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val presence = friend.id?.let { LocalPresence.current[it] }
                    PresenceAvatar(friend.userName, friend.avatarUrl, 44.dp, online = presence != null)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = friend.userName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(presence?.activity ?: if (presence != null) "Online" else "Offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (presence != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
