package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

/** Pairs an empty state with a hint about how the user can populate the screen. */
@Composable
fun EmptyPanel(icon: String, title: String, hint: String) {
    DuoPanel {
        DuoIcon(icon)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
