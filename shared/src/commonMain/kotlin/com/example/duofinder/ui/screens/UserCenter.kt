package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.models.User

@Composable
fun UserCenter(
    currentProfile: UserProfileData?,
    initialTab: Int = 0,
    onProfileUpdated: (UserProfileData) -> Unit,
    onRemoveFriend: (User) -> Unit,
    onBlockFriend: (User) -> Unit = {},
    saving: Boolean = false,
    onAddFriend: () -> Unit = {},
    friendsError: String? = null,
    onRetryFriends: () -> Unit = {},
    onOpenGroup: (SavedGroup) -> Unit = {},
    onOpenChat: (SavedGroup) -> Unit = {},
    onOpenProfile: (User, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember(initialTab) { mutableStateOf(initialTab) }
    var settingsPage by remember { mutableStateOf(SettingsPage.Menu) }
    if (currentProfile == null) {
        CreateProfileScreen(onProfileCreated = onProfileUpdated, saving = saving, modifier = modifier)
        return
    }
    val tabs = listOf("Profile", "Friends", "Groups", "Chats", "Settings")
    Column(modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTabIndex == index, onClick = { selectedTabIndex = index }, text = { Text(title) })
            }
        }
        when (selectedTabIndex) {
            0 -> ProfileDisplayScreen(
                currentProfile,
                onEditNavigate = { settingsPage = SettingsPage.EditProfile; selectedTabIndex = 4},
                onAddFriend = onAddFriend,
                onFriendClick = { onOpenProfile(it, 0) }
            )
            1 -> {
                friendsError?.let {
                    Text(it)
                    Button(onClick = onRetryFriends, enabled = !saving) { Text("Retry friends") }
                }
                FriendsScreen(currentProfile, onRemoveFriend = onRemoveFriend, onBlockFriend = onBlockFriend, onAddFriend = onAddFriend, busy = saving, onFriendClick = { onOpenProfile(it, 1) })
            }
            2 -> GroupsScreen(currentProfile.userId, currentProfile.friends, onOpenGroup = onOpenGroup)
            3 -> ChatsScreen(currentProfile.userId, onOpenChat = onOpenChat)
            4 -> SettingsScreen(
                page = settingsPage,
                onPageChange = { settingsPage = it },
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
