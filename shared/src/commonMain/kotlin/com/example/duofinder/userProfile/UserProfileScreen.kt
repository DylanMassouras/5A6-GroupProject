package com.example.duofinder.userProfile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DuoFinderProfile(
    modifier: Modifier = Modifier,
) {
    var userName by remember { mutableStateOf("john bunny") }

    Column(modifier = modifier.fillMaxSize()) {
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
