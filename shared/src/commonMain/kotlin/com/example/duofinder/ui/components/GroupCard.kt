package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.models.User
import com.example.duofinder.viewmodels.*

internal fun GroupsState.roster(group: SavedGroup): List<MemberInfo> {
    val owner = MemberInfo(group.ownerId, ownerNames[group.ownerId] ?: "Owner", ownerPhotos[group.ownerId])
    return (listOf(owner) + members[group.id].orEmpty()).distinctBy { it.userId }
}

@Composable
fun GroupCard(group: SavedGroup, state: GroupsState, friends: List<User>, model: GroupsViewModel, onOpen: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val owner = group.ownerId == model.currentUserId
    val roster = state.roster(group)
    val ready = group.id in state.members
    val count = if (!ready) "Members" else if (roster.size == 1) "1 member" else "${roster.size} members"
    var details by rememberSaveable(group.id) { mutableStateOf(false) }
    var adding by rememberSaveable(group.id) { mutableStateOf(false) }
    var confirmExit by rememberSaveable(group.id) { mutableStateOf(false) }
    var deleting by remember(group.id) { mutableStateOf(false) }
    LaunchedEffect(state.busy, deleting) {
        if (deleting && !state.busy) {
            if (state.actionError != null) details = true
            deleting = false
        }
    }
    var removal by remember(group.id) { mutableStateOf<MemberInfo?>(null) }
    val addable = friends.filter { f -> f.id != null && roster.none { it.userId == f.id } }
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (owner) "You manage this group" else "Hosted by ${roster.first().name}",
                    modifier = Modifier.weight(1f),
                    style = type.labelLarge, color = if (owner) colors.secondary else colors.primary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (owner) TextButton(enabled = !state.busy, onClick = { confirmExit = true }) {
                        Text(if (deleting) "Deleting..." else "Delete group", color = colors.error)
                    }
                }
                Text(group.name, style = type.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (group.description.isNotBlank()) Text(group.description, style = type.bodyLarge,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, color = colors.onSurfaceVariant)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                roster.take(4).forEach { ProfileImageRender(it.name, size = 36.dp, avatarUrl = it.avatarUrl) }
                if (roster.size > 4) Text("+${roster.size - 4}", Modifier.padding(top = 8.dp), color = colors.onSurfaceVariant)
            }
            HorizontalDivider(color = colors.outlineVariant)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { details = true; adding = false; model.loadMembers(group.id) }) {
                    Text(count)
                    DuoIcon("Next")
                }
                FilledTonalButton(onClick = onOpen, modifier = Modifier.heightIn(min = 48.dp)) {
                    DuoIcon("Chats")
                    Spacer(Modifier.width(8.dp))
                    Text("Open chat")
                }
            }
        }
    }
    if (details) AlertDialog(
        onDismissRequest = { details = false },
        title = { Text(group.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (group.description.isNotBlank()) Text(group.description)
                if (owner) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!adding, { adding = false }, label = { Text("Members") })
                    FilterChip(adding, { adding = true }, label = { Text("Add friends") }, enabled = ready)
                }
                state.actionError?.let { Text(it, color = colors.error) }
                if (!ready) TextButton(onClick = { model.loadMembers(group.id) }) { Text("Reload members") }
                else if (adding && owner) {
                    if (addable.isEmpty()) Text("No more friends to add. Find new players in Friends.")
                    addable.forEach { friend ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProfileImageRender(friend.userName, size = 36.dp, avatarUrl = friend.avatarUrl)
                            Text(friend.userName, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            TextButton(onClick = { friend.id?.let { model.addMember(group.id, it) } }, enabled = !state.busy) { Text("Add") }
                        }
                    }
                } else roster.forEach { person ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileImageRender(person.name, size = 38.dp, avatarUrl = person.avatarUrl)
                        Column(Modifier.weight(1f)) {
                            Text(if (person.userId == model.currentUserId) "You" else person.name,
                                style = type.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (person.userId == group.ownerId) Text("Owner", color = colors.primary, style = type.labelMedium)
                        }
                        if (owner && person.userId != group.ownerId) TextButton(onClick = { removal = person }, enabled = !state.busy) {
                            Text("Remove", color = colors.error)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { details = false }) { Text("Done") } },
        dismissButton = { TextButton(enabled = !state.busy, onClick = { confirmExit = true }) {
            Text(if (owner) "Delete group" else "Leave group", color = colors.error)
        } }
    )
    val target = removal
    if (confirmExit || target != null) {
        val action = if (target != null) "Remove" else if (owner) "Delete" else "Leave"
        val subject = target?.name ?: group.name
        fun cancel() { confirmExit = false; removal = null }
        AlertDialog(onDismissRequest = ::cancel, title = { Text("$action $subject?", maxLines = 3, overflow = TextOverflow.Ellipsis) },
            text = { Text(when {
                target != null -> "This player will lose access to the group chat."
                owner -> "This permanently deletes the group and its messages for everyone. You cannot undo this."
                else -> "You will need an invitation to rejoin."
            }) },
            confirmButton = { TextButton(enabled = !state.busy, onClick = {
                cancel()
                when {
                    target != null -> model.removeMember(group.id, target.userId)
                    owner -> {
                        deleting = true
                        model.delete(group.id)
                    }
                    else -> model.leave(group.id)
                }
            }) { Text(action, color = colors.error) } },
            dismissButton = { TextButton(onClick = ::cancel) { Text("Cancel") } })
    }
}
