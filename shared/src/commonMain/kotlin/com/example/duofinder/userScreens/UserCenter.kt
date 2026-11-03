package com.example.duofinder.userScreens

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
import com.example.duofinder.navigation.UserProfileData

@Composable
fun UserCenter(
    currentProfile: UserProfileData,
    onProfileUpdated: (UserProfileData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    var activeProfile by remember { mutableStateOf(currentProfile) }

    val tabs = listOf("Profile", "Create", "Edit", "About")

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
            1 -> CreateProfileScreen(
                onProfileCreated = { newProfile ->
                    activeProfile = newProfile
                    onProfileUpdated(newProfile)
                    selectedTabIndex = 0
                }
            )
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