package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.ui.components.GamePicker
import com.example.duofinder.rememberResultResponder

/** Returns the selected game to the launcher when the incoming request expects a result. */
@Composable
fun DiscordGameScreen(sendResult: Boolean) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val respond = rememberResultResponder()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("What do you want to play?", style = MaterialTheme.typography.headlineSmall)
        Text("Choose a game to send back to your Discord launcher.")
        GamePicker(
            pickerKey = "discord-game-picker",
            selectedNames = listOfNotNull(selected),
            onSelect = { game -> selected = game.name }
        )
        if (selected != null) {
            Text("Selected: $selected")
        }
        if (sendResult) Button(enabled = selected != null, onClick = { respond("Looking for a duo to play $selected") }) {
            Text("Confirm & return to Discord")
        }
    }
}
