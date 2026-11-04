package com.example.duofinder.layouts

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    var currentRoute by remember { mutableStateOf(initialRoute) }
    var accountReturnRoute by remember { mutableStateOf(initialRoute) }
    var userProfileState by remember { mutableStateOf(UserProfileData()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentRoute.screenTitle) },
                actions = {
                    if (currentRoute != AppRoute.Login && currentRoute != AppRoute.Register) {
                        TextButton(onClick = {
                            accountReturnRoute = currentRoute
                            currentRoute = AppRoute.Login
                        }) { Text("Log in") }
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
                        onClick = { currentRoute = item.destination },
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
            when (currentRoute) {
                AppRoute.Login -> LoginScreen(
                    onRegister = { currentRoute = AppRoute.Register },
                    onBack = { currentRoute = accountReturnRoute }
                )
                AppRoute.Register -> RegistrationScreen(
                    onLogin = { currentRoute = AppRoute.Login },
                    onBack = { currentRoute = accountReturnRoute }
                )
                is AppRoute.GameBrowserScreen -> GameBrowserScreen()
                is AppRoute.PlayerSearchScreen -> FindOthersScreen()
                is AppRoute.UserCenterScreen -> UserCenter(
                    currentProfile = userProfileState,
                    onProfileUpdated = { updated -> userProfileState = updated }
                )
                else -> GameBrowserScreen()
            }
        }
    }
}
