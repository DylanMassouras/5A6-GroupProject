package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.viewmodels.FindOthersViewModel
import com.example.duofinder.viewmodels.FriendStatus
import com.example.duofinder.viewmodels.PlayerEntry

/** Opens a player from search results without changing their friendship status. */
@Composable
fun PlayerCard(entry: PlayerEntry, busy: Boolean, model: FindOthersViewModel, onOpen: () -> Unit = {}) {
    val profile = entry.profile
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileImageRender(userName = profile.username, size = 44.dp, avatarUrl = profile.avatarUrl)
            Text(
                profile.username,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            when (entry.status) {
                FriendStatus.None ->
                    Button(onClick = { model.sendRequest(entry) }, enabled = !busy) { Text("Add friend") }
                FriendStatus.RequestSent, FriendStatus.RequestReceived ->
                    Text("Pending", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.outline)
                else -> {}
            }
        }
    }
}
