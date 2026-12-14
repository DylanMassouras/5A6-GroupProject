package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.duofinder.AppViewModel
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.bottomTab
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.ui.components.Brand
import com.example.duofinder.ui.components.DuoIcon
import com.example.duofinder.ui.components.DuoSidebar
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
    val selectedTab = currentRoute.bottomTab()
    val active = navigationIdentifiers.firstOrNull { it.destination == selectedTab }?.label.orEmpty()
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
                            else Text(currentRoute.screenTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        navigationIcon = {
                            if (backStack.size > 1) IconButton(onClick = goBack) { DuoIcon("Back", "Back") }
                        },
                        actions = {
                            if (account.userId != null) {
                                IconButton(onClick = {
                                    if (backStack.lastOrNull() != AppRoute.ChatsScreen) backStack.add(AppRoute.ChatsScreen)
                                }) { DuoIcon("Chats", "Chats") }
                                IconButton(onClick = {
                                    if (backStack.lastOrNull() != AppRoute.Notifications) backStack.add(AppRoute.Notifications)
                                }) { DuoIcon("Notifications", "Notifications") }
                                var accountMenu by remember(account.userId) { mutableStateOf(false) }
                                Box {
                                    IconButton(onClick = { accountMenu = true }) { DuoIcon("Profile", "Account menu") }
                                    DropdownMenu(expanded = accountMenu, onDismissRequest = { accountMenu = false }) {
                                        DropdownMenuItem(text = { Text("Log out") }, enabled = !account.busy,
                                            onClick = { accountMenu = false; logout() })
                                    }
                                }
                            } else if (currentRoute != AppRoute.Login && currentRoute != AppRoute.Register) {
                                TextButton(onClick = { openAccount() }, enabled = !account.initializing) { Text("Log in") }
                                if (wide && (currentRoute == AppRoute.GameBrowserScreen || currentRoute == AppRoute.PlayerSearchScreen)) {
                                    Button(onClick = { openAccount() }) {
                                        DuoIcon("Create session")
                                        Text(" Create lobby")
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                },
                bottomBar = {
                    if (!wide) NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        navigationIdentifiers.forEach { item ->
                            NavigationBarItem(
                                selected = selectedTab == item.destination,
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
