package com.example.duofinder.userScreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


/**
 * Renders the user's selectable interest tags horizontally.
 */
@Composable
fun UserInterests(modifier: Modifier = Modifier) {
    val interestList: Array<String> = arrayOf(
        "Valorant", "Overwatch",
        "Roblox"
    )
    val selectedInterests = remember { mutableStateListOf(*interestList) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Interests",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        // Clicking the buttons de-select them (they turn gray)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(interestList) { interest ->
                val isSelected = selectedInterests.contains(interest)
                Button(
                    onClick = {
                        if (isSelected) {
                            selectedInterests.remove(interest)
                        } else {
                            selectedInterests.add(interest)
                        }
                    },
                    colors = ButtonColors(
                        containerColor = if (isSelected) Color(255, 194, 209)
                        else Color(204, 197, 185),
                        contentColor = Color.Black,
                        disabledContainerColor = Color.Black,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(text = interest)
                }
            }
        }

    }
}



/**
 * Renders the vertically scrolling friend list offset to the right of center.
 */
@Composable
fun UserFriendList(modifier: Modifier = Modifier){
    val friends = arrayOf("john#111", "maxineXD", "RoboGod", "sHellFishBuddy123") // sample data
    Text(
        text = "Friends",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
    LazyColumn(modifier = modifier.fillMaxWidth()
        .padding(top = 24.dp, start = 28.dp)) {
        items(friends){ friendIndex ->
            Text(text = friendIndex)
        }
    }
}
