package com.example.duofinder.userScreens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.assignment3.AppRoute
import com.example.assignment3.UserProfileData
import com.example.duofinder.AppScreen
import com.example.duofinder.gameMatchFinder.GameBrowserScreen
import com.example.duofinder.layouts.ProfileLayout

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(currentScreen: AppScreen = AppScreen.Profile,
                     onNavigate: (AppScreen) -> Unit = {},) {
    var userProfileState by remember { mutableStateOf(UserProfileData()) }
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.ProfileDisplay) }


    ProfileLayout({TopAppBar(
        title = { Text(currentRoute.screenTitle) }
    )}, { ProfileNavBar() }) {
        when (currentRoute) {
            is AppRoute.ProfileDisplay -> {
                ProfileDisplayScreen(
                    userProfile = userProfileState,
                    onEditNavigate = { currentRoute = AppRoute.EditProfile },
                )
            }
            is AppRoute.CreateProfile -> {
                CreateProfileScreen(
                    onProfileCreated = { newProfile ->
                        userProfileState = newProfile
                        currentRoute = AppRoute.ProfileDisplay
                    },
                )
            }
            is AppRoute.EditProfile -> {
                EditProfileScreen(
                    currentProfile = userProfileState,
                    onSaveProfile = { updated ->
                        userProfileState = updated
                        currentRoute = AppRoute.ProfileDisplay
                    },
                )
            }
            is AppRoute.AboutUs -> {
                AboutUsScreen()
            }
        }
//        when (currentScreen){
//            AppScreen.Home -> {
//                GameBrowserScreen(
//                    currentScreen = currentScreen,
//                    onNavigate = { currentScreen = it },
//                )
//            }
//            else -> {}
//        }
    }
}

@Composable
fun ProfileNavBar(){
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.ProfileDisplay) }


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