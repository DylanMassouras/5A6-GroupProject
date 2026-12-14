package com.example.duofinder.notifications

import androidx.compose.runtime.Composable

/** Shows an operating-system notification. Platforms without support ignore the call. */
interface SystemNotifier {
    fun notify(title: String, body: String)
}

/** Returns the platform notification implementation for the current composition. */
@Composable
expect fun rememberSystemNotifier(): SystemNotifier

/** The chat currently on screen; its messages are not announced. */
object ActiveChat {
    var groupId: String? = null
}
