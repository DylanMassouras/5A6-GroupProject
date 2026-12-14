package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.duofinder.data.profile.*
import com.example.duofinder.models.*

/** Uses the same introduction validator for manual edits and generated suggestions. */
@Composable
internal fun IntroductionField(text: String, onChange: (String) -> Unit, label: String, enabled: Boolean = true) {
    val error = introductionError(text)
    OutlinedTextField(
        value = text,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        minLines = 3,
        maxLines = 6,
        isError = error != null,
        supportingText = { Text(error ?: "${text.length} / $IntroductionLimit") }
    )
}
