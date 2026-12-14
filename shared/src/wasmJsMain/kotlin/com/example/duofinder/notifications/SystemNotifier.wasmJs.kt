package com.example.duofinder.notifications

import androidx.compose.runtime.Composable

// Browser notifications need a permission flow; web relies on the in-app hub for now.
/** Returns the platform notification implementation for the current composition. */
@Composable
actual fun rememberSystemNotifier(): SystemNotifier = object : SystemNotifier {
    override fun notify(title: String, body: String) = Unit
}
