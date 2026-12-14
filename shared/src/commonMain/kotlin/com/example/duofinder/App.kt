package com.example.duofinder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.ui.layouts.MainLayout
import com.example.duofinder.ui.theme.DuoFinderTheme

@Composable
fun App(
    incomingUri: String? = null,
    initialRoute: AppRoute = AppRoute.GameBrowserScreen
) {
    DuoFinderTheme {
        MainApp(incomingUri = incomingUri, initialRoute = initialRoute)
    }
}

@Composable
fun MainApp(
    incomingUri: String? = null,
    initialRoute: AppRoute = AppRoute.Login
) {
    val navItems = listOf(
        NavigationIdentifier(AppRoute.GameBrowserScreen, "Browse"),
        NavigationIdentifier(AppRoute.PlayerSearchScreen, "Find"),
        NavigationIdentifier(AppRoute.UserCenterScreen(1), "Friends"),
        NavigationIdentifier(AppRoute.UserCenterScreen(2), "Groups"),
        NavigationIdentifier(AppRoute.UserCenterScreen(), "Profile")
    )

    val deepLinkResolver = remember { RouterDeepLinkResolver() }

    // Apply the whole launch stack once, leaving navigation intact across rotation.
    val appModel = viewModel {
        AppViewModel(initialRoute).apply {
            deepLinkResolver.resolve(incomingUri)?.let { routes ->
                backStack.clear()
                backStack.addAll(routes)
            }
        }
    }
    val backStack = appModel.backStack

    DisposableEffect(Unit) {
        ExternalUriHandler.listener = { uri ->
            deepLinkResolver.resolve(uri)?.let { safeBackStackList ->
                backStack.clear()
                backStack.addAll(safeBackStackList)
            }
        }
        onDispose {
            ExternalUriHandler.listener = null
        }
    }

    MainLayout(
        appModel = appModel,
        navigationIdentifiers = navItems
    )
}
