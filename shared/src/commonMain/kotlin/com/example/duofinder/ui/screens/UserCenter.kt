package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.models.User

/** Opens the requested account tab, showing profile setup first when no profile has been saved. */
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
    onOpenProfile: (User, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember(initialTab) { mutableStateOf(initialTab) }
    var settingsPage by remember { mutableStateOf(SettingsPage.Menu) }
    if (currentProfile == null) {
        CreateProfileScreen(onProfileCreated = onProfileUpdated, saving = saving, modifier = modifier)
        return
    }
    Column(modifier.fillMaxSize()) {
        if (selectedTabIndex == 0 || selectedTabIndex == 3) {
            PrimaryTabRow(selectedTabIndex = if (selectedTabIndex == 0) 0 else 1) {
                Tab(selected = selectedTabIndex == 0, onClick = { selectedTabIndex = 0 }, text = { Text("Profile") })
                Tab(selected = selectedTabIndex == 3, onClick = { selectedTabIndex = 3 }, text = { Text("Settings") })
            }
        }
        when (selectedTabIndex) {
            0 -> ProfileDisplayScreen(
                currentProfile,
                onEditNavigate = {
                    settingsPage = SettingsPage.EditProfile
                    selectedTabIndex = 3
                },
                onAddFriend = onAddFriend,
                onFriendClick = { onOpenProfile(it, 0) }
            )
            1 -> {
                friendsError?.let {
                    Text(it)
                    Button(onClick = onRetryFriends, enabled = !saving) { Text("Retry friends") }
                }
                FriendsScreen(
                    currentProfile,
                    onRemoveFriend = onRemoveFriend,
                    onBlockFriend = onBlockFriend,
                    onAddFriend = onAddFriend,
                    busy = saving,
                    onFriendClick = { friend -> onOpenProfile(friend, 1) }
                )
            }
            2 -> GroupsScreen(currentProfile.userId, currentProfile.friends, onOpenGroup = onOpenGroup)
            3 -> SettingsScreen(
                page = settingsPage,
                onPageChange = { settingsPage = it },
                editProfileContent = {
                    EditProfileScreen(
                        currentProfile,
                        // Keep the draft available for retry if the backend rejects a save.
                        onSaveProfile = onProfileUpdated,
                        saving = saving
                    )
                }
            )
        }
    }
}
