package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.report.ReportCategory
import com.example.duofinder.di.AppModule
import kotlinx.coroutines.launch

/** Form for reporting a user for a policy violation. */
@Composable
fun ReportUserDialog(
    userId: String,
    userName: String,
    onDismiss: () -> Unit,
    onReported: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var category by remember { mutableStateOf(ReportCategory.Harassment) }
    var description by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }

    if (sent) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Report submitted") },
            text = { Text("Thanks. Our moderators will review your report.") },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text("Report $userName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ReportCategory.entries.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = category == option, onClick = { category = option })
                        Text(option.label)
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 1000) description = it },
                    label = { Text("Description (optional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !sending,
                onClick = {
                    sending = true
                    error = null
                    scope.launch {
                        AppModule.reportRepository.reportUser(userId, category, description)
                            .onSuccess {
                                sent = true
                                onReported()
                            }
                            .onFailure { error = "Could not submit the report. Try again." }
                        sending = false
                    }
                }
            ) { Text(if (sending) "Sending…" else "Submit") }
        },
        dismissButton = { TextButton(enabled = !sending, onClick = onDismiss) { Text("Cancel") } }
    )
}
