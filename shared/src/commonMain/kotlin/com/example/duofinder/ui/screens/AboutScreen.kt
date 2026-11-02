package com.example.duofinder.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import duofinder.shared.generated.resources.Res
import duofinder.shared.generated.resources.moon
import org.jetbrains.compose.resources.painterResource

/**
 * Explains the prototype and its local-data limitations in a scrollable layout.
 */
@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Find your next team",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "Game Group Finder",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Card {
            Image(
                painter = painterResource(Res.drawable.moon),
                contentDescription = "Moon Quest game artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
        }

        Text(
            "Playing together starts with finding people who enjoy " +
                    "the same games. Create a request that describes your " +
                    "platform, play style, and the teammates you want."
        )

        HorizontalDivider()

        Text(
            "How it works",
            style = MaterialTheme.typography.titleLarge
        )

        AboutStep("1. Choose a game", "Find your game on the Home screen.")
        AboutStep(
            "2. Create a request",
            "Add your gaming name, platform, group description, and image link."
        )
        AboutStep(
            "3. Browse players",
            "Search requests in Find Players and open one to see its details."
        )

        HorizontalDivider()

        Text(
            "About this project",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            "Created by Dylan, Amara and, Louis-Felix for Application Development II. " +
                    "This prototype runs on Android and Web."
        )

        Text(
            "Other players are sample data. Your requests stay in this " +
                    "running app and are not shared with other users.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun AboutStep(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(description)
    }
}
