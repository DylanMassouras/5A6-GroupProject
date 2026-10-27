package com.example.emptyactivity.userProfile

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
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.AppScreen
import com.example.emptyactivity.gameMatchFinder.AppTopBar
import com.example.emptyactivity.gameMatchFinder.NavigationSidebar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuoFinderProfile(
    modifier: Modifier = Modifier,
    currentScreen: AppScreen = AppScreen.Profile,
    onNavigate: (AppScreen) -> Unit = {},
) {
    var userName by remember { mutableStateOf("john bunny") }

    Scaffold(
        topBar = { AppTopBar(appName = "DuoFinder") },
    ) { innerPadding ->
        Row(
            modifier =
                modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            NavigationSidebar(
                currentScreen = currentScreen,
                onNavigate = onNavigate,
                modifier = Modifier.width(96.dp),
            )

            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
            ) {
                HeaderRender(userName = userName)

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    ProfileImage()
                    InputInfo(
                        inputString = userName,
                        labelInput = "Username",
                        changeFunction = { userName = it },
                        modifier = Modifier.weight(1f),
                    )
                }

                UserInterests()
                UserFriendList()
            }
        }
    }
}
