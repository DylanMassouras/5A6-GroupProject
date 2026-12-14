package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import com.example.duofinder.ui.components.EmptyPanel
import com.example.duofinder.ui.components.ProfileImageRender
import kotlin.time.Clock
import kotlin.time.Instant
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.ui.components.AvailabilityEditorDialog
import com.example.duofinder.ui.components.SchedulingAssistantDialog
import com.example.duofinder.viewmodels.GroupChatViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val MessageLimit = 1000

/**
 * Subscribes while the conversation is visible. Marks it active to suppress duplicate
 * notifications and clears that marker on disposal.
 */
@Composable
fun GroupChatScreen(
    groupId: String,
    groupName: String,
    currentUserId: String?,
    onOpenProfile: (String, String) -> Unit = { _, _ -> },
    onCreateSession: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (currentUserId == null) {
        Text("Log in to use group chat.", modifier.padding(16.dp))
        return
    }
    val model = viewModel(key = "group-chat-$groupId-$currentUserId") {
        GroupChatViewModel(
            groupId, AppModule.groupMessageRepository, AppModule.groupRepository,
            AppModule.profileRepository, currentUserId
        )
    }
    val state by model.state.collectAsState()
    val listState = rememberLazyListState()
    var draft by rememberSaveable { mutableStateOf("") }
    var showMembers by rememberSaveable { mutableStateOf(false) }
    var showAvailability by rememberSaveable { mutableStateOf(false) }
    var showAssistant by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(groupId) {
        com.example.duofinder.notifications.ActiveChat.groupId = groupId
        onDispose {
            if (com.example.duofinder.notifications.ActiveChat.groupId == groupId) {
                com.example.duofinder.notifications.ActiveChat.groupId = null
            }
        }
    }

    LaunchedEffect(model, groupId) {
        while (isActive) {
            try {
                AppModule.sessionRealtime.listenForGroupMessages(groupId) { model.refresh() }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                delay(5_000)
            }
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    val memberIds = (listOfNotNull(state.ownerId) + state.memberIds).distinct()

    Column(modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileImageRender(groupName, size = 42.dp)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(groupName, style = MaterialTheme.typography.titleLarge)
                if (memberIds.isNotEmpty()) Text(
                    if (memberIds.size == 1) "1 member" else "${memberIds.size} members",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { showMembers = true }) {
                    Text("\u22EE", style = MaterialTheme.typography.titleLarge)
                }
                DropdownMenu(expanded = showMembers, onDismissRequest = { showMembers = false }) {
                    DropdownMenuItem(
                        text = { Text("Schedule assistant") },
                        onClick = {
                            showMembers = false
                            showAssistant = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("My availability") },
                        onClick = {
                            showMembers = false
                            showAvailability = true
                        }
                    )
                    HorizontalDivider()
                    Text(
                        "Members (${memberIds.size})",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    memberIds.forEach { id ->
                        val name = if (id == currentUserId) "You" else state.names[id] ?: "Player"
                        DropdownMenuItem(
                            leadingIcon = {
                                ProfileImageRender(
                                    userName = state.names[id] ?: name,
                                    size = 32.dp,
                                    avatarUrl = state.avatarUrls[id]
                                )
                            },
                            text = { Text(if (id == state.ownerId) "$name (owner)" else name) },
                            onClick = {
                                showMembers = false
                                if (id != currentUserId) onOpenProfile(id, name)
                            }
                        )
                    }
                }
            }
        }

        if (showAvailability) AvailabilityEditorDialog(
            currentUserId, AppModule.availabilityRepository, onDismiss = { showAvailability = false }
        )
        if (showAssistant) SchedulingAssistantDialog(
            groupId = groupId,
            groupName = groupName,
            memberIds = memberIds,
            names = state.names + (currentUserId to "You"),
            availability = AppModule.availabilityRepository,
            assistant = AppModule.schedulingAssistant,
            sendToChat = { body -> AppModule.groupMessageRepository.sendMessage(groupId, body).map { model.refresh() } },
            onCreateSession = onCreateSession,
            onDismiss = { showAssistant = false }
        )

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = model::refresh) { Text("Retry") }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (state.loading && state.messages.isEmpty()) CircularProgressIndicator(Modifier.align(Alignment.Center))
            else if (state.messages.isEmpty() && state.error == null) {
                EmptyPanel("Chats", "Start the conversation", "Suggest a game or ask when everyone is free.")
            }
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(state.messages, key = { it.id }) { message ->
                    val mine = message.senderId == currentUserId
                    val sender = if (mine) "You" else state.names[message.senderId] ?: "Player"
                    val timestamp = remember(message.createdAt) {
                        runCatching {
                            formatLocalStart(Instant.parse(message.createdAt).toEpochMilliseconds(),
                                Clock.System.now().toEpochMilliseconds())
                        }.getOrNull()
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProfileImageRender(
                            userName = state.names[message.senderId] ?: sender,
                            size = 38.dp,
                            avatarUrl = state.avatarUrls[message.senderId],
                            modifier = Modifier.clickable(enabled = !mine) {
                                onOpenProfile(message.senderId, sender)
                            }
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(sender, style = MaterialTheme.typography.labelLarge,
                                    color = if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
                                if (timestamp != null) Text(timestamp, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(message.body, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= MessageLimit) draft = it },
                placeholder = { Text("Message the group") },
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                maxLines = 4,
                modifier = Modifier.weight(1f)
            )
            Button(
                enabled = draft.isNotBlank() && !state.sending,
                onClick = { model.send(draft) { draft = "" } }
            ) { Text(if (state.sending) "Sending…" else "Send") }
        }
    }
}
