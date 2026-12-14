package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import com.example.duofinder.data.UserProfileData

/** Keeps suggested introductions in the editable profile draft until the user saves the profile. */
@Composable
internal fun IntroductionEditor(
    profile: UserProfileData,
    text: String,
    onChange: (String) -> Unit,
    enabled: Boolean
) {
    var showAssistant by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        IntroductionField(text, onChange, "Introduction (optional)", enabled)
        Text("Other players can read this on your profile.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { showAssistant = true }, enabled = enabled) {
            Text("Suggest an introduction")
        }
    }
    if (showAssistant) {
        IntroductionDialog(
            profile = profile,
            onDismiss = { showAssistant = false },
            onUse = {
                onChange(it)
                showAssistant = false
            }
        )
    }
}
