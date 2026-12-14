package com.example.duofinder.ui.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.duofinder.data.LocalRequestProvider
import com.example.duofinder.models.GroupRequest
import kotlin.time.Clock
import kotlinx.coroutines.launch

/**
 * Edits an active session without allowing capacity below the current roster size, including the
 * host.
 */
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

    val minimumCapacity = maxOf(2, request.playerCount)
    val validCapacity: Boolean

    if (capacity == null) {
        validCapacity = false
    } else if (capacity < minimumCapacity) {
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
        saveButtonText = "Save changes"
    }

    AlertDialog(
        onDismissRequest = {
            if (!saving) {
                onDismiss()
            }
        },
        title = {
            Text("Edit lobby")
        },
        text = {
            SessionEditFields(
                sessionId = request.id,
                gameName = gameName,
                platform = platform,
                startInMinutes = startInMinutes,
                capacityText = capacityText,
                minimumCapacity = minimumCapacity,
                validCapacity = validCapacity,
                description = description,
                saving = saving,
                error = error,
                onGameChange = { game ->
                    gameName = game.name
                    imageUrl = game.imageUrl.orEmpty()
                },
                onPlatformChange = { platform = it },
                onStartChange = { startInMinutes = it },
                onCapacityChange = { capacityText = it },
                onDescriptionChange = { description = it }
            )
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
                            "Allow room for the host and at least one other player."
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
                                    error = when (result.exceptionOrNull()?.message) {
                                        "Choose a future start time." -> "Choose a future start time."
                                        "Capacity cannot be smaller than the current roster." ->
                                            "Increase capacity to fit everyone in the lobby."
                                        else -> "Could not update the lobby. Check the start time and try again."
                                    }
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
