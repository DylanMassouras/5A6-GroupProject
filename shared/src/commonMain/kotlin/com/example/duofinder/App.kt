package com.example.duofinder

import androidx.compose.runtime.Composable
import com.example.duofinder.ui.layouts.MainLayout
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.ui.theme.EmptyActivityTheme

@Composable
fun App() {
    EmptyActivityTheme { MainApp() }
}

@Composable
fun MainApp() {
    val navItems = listOf(
        NavigationIdentifier(AppRoute.UserCenterScreen, "Profile", "👤"),
        NavigationIdentifier(AppRoute.PlayerSearchScreen, "Find", "👥"),
        NavigationIdentifier(AppRoute.GameBrowserScreen, "Games", "🎮")
    )

    MainLayout(
        initialRoute = AppRoute.GameBrowserScreen,
        navigationIdentifiers = navItems
    )
}