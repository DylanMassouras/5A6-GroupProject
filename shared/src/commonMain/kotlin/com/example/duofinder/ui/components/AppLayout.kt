package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.navigation.Screen

// Shared layout. The parent supplies the current screen and navigation action.
/**
 * Shared Material 3 shell. The caller owns navigation; this component displays
 * the current destination and reports sidebar clicks through its callback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLayout(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    content: @Composable () -> Unit
) {
    val screens = listOf(
        Screen.Home,
        Screen.FindPlayers,
        Screen.Profile,
        Screen.About
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Game Group Finder") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight(),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    screens.forEach { screen ->
                        TextButton(
                            onClick = { onNavigate(screen) },
                            enabled = screen != currentScreen
                        ) {
                            Text(screen.title)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                content()
            }
        }
    }
}
