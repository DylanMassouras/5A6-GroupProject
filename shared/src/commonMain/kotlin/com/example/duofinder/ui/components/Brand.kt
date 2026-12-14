package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Combines the DuoFinder mark and wordmark for the navigation and account screens. */
@Composable
fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        DuoIcon("DuoFinder")
        Spacer(Modifier.width(5.dp))
        Text("Duo", style = MaterialTheme.typography.titleLarge)
        Text("Finder", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    }
}
