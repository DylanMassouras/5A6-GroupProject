package com.example.duofinder.ui.screens

import androidx.compose.runtime.Composable
import com.example.duofinder.models.User
import com.example.duofinder.ui.components.ComingSoonScreen

enum class SettingsPage { Menu, EditProfile }

@Composable
fun NotificationsScreen(
    currentUserId: String?,
    onFriendsChanged: () -> Unit,
    onReturn: () -> Unit
) {
    ComingSoonScreen(onReturn)
}

@Composable
fun GroupsScreen(currentUserId: String?, friends: List<User>, onReturn: () -> Unit) {
    ComingSoonScreen(onReturn)
}

@Composable
fun SettingsScreen(
    page: SettingsPage,
    onPageChange: (SettingsPage) -> Unit,
    editProfileContent: @Composable () -> Unit,
    onReturn: () -> Unit
) {
    ComingSoonScreen(onReturn)
}
