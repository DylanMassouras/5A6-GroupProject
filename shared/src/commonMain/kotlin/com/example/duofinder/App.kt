package com.example.duofinder

import androidx.compose.runtime.*
import com.example.duofinder.gameMatchFinder.FindOthersScreen
import com.example.duofinder.gameMatchFinder.GameBrowserScreen
import com.example.duofinder.ui.theme.EmptyActivityTheme
import com.example.duofinder.userProfile.DuoFinderProfile

@Composable
fun App() {
    EmptyActivityTheme { MainApp() }
}

enum class AppScreen {
    Home,
    Profile,
    FindOthers,
}

@Composable
fun MainApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.Home) }

    when (currentScreen) {
        AppScreen.Home -> {
            GameBrowserScreen(
                currentScreen = currentScreen,
                onNavigate = { currentScreen = it },
            )
        }
        AppScreen.Profile -> {
            DuoFinderProfile(
                currentScreen = currentScreen,
                onNavigate = { currentScreen = it },
            )
        }
        AppScreen.FindOthers -> {
            FindOthersScreen(
                currentScreen = currentScreen,
                onNavigate = { currentScreen = it },
            )
        }
    }
}

