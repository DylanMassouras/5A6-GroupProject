package com.example.emptyactivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.gameMatchFinder.AppTopBar
import com.example.emptyactivity.gameMatchFinder.GameBrowserScreen
import com.example.emptyactivity.gameMatchFinder.NavigationSidebar
import com.example.emptyactivity.ui.theme.EmptyActivityTheme
import com.example.emptyactivity.userProfile.HeaderRender
import com.example.emptyactivity.userProfile.InputInfo
import com.example.emptyactivity.userProfile.ProfileImage
import com.example.emptyactivity.userProfile.UserFriendList
import com.example.emptyactivity.userProfile.UserInterests

enum class AppScreen {
    Home,
    Profile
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
                onNavigate = { currentScreen = it }
            )
        }
        AppScreen.Profile -> {
            DuoFinderProfile(
                currentScreen = currentScreen,
                onNavigate = { currentScreen = it }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuoFinderProfile(
    currentScreen: AppScreen = AppScreen.Profile,
    onNavigate: (AppScreen) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var userName by remember { mutableStateOf("john bunny") }

    Scaffold(
        topBar = { AppTopBar(appName = "DuoFinder") }
    ) { innerPadding ->
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavigationSidebar(
                currentScreen = currentScreen,
                onNavigate = onNavigate,
                modifier = Modifier.width(96.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                HeaderRender(userName = userName)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    ProfileImage()
                    InputInfo(
                        inputString = userName,
                        labelInput = "Username",
                        changeFunction = { userName = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                UserInterests()
                UserFriendList()
            }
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