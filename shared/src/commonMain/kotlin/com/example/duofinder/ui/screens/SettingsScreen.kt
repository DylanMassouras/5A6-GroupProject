package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.ui.components.SettingsEntry

// Settings page navigation options
enum class SettingsPage { Menu, EditProfile, BlockedUsers, About }

@Composable
fun SettingsScreen(
    page: SettingsPage,
    onPageChange: (SettingsPage) -> Unit,
    editProfileContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (page != SettingsPage.Menu) {
            TextButton(onClick = { onPageChange(SettingsPage.Menu) }) { Text("< Back to settings") }
        }
        when (page) {
            SettingsPage.Menu -> {
                Text("Settings", style = MaterialTheme.typography.titleLarge)
                SettingsEntry("Edit profile") {
                    onPageChange(SettingsPage.EditProfile)
                }
                SettingsEntry("Blocked users") { onPageChange(SettingsPage.BlockedUsers) }
                SettingsEntry("About us") { onPageChange(SettingsPage.About) }
                val hidden by com.example.duofinder.data.presence.PresenceSettings.appearOffline.collectAsState()
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Appear offline")
                        Text("Friends won't see when you're online.", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = hidden,
                        onCheckedChange = { com.example.duofinder.data.presence.PresenceSettings.appearOffline.value = it }
                    )
                }
            }
            SettingsPage.EditProfile -> editProfileContent()
            SettingsPage.BlockedUsers -> BlockedUsersScreen()
            SettingsPage.About -> AboutUsScreen()
        }
    }
}


