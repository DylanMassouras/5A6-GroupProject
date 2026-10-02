package com.example.emptyactivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.emptyactivity.gameMatchFinder.FindOthersScreen
import com.example.emptyactivity.gameMatchFinder.GameBrowserScreen
import com.example.emptyactivity.ui.theme.EmptyActivityTheme
import com.example.emptyactivity.userProfile.DuoFinderProfile

enum class AppScreen {
    Home,
    Profile,
    FindOthers,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EmptyActivityTheme {
                MainApp()
            }
        }
    }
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

@Preview(showBackground = true)
@Composable
fun MainAppPreview() {
    EmptyActivityTheme {
        MainApp()
    }
}
