package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.duofinder.viewmodels.FindOthersViewModel
import com.example.duofinder.viewmodels.FriendStatus
import com.example.duofinder.viewmodels.PlayerEntry

/** Friend actions for a player, shown on their profile page. */
@Composable
fun PlayerActions(entry: PlayerEntry, busy: Boolean, model: FindOthersViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        when (entry.status) {
            FriendStatus.None -> Button(onClick = { model.sendRequest(entry) }, enabled = !busy) { Text("Add friend") }
            FriendStatus.RequestSent ->
                OutlinedButton(onClick = { model.cancelRequest(entry) }, enabled = !busy) { Text("Cancel request") }
            FriendStatus.RequestReceived -> {
                Button(onClick = { model.respond(entry, true) }, enabled = !busy) { Text("Accept") }
                TextButton(onClick = { model.respond(entry, false) }, enabled = !busy) { Text("Decline") }
            }
            FriendStatus.Friends ->
                OutlinedButton(onClick = { model.removeFriend(entry) }, enabled = !busy) { Text("Unfriend") }
            FriendStatus.Blocked -> {
                Text("Blocked", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { model.unblock(entry) }, enabled = !busy) { Text("Unblock") }
            }
        }
    }
}
