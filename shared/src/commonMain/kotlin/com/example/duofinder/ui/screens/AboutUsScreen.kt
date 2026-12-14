package com.example.duofinder.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.ui.components.AboutStep
import duofinder.shared.generated.resources.Res
import duofinder.shared.generated.resources.moon
import org.jetbrains.compose.resources.painterResource

/** Shows the project overview and app information from Settings. */
@Composable
fun AboutUsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    )
    {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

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
                text = "About DuoFinder",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Playing together starts with finding people who enjoy " +
                                "the same games. Create a session that describes your " +
                                "platform, play style, and play hard!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "DuoFinder matches players based on compatible competitive mindsets, gaming interests, and MBTI communication styles to help you find your ideal co-op teammate.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Created by Dylan, Amara and, Louis-Felix for Application Development II. " +
                                "This prototype runs on Android and Web.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Version: 1.0.0 (KMP / CMP)\n• Framework: Jetpack Compose + Material 3\n• Layout: Navigation 3 with Shared Scaffolding",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
