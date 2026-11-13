package com.example.duofinder.ui.layouts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.data.RequestProvider
import com.example.duofinder.ui.screens.FindPlayersScreen
import com.example.duofinder.ui.screens.RequestDetailsScreen
import com.example.duofinder.ui.screens.GameBrowserScreen
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.NavigationIdentifier
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.ui.screens.UserCenter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(
    initialRoute: AppRoute,
    navigationIdentifiers: List<NavigationIdentifier>
) {
    val backStack = remember { mutableStateListOf<NavKey>(initialRoute) }
    val requestProvider = remember { RequestProvider() }
    val currentRoute = backStack.lastOrNull() as? AppRoute ?: initialRoute
    var userProfileState by remember { mutableStateOf(UserProfileData()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentRoute.screenTitle) },
                navigationIcon = {
                    if (currentRoute is AppRoute.RequestDetails) {
                        TextButton(onClick = { backStack.removeLastOrNull() }) {
                            Text("Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                navigationIdentifiers.forEach { item ->
                    val isSelected = currentRoute == item.destination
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
                onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                entryProvider = entryProvider {
                    entry<AppRoute.GameBrowserScreen> { GameBrowserScreen() }
                    entry<AppRoute.PlayerSearchScreen> {
                        CompositionLocalProvider(LocalRequestProvider provides requestProvider) {
                            FindPlayersScreen(onOpenRequest = { request ->
                                backStack.add(AppRoute.RequestDetails(request.id))
                            })
                        }
                    }
                    entry<AppRoute.RequestDetails> { route ->
                        val request = requestProvider.findRequest(route.requestId)
                        if (request == null) {
                            Text("This session is no longer available.")
                        } else {
                            RequestDetailsScreen(request)
                        }
                    }
                    entry<AppRoute.UserCenterScreen> {
                        UserCenter(
                            currentProfile = userProfileState,
                            onProfileUpdated = { updated -> userProfileState = updated }
                        )
                    }
                }
            )
        }
    }
}
