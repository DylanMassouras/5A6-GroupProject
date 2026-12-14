package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.User
import com.example.duofinder.viewmodels.GroupsState
import com.example.duofinder.viewmodels.GroupsViewModel
import kotlin.collections.forEach
import kotlin.collections.none
import kotlin.collections.orEmpty

/** Displays membership and exposes different actions for the owner and other members. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupCard(group: SavedGroup, state: GroupsState, friends: List<User>, model: GroupsViewModel, onOpen: () -> Unit = {}) {
    val members = state.members[group.id].orEmpty()
    var adding by rememberSaveable(group.id) { mutableStateOf(false) }
    var showAvailability by rememberSaveable(group.id) { mutableStateOf(false) }
    val currentUserId = model.currentUserId
    if (showAvailability && currentUserId != null) {
        AvailabilityEditorDialog(currentUserId, AppModule.availabilityRepository, onDismiss = { showAvailability = false })
    }
    val addable = friends.filter { friend -> friend.id != null && members.none { it.userId == friend.id } }

    val isOwner = group.ownerId == model.currentUserId
    val ownerName = state.ownerNames[group.ownerId] ?: "Owner"

    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                ProfileImageRender(userName = group.name, size = 44.dp, avatarUrl = null)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (group.description.isNotBlank()) Text(group.description, style = MaterialTheme.typography.bodyMedium)
                    if (!isOwner) Text("Added by $ownerName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
                if (isOwner) TextButton(onClick = { model.delete(group.id) }, enabled = !state.busy) { Text("Delete") }
                else TextButton(onClick = { model.leave(group.id) }, enabled = !state.busy) { Text("Leave") }
            }

            Text("Members (${members.size + 1})", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InfoBadge(if (isOwner) "You (owner)" else "$ownerName (owner)")
                members.forEach { member ->
                    if (isOwner) {
                        InputChip(
                            selected = false,
                            onClick = { model.removeMember(group.id, member.userId) },
                            enabled = !state.busy,
                            label = { Text("${member.name}  x") }
                        )
                    } else {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(if (member.userId == model.currentUserId) "You" else member.name) }
                        )
                    }
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showAvailability = true }) { Text("My availability") }
                if (isOwner) TextButton(onClick = { adding = !adding }) {
                    Text(if (adding) "Done" else "Add friends")
                }
            }
            if (isOwner && adding) {
                if (addable.isEmpty()) {
                    Text("All of your friends are already in this group, or you have no friends yet.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
                addable.forEach { friend ->
                    val friendId = friend.id ?: return@forEach
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(friend.userName)
                        OutlinedButton(onClick = { model.addMember(group.id, friendId) }, enabled = !state.busy) { Text("Add") }
                    }
                }
            }
        }
    }
}
