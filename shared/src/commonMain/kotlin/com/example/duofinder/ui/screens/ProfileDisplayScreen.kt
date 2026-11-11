package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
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

@Composable
fun ProfileDisplayScreen(
    userProfile: UserProfileData,
    onEditNavigate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ProfileHeaderRender(userName = userProfile.username) //could be optional

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileImageRender(userName = userProfile.username)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = userProfile.username,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(
                    onClick = {},
                    label = { Text("MBTI: ${userProfile.mbti}") },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        UserInterestsDisplay(interests = userProfile.interests)
        Spacer(modifier = Modifier.height(12.dp))
        UserFriendListDisplay(friends = userProfile.friends)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onEditNavigate,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Profile Details")
        }
    }
}





