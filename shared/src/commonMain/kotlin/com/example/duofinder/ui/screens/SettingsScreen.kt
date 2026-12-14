package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.duofinder.ui.components.DuoPanel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.ui.components.SettingsEntry

// Settings page navigation options
enum class SettingsPage { Menu, EditProfile, BlockedUsers, About }

/**
 * Routes account preferences, blocked players and profile editing through the current settings
 * page.
 */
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
            SettingsPage.Menu -> Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val hidden by com.example.duofinder.data.presence.PresenceSettings.appearOffline.collectAsState()
                DuoPanel {
                    Text("Visibility", style = MaterialTheme.typography.titleLarge)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Appear offline", style = MaterialTheme.typography.titleMedium)
                            Text("Hide your online status from friends.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = hidden, onCheckedChange = {
                            com.example.duofinder.data.presence.PresenceSettings.appearOffline.value = it
                        })
                    }
                }
                Text("Account", style = MaterialTheme.typography.titleMedium)
                SettingsEntry("Edit profile", "Profile") { onPageChange(SettingsPage.EditProfile) }
                SettingsEntry("Blocked users", "Friends") { onPageChange(SettingsPage.BlockedUsers) }
                Text("DuoFinder", style = MaterialTheme.typography.titleMedium)
                SettingsEntry("About us", "DuoFinder") { onPageChange(SettingsPage.About) }
            }
            SettingsPage.EditProfile -> editProfileContent()
            SettingsPage.BlockedUsers -> BlockedUsersScreen()
            SettingsPage.About -> AboutUsScreen()
        }
    }
}
