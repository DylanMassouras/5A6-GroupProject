package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.rememberResultResponder

@Composable
fun DiscordGameScreen(sendResult: Boolean) {
    val games = remember { createSampleGames() }
    var selected by rememberSaveable { mutableStateOf(games.first().name) }
    val respond = rememberResultResponder()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("What do you want to play?", style = MaterialTheme.typography.headlineSmall)
        Text("Choose a game to send back to your Discord launcher.")
        games.forEach { game ->
            OutlinedButton(onClick = { selected = game.name }, modifier = Modifier.fillMaxWidth()) {
                Text(if (selected == game.name) "Selected: ${game.name}" else game.name)
            }
        }
        if (sendResult) Button(onClick = { respond("Looking for a duo to play $selected") }) {
            Text("Confirm & return to Discord")
        }
    }
}
