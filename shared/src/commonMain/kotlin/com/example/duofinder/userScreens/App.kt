package com.example.assignment3

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.ProfileDisplay) }
    var userProfileState by remember { mutableStateOf(UserProfileData()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentRoute.screenTitle) }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute is AppRoute.ProfileDisplay,
                    onClick = { currentRoute = AppRoute.ProfileDisplay },
                    label = { Text("Profile") },
                    icon = { Text("👤") }
                )
                NavigationBarItem(
                    selected = currentRoute is AppRoute.CreateProfile,
                    onClick = { currentRoute = AppRoute.CreateProfile },
                    label = { Text("Create") },
                    icon = { Text("➕") }
                )
                NavigationBarItem(
                    selected = currentRoute is AppRoute.EditProfile,
                    onClick = { currentRoute = AppRoute.EditProfile },
                    label = { Text("Edit") },
                    icon = { Text("✏️") }
                )
                NavigationBarItem(
                    selected = currentRoute is AppRoute.AboutUs,
                    onClick = { currentRoute = AppRoute.AboutUs },
                    label = { Text("About") },
                    icon = { Text("ℹ️") }
                )
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)
        when (currentRoute) {
            is AppRoute.ProfileDisplay -> {
                ProfileDisplayScreen(
                    userProfile = userProfileState,
                    onEditNavigate = { currentRoute = AppRoute.EditProfile },
                    modifier = screenModifier
                )
            }
            is AppRoute.CreateProfile -> {
                CreateProfileScreen(
                    onProfileCreated = { newProfile ->
                        userProfileState = newProfile
                        currentRoute = AppRoute.ProfileDisplay
                    },
                    modifier = screenModifier
                )
            }
            is AppRoute.EditProfile -> {
                EditProfileScreen(
                    currentProfile = userProfileState,
                    onSaveProfile = { updated ->
                        userProfileState = updated
                        currentRoute = AppRoute.ProfileDisplay
                    },
                    modifier = screenModifier
                )
            }
            is AppRoute.AboutUs -> {
                AboutUsScreen(modifier = screenModifier)
            }
        }
    }
}

