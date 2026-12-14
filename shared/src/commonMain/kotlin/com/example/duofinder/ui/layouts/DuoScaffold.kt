package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.AppViewModel
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.ui.components.Brand
import com.example.duofinder.ui.components.DuoIcon
import com.example.duofinder.ui.components.DuoSidebar
import com.example.duofinder.ui.screens.*
import com.example.duofinder.viewmodels.AccountState

/** Shares the same destinations between wide and compact navigation layouts. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DuoScaffold(
    currentRoute: AppRoute,
    appModel: AppViewModel,
    account: AccountState,
    navigationIdentifiers: List<NavigationIdentifier>,
    navigate: (NavigationIdentifier) -> Unit,
    goBack: () -> Unit,
    openAccount: () -> Unit,
    logout: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val backStack = appModel.backStack
    val active = when (currentRoute) {
        is AppRoute.UserCenterScreen -> when (currentRoute.initialTab) {
            1 -> "Friends"
            2 -> "Groups"
            else -> "Profile"
        }
        is AppRoute.RequestDetails, is AppRoute.Lobby, AppRoute.PlayerSearchScreen -> "Find"
        AppRoute.GameBrowserScreen -> "Browse"
        else -> ""
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 900.dp && maxHeight >= 540.dp
        Row {
            if (wide) DuoSidebar(navigationIdentifiers, active, account.profile?.username, navigate)
            Scaffold(
                modifier = Modifier.weight(1f),
                topBar = {
                    TopAppBar(
                        title = {
                            if (!wide && currentRoute == AppRoute.GameBrowserScreen) Brand()
                            else Text(currentRoute.screenTitle, maxLines = 1)
                        },
                        navigationIcon = {
                            if (backStack.size > 1) IconButton(onClick = goBack) { DuoIcon("Back", "Back") }
                        },
                        actions = {
                            if (account.userId != null) {
                                IconButton(onClick = {
                                    if (currentRoute != AppRoute.ChatsScreen) {
                                        backStack.add(AppRoute.ChatsScreen)
                                    }
                                }) {
                                    DuoIcon("Chats", "Chats")
                                }
                                IconButton(onClick = {
                                    if (currentRoute != AppRoute.Notifications) {
                                        backStack.add(AppRoute.Notifications)
                                    }
                                }) {
                                    DuoIcon("Notifications", "Notifications")
                                }
                                if (currentRoute is AppRoute.UserCenterScreen) {
                                    TextButton(onClick = logout, enabled = !account.busy) { Text("Log out") }
                                }
                            } else if (currentRoute != AppRoute.Login && currentRoute != AppRoute.Register) {
                                TextButton(onClick = { openAccount() }, enabled = !account.initializing) { Text("Log in") }
                            }
                            if (currentRoute == AppRoute.GameBrowserScreen || currentRoute == AppRoute.PlayerSearchScreen) {
                                Button(
                                    onClick = { if (account.userId == null) openAccount() else backStack.add(AppRoute.CreateSession) },
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = com.example.duofinder.ui.theme.Violet,
                                        contentColor = androidx.compose.ui.graphics.Color.White)
                                ) {
                                    DuoIcon("Create session", if (wide) null else "Create session")
                                    if (wide) Text(" Create session")
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!wide) NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        navigationIdentifiers.forEach { item ->
                            NavigationBarItem(
                                selected = active == item.label,
                                onClick = { navigate(item) },
                                icon = { DuoIcon(item.label) },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                },
                content = content
            )
        }
    }
}
