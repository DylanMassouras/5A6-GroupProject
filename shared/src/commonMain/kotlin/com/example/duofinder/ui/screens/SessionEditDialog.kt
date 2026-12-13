package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.components.GamePicker
import kotlinx.coroutines.launch
import kotlin.time.Clock

@Composable
fun SessionEditDialog(
    request: GroupRequest,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val provider = LocalRequestProvider.current
    val scope = rememberCoroutineScope()

    var capacityText by rememberSaveable(request.id) {
        mutableStateOf(request.capacity.toString())
    }

    var description by rememberSaveable(request.id) {
        mutableStateOf(request.description)
    }

    var gameName by rememberSaveable(request.id) {
        mutableStateOf(request.gameName)
    }

    var imageUrl by rememberSaveable(request.id) {
        mutableStateOf(request.imageUrl)
    }

    var platform by rememberSaveable(request.id) {
        mutableStateOf(request.platform)
    }

    var startInMinutes by rememberSaveable(request.id) {
        mutableStateOf<Int?>(null)
    }

    var saving by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    val capacity = capacityText.toIntOrNull()

    val validCapacity: Boolean

    if (capacity == null) {
        validCapacity = false
    } else if (capacity < maxOf(2, 1 + (request.additionalPlayerCount ?: 0))) {
        validCapacity = false
    } else {
        validCapacity = true
    }

    val canSave: Boolean

    if (saving) {
        canSave = false
    } else {
        canSave = validCapacity && gameName.isNotBlank() && platform.isNotBlank()
    }

    val saveButtonText: String

    if (saving) {
        saveButtonText = "Saving…"
    } else {
        saveButtonText = "Save"
    }

    AlertDialog(
        onDismissRequest = {
            if (!saving) {
                onDismiss()
            }
        },
        title = {
            Text("Edit session")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Selected game: $gameName")
                GamePicker(
                    pickerKey = "edit-session-game-${request.id}",
                    selectedNames = listOf(gameName),
                    onSelect = { game ->
                        if (!saving) {
                            gameName = game.name
                            imageUrl = game.imageUrl ?: ""
                        }
                    }
                )

                OutlinedTextField(
                    value = platform,
                    onValueChange = { platform = it },
                    label = { Text("Platform") },
                    enabled = !saving,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Session starts")
                Text("Keep current start time, or choose a new time from now.")
                listOf(
                    30 to "In 30 minutes",
                    60 to "In 1 hour",
                    120 to "In 2 hours"
                ).forEach { (minutes, label) ->
                    androidx.compose.material3.FilterChip(
                        selected = startInMinutes == minutes,
                        onClick = { startInMinutes = if (startInMinutes == minutes) null else minutes },
                        label = { Text(label) },
                        enabled = !saving
                    )
                }

                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { newCapacityText ->
                        capacityText = newCapacityText
                    },
                    label = {
                        Text("Capacity")
                    },
                    supportingText = {
                        Text("Capacity includes the host and current players (minimum ${maxOf(2, 1 + (request.additionalPlayerCount ?: 0))}).")
                    },
                    isError = !validCapacity,
                    enabled = !saving,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { newDescription ->
                        description = newDescription
                    },
                    label = {
                        Text("Description")
                    },
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth()
                )

                val currentError = error

                if (currentError != null) {
                    Text(
                        text = currentError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    val updatedCapacity = capacity
                    val selectedMinutes = startInMinutes
                    val startTime = if (selectedMinutes == null) {
                        request.sessionStartTime
                    } else {
                        Clock.System.now().toEpochMilliseconds() + selectedMinutes * 60_000L
                    }

                    if (updatedCapacity == null) {
                        error = "Enter a valid capacity."
                    } else if (updatedCapacity < 2) {
                        error =
                            "A groups capacity must be atleast 2 a host and one other."
                    } else if (startTime == null) {
                        error = "This session has no valid start time."
                    } else {
                        scope.launch {
                            saving = true
                            error = null

                            try {
                                val result = provider.updateRequest(
                                    id = request.id,
                                    gameName = gameName.trim(),
                                    platform = platform.trim(),
                                    description = description.trim(),
                                    imageUrl = imageUrl,
                                    sessionStartTime = startTime,
                                    capacity = updatedCapacity
                                )

                                if (result.isSuccess) {
                                    onSaved()
                                } else {
                                    val exception = result.exceptionOrNull()
                                    val errorMessage: String

                                    if (exception == null) {
                                        errorMessage =
                                            "Could not update the session."
                                    } else {
                                        val exceptionMessage = exception.message

                                        if (exceptionMessage == null) {
                                            errorMessage =
                                                "Could not update the session."
                                        } else {
                                            errorMessage = exceptionMessage
                                        }
                                    }

                                    error = errorMessage
                                }
                            } finally {
                                saving = false
                            }
                        }
                    }
                }
            ) {
                Text(saveButtonText)
            }
        },
        dismissButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    onDismiss()
                }
            ) {
                Text("Cancel")
            }
        }
    )
}
