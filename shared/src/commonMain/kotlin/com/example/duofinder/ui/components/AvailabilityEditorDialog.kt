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
import com.example.duofinder.scheduling.*
import kotlinx.coroutines.launch

private const val MinutesPerDay = 24 * 60
private val BlockLabels = (0 until MinutesPerDay / BlockMinutes).map { index ->
    val startMinute = index * BlockMinutes
    formatMinute(startMinute).replace(" ", "")
}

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
