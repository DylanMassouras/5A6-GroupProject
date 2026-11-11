package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Player(val name: String, val game: String)

@Composable
fun FindOthersScreen(
    modifier: Modifier = Modifier
) {
    var playerName by rememberSaveable { mutableStateOf("") }
    var gameName by rememberSaveable { mutableStateOf("") }
    var players by rememberSaveable(stateSaver = PlayerListSaver) { mutableStateOf(listOf<Player>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = "Find Others",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Enter a player and the game they play",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = playerName,
            onValueChange = { playerName = it },
            label = { Text("Player Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = gameName,
            onValueChange = { gameName = it },
            label = { Text("Game") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (playerName.isNotBlank() && gameName.isNotBlank()) {
                    players = players + Player(playerName.trim(), gameName.trim())
                    playerName = ""
                    gameName = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Add Player")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Players",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(players) { player ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = player.game,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

internal val PlayerListSaver = listSaver<List<Player>, String>(
    save = { players -> players.flatMap { listOf(it.name, it.game) } },
    restore = { values -> values.chunked(2).map { Player(it[0], it[1]) } },
)