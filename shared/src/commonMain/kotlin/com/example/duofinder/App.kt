package com.example.duofinder

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.model.GroupRequest
import com.example.duofinder.navigation.Screen
import com.example.duofinder.ui.components.AppLayout
import com.example.duofinder.ui.screens.*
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
    val appViewModel: AppViewModel = viewModel { AppViewModel() }
    val backStack = appViewModel.backStack
    val requestProvider = appViewModel.requestProvider

    fun openDetails(request: GroupRequest) {
        backStack.add(Screen.RequestDetails(request))
    }

    CompositionLocalProvider(
        LocalRequestProvider provides requestProvider
    ) {
        AppLayout(
            currentScreen = backStack.last(),
            onNavigate = { screen ->
                val existingIndex = backStack.indexOf(screen)
                if (existingIndex == -1) {
                    backStack.add(screen)
                } else {
                    while (backStack.lastIndex > existingIndex) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }
            }
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                },
                entryProvider = { screen ->
                    NavEntry(
                        key = screen,
                        contentKey = when (screen) {
                            is Screen.RequestDetails ->
                                "request-${screen.request.id}"
                            else -> screen.title
                        }
                    ) {
                        when (screen) {
                            Screen.Home -> HomeScreen(::openDetails)
                            is Screen.RequestDetails ->
                                RequestDetailsScreen(screen.request)
                            Screen.FindPlayers ->
                                FindPlayersScreen(::openDetails)
                            Screen.Profile -> DuoFinderProfile()
                            Screen.About -> AboutScreen()
                        }
                    }
                }
            )
        }
    }
}

