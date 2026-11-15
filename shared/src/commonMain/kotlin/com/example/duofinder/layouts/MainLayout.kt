
package com.example.duofinder.layouts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.duofinder.gameMatchFinder.FindOthersScreen
import com.example.duofinder.gameMatchFinder.GameBrowserScreen
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.navigation.UserProfileData
import com.example.duofinder.userScreens.UserCenter
import com.example.duofinder.userScreens.LoginScreen
import com.example.duofinder.userScreens.RegistrationScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(
    initialRoute: AppRoute,
    navigationIdentifiers: List<NavigationIdentifier>
) {
    val backStack = remember {
        mutableStateListOf<NavKey>(initialRoute)
    }

    val currentRoute =
        backStack.lastOrNull() as? AppRoute ?: initialRoute

    var userProfileState by remember {
        mutableStateOf(UserProfileData())
    }

    // Return to the screen visited before authentication.
    fun returnFromAccount() {
        while (
            backStack.size > 1 &&
            (backStack.last() == AppRoute.Login ||
             backStack.last() == AppRoute.Register)
        ) {
            backStack.removeLastOrNull()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentRoute.screenTitle) },
                actions = {
                    if (
                        currentRoute != AppRoute.Login &&
                        currentRoute != AppRoute.Register
                    ) {
                        TextButton(
                            onClick = {
                                backStack.add(AppRoute.Login)
                            }
                        ) {
                            Text("Log in")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                navigationIdentifiers.forEach { item ->
                    val isSelected =
                        currentRoute == item.destination

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                backStack.clear()
                                backStack.add(item.destination)
                            }
                        },
                        icon = { Text(item.icon) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (
                        currentRoute == AppRoute.Login ||
                        currentRoute == AppRoute.Register
                    ) {
                        returnFromAccount()
                    } else if (backStack.size > 1) {
                        backStack.removeLastOrNull()
                    }
                },
                entryProvider = entryProvider {

                    entry<AppRoute.Login> {
                        LoginScreen(
                            onRegister = {
                                backStack.add(AppRoute.Register)
                            },
                            onBack = {
                                returnFromAccount()
                            }
                        )
                    }

                    entry<AppRoute.Register> {
                        RegistrationScreen(
                            onLogin = {
                                backStack.removeLastOrNull()
                            },
                            onBack = {
                                returnFromAccount()
                            }
                        )
                    }

                    entry<AppRoute.GameBrowserScreen> {
                        GameBrowserScreen()
                    }

                    entry<AppRoute.PlayerSearchScreen> {
                        FindOthersScreen()
                    }

                    entry<AppRoute.UserCenterScreen> {
                        UserCenter(
                            currentProfile = userProfileState,
                            onProfileUpdated = { updated ->
                                userProfileState = updated
                            }
                        )
                    }
                }
            )
        }
    }
}
