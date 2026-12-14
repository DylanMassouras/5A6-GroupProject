package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.DetailRow
import com.example.duofinder.ui.components.InfoBadge
import com.example.duofinder.ui.components.ProfileImageRender

/** Keeps the host, capacity and local start time together above the roster. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SessionSummary(request: GroupRequest, availabilityLabel: String, startLabel: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            ProfileImageRender(
                userName = request.playerName,
                size = 80.dp,
                avatarUrl = request.hostAvatarUrl
            )
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(
                    request.gameName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text("Hosted by ${request.playerName}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    InfoBadge(request.platform)
                    InfoBadge("${request.capacity} players")
                    InfoBadge(availabilityLabel)
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailRow("Platform", request.platform)
            DetailRow("Capacity", "${request.capacity} (including host)")
            DetailRow("Availability", availabilityLabel)
            DetailRow("Starts", startLabel)
            if (request.description.isNotBlank()) {
                HorizontalDivider()
                Text("About this request", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(request.description)
            }
        }
    }
}
