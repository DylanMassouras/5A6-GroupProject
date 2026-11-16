package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.models.User

@Composable
fun UserCenter(currentProfile: UserProfileData?, onProfileUpdated: (UserProfileData) -> Unit,
               onRemoveFriend: (User) -> Unit, saving: Boolean = false,
               onAddFriend: () -> Unit = {}, friendsError: String? = null, onRetryFriends: () -> Unit = {}, modifier: Modifier = Modifier) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    var settingsPage by remember { mutableStateOf(SettingsPage.Menu) }
    if (currentProfile == null) {
        CreateProfileScreen(onProfileCreated = onProfileUpdated, saving = saving, modifier = modifier)
        return
    }
    val tabs = listOf("Profile", "Friends", "Groups", "Settings")
    Column(modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTabIndex == index, onClick = { selectedTabIndex = index }, text = { Text(title) })
            }
        }
        when (selectedTabIndex) {
            0 -> ProfileDisplayScreen(
                currentProfile,
                onEditNavigate = { settingsPage = SettingsPage.EditProfile; selectedTabIndex = 3 },
                onAddFriend = onAddFriend
            )
            1 -> {
                friendsError?.let {
                    Text(it)
                    Button(onClick = onRetryFriends, enabled = !saving) { Text("Retry friends") }
                }
                FriendsScreen(currentProfile, onRemoveFriend = onRemoveFriend, onAddFriend = onAddFriend, busy = saving)
            }
            2 -> GroupsScreen(currentProfile.userId, currentProfile.friends, onReturn = { selectedTabIndex = 0 })
            3 -> SettingsScreen(
                page = settingsPage,
                onPageChange = { settingsPage = it },
                onReturn = { selectedTabIndex = 0 },
                editProfileContent = {
                    EditProfileScreen(
                        currentProfile,
                        onSaveProfile = { onProfileUpdated(it); settingsPage = SettingsPage.Menu },
                        saving = saving
                    )
                }
            )
        }
    }
}
