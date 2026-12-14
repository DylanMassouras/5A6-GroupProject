package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.Game
import com.example.duofinder.ui.components.GamePicker

/** Displays the editable draft. A null start delay keeps the session's original start time. */
@Composable
internal fun SessionEditFields(
    sessionId: String,
    gameName: String,
    platform: String,
    startInMinutes: Int?,
    capacityText: String,
    minimumCapacity: Int,
    validCapacity: Boolean,
    description: String,
    saving: Boolean,
    error: String?,
    onGameChange: (Game) -> Unit,
    onPlatformChange: (String) -> Unit,
    onStartChange: (Int?) -> Unit,
    onCapacityChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Text("Selected game: $gameName")
        GamePicker(
            pickerKey = "edit-session-game-${sessionId}",
            selectedNames = listOf(gameName),
            onSelect = { game ->
                if (!saving) {
                    onGameChange(game)
                }
            }
        )

        OutlinedTextField(
            value = platform,
            onValueChange = onPlatformChange,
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
                onClick = {
                    val newStart = if (startInMinutes == minutes) null else minutes
                    onStartChange(newStart)
                },
                label = { Text(label) },
                enabled = !saving
            )
        }

        OutlinedTextField(
            value = capacityText,
            onValueChange = onCapacityChange,
            label = {
                Text("Capacity")
            },
            supportingText = {
                Text("Capacity includes the host and current players (minimum $minimumCapacity).")
            },
            isError = !validCapacity,
            enabled = !saving,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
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
}
