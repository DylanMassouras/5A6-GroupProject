package com.example.duofinder.userScreens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.models.User

@Composable
fun FriendsScreen(
    currentProfile: UserProfileData,
    onSaveProfile: (UserProfileData) -> Unit,
    modifier: Modifier = Modifier,
    onAddFriendClick: () -> Unit = {}
) {
    val userFriends = remember(currentProfile.friends) {
        mutableStateListOf<User>().apply { addAll(currentProfile.friends) }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Friends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            FilledTonalIconButton(
                onClick = onAddFriendClick,
                modifier = Modifier.size(32.dp)
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        if (userFriends.isEmpty()) {
            Text(
                text = "No friends yet",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.outline
            )
        }

        userFriends.forEach { friend ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = if (friend.userName.isNotBlank()) friend.userName.take(1).uppercase() else "?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = friend.userName,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )

                Button(onClick = {
                    userFriends.remove(friend)
                    val updated = currentProfile.copy(
                        friends = userFriends
                    )
                    onSaveProfile(updated)
                }){
                    Text(
                        text = "Unfriend"
                    )
                }
            }
        }
    }
}