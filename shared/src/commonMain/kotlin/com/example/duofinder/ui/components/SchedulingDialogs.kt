package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.availability.AvailabilityRepository
import com.example.duofinder.data.availability.SchedulingAssistant
import com.example.duofinder.scheduling.*
import kotlinx.coroutines.launch

private val BlockLabels = (0 until 24 / (BlockMinutes / 60)).map { formatMinute(it * BlockMinutes).replace(" ", "") }

/** Weekly availability picker in two-hour blocks. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvailabilityEditorDialog(
    userId: String,
    repository: AvailabilityRepository,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var blocks by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        repository.myAvailability()
            .onSuccess { blocks = windowsToBlocks(it) }
            .onFailure { error = it.message ?: "Could not load availability." }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("My availability") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Tap the times you are usually free to play. Group members can use this to find a time together.",
                    style = MaterialTheme.typography.bodySmall
                )
                if (loading) CircularProgressIndicator()
                DayNames.forEachIndexed { day, name ->
                    Text(name, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        BlockLabels.forEachIndexed { block, label ->
                            val key = day to block
                            FilterChip(
                                selected = key in blocks,
                                onClick = { blocks = if (key in blocks) blocks - key else blocks + key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                enabled = !loading && !saving,
                onClick = {
                    saving = true
                    scope.launch {
                        repository.saveMyAvailability(mergeBlocks(userId, blocks))
                            .onSuccess { onDismiss() }
                            .onFailure { error = it.message ?: "Could not save availability." }
                        saving = false
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/** Suggests the best shared times for a group and posts a proposal to its chat. */
@Composable
fun SchedulingAssistantDialog(
    groupId: String,
    groupName: String,
    memberIds: List<String>,
    names: Map<String, String>,
    availability: AvailabilityRepository,
    assistant: SchedulingAssistant,
    sendToChat: suspend (String) -> Result<Unit>,
    onCreateSession: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var slots by remember { mutableStateOf<List<SuggestedSlot>>(emptyList()) }
    var missing by remember { mutableStateOf<List<String>>(emptyList()) }
    var proposal by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }

    fun fallback(list: List<SuggestedSlot>): String {
        val best = list.first()
        val who = if (best.everyone) "everyone" else best.userIds.joinToString { names[it] ?: "Player" }
        val backup = list.getOrNull(1)?.let { " Backup: ${it.label()}." }.orEmpty()
        return "Proposed time for $groupName: ${best.label()} ($who).$backup"
    }

    LaunchedEffect(groupId) {
        availability.groupAvailability(groupId)
            .onSuccess { windows ->
                missing = memberIds.filter { id -> windows.none { it.userId == id } }
                    .map { names[it] ?: "Player" }
                val found = findOverlaps(windows, memberIds)
                slots = found
                if (found.isNotEmpty()) {
                    proposal = assistant.propose(groupName, found, names).getOrNull() ?: fallback(found)
                }
            }
            .onFailure { error = it.message ?: "Could not load availability." }
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scheduling assistant") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (loading) CircularProgressIndicator()
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (!loading && error == null && slots.isEmpty()) {
                    Text("No overlapping free time found for this group yet.")
                    Text(
                        "You can still schedule a session manually.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                slots.forEachIndexed { index, slot ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = selected == index, onClick = { selected = index })
                        Column {
                            Text(slot.label(), fontWeight = FontWeight.Bold)
                            Text(
                                if (slot.everyone) "Everyone is free"
                                else slot.userIds.joinToString { names[it] ?: "Player" } + " free",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                if (slots.isNotEmpty()) {
                    proposal?.let {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Text(it, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (missing.isNotEmpty()) {
                    Text(
                        "No availability from: ${missing.joinToString()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                if (sent) Text("Proposal sent to the group chat.", color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            if (slots.isNotEmpty()) {
                Button(
                    enabled = !sending && !sent,
                    onClick = {
                        val chosen = slots[selected.coerceIn(slots.indices)]
                        val text = if (selected == 0) proposal ?: fallback(slots)
                        else "Proposed time for $groupName: ${chosen.label()}."
                        sending = true
                        scope.launch {
                            sendToChat(text)
                                .onSuccess { sent = true }
                                .onFailure { error = it.message ?: "Could not send the proposal." }
                            sending = false
                        }
                    }
                ) { Text("Send to group") }
            } else {
                Button(onClick = { onDismiss(); onCreateSession() }) { Text("Create session manually") }
            }
        },
        dismissButton = {
            Row {
                if (slots.isNotEmpty()) TextButton(onClick = { onDismiss(); onCreateSession() }) { Text("Manual") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
