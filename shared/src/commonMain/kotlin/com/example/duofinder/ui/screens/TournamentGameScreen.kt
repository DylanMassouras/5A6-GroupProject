// Louis-Félix · Assignment 4 launcher integration · AI-generated code estimate 100%
package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.Launcher
import com.example.duofinder.rememberResultResponder
import com.example.duofinder.ui.components.DuoPanel
import com.example.duofinder.ui.components.GamePicker

/** Return an explicit choice to the launcher without creating a session or registering a team. */
@Composable
fun TournamentGameScreen(sendResult: Boolean) {
    var selectedGame by rememberSaveable { mutableStateOf<String?>(null) }
    val respond = rememberResultResponder(Launcher.TOURNAMENT)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Choose your tournament game", style = MaterialTheme.typography.headlineSmall)
        GamePicker(
            pickerKey = "tournament-game-picker",
            selectedNames = listOfNotNull(selectedGame),
            onSelect = { game -> selectedGame = game.name }
        )
        DuoPanel {
            Text("Your selection", style = MaterialTheme.typography.labelLarge)
            Text(selectedGame ?: "Select a game above", style = MaterialTheme.typography.titleLarge)
            if (sendResult) {
                Button(
                    onClick = { selectedGame?.let { respond("Selected $it for check-in") } },
                    enabled = selectedGame != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Return to Tournament Check-in")
                }
            }
        }
    }
}
