package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.duofinder.data.UserProfileData

@Composable
fun UserCenter(
    currentProfile: UserProfileData,
    onProfileUpdated: (UserProfileData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    var activeProfile by remember { mutableStateOf(currentProfile) }

    val tabs = listOf("Profile", "Friends", "Edit", "About")

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTabIndex) {
            0 -> ProfileDisplayScreen(
                userProfile = activeProfile,
                onEditNavigate = { selectedTabIndex = 2 }
            )
            1 -> FriendsScreen(
                currentProfile = activeProfile,
                onSaveProfile = { updated ->
                    activeProfile = updated
                    onProfileUpdated(updated)
                })

            2 -> EditProfileScreen(
                currentProfile = activeProfile,
                onSaveProfile = { updated ->
                    activeProfile = updated
                    onProfileUpdated(updated)
                    selectedTabIndex = 0
                }
            )
            3 -> AboutUsScreen()
        }
    }
}