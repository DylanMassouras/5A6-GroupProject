package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(groupName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box {
                IconButton(onClick = { showMembers = true }) {
                    Text("\u22EE", style = MaterialTheme.typography.titleLarge)
                }
                DropdownMenu(expanded = showMembers, onDismissRequest = { showMembers = false }) {
                    DropdownMenuItem(
                        text = { Text("Schedule assistant") },
                        onClick = { showMembers = false; showAssistant = true }
                    )
                    DropdownMenuItem(
                        text = { Text("My availability") },
                        onClick = { showMembers = false; showAvailability = true }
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
            if (state.loading) CircularProgressIndicator(Modifier.align(Alignment.Center))
            else if (state.messages.isEmpty() && state.error == null) {
                Text("No messages yet. Say hi!", Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.outline)
            }
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(state.messages, key = { it.id }) { message ->
                    val mine = message.senderId == currentUserId
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (mine) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                if (!mine) Text(
                                    state.names[message.senderId] ?: "Player",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(message.body)
                            }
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
                maxLines = 4,
                modifier = Modifier.weight(1f)
            )
            Button(
                enabled = draft.isNotBlank() && !state.sending,
                onClick = { model.send(draft) { draft = "" } }
            ) { Text("Send") }
        }
    }
}
