package com.example.duofinder.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Day 34: retain a cold-start link until Compose attaches its listener.
object ExternalUriHandler {
    var fromSteam by androidx.compose.runtime.mutableStateOf(false)
        private set

    private var cached: String? = null
    var listener: ((String) -> Unit)? = null
        set(value) {
            field = value
            if (value != null) {
                val pending = cached
                cached = null
                pending?.let(value)
            }
        }

    fun startWithoutLink() {
        cached = null
        fromSteam = false
    }

    fun onNewUri(uri: String) {
        val path = uri.removePrefix("http://localhost:8080/#/").removePrefix("duofinder://app/")
        fromSteam = path.startsWith("steam?") || path in setOf(
            "sessions?source=steam", "create-session?source=steam", "friends?source=steam"
        )
        cached = uri
        listener?.let { callback ->
            cached = null
            callback(uri)
        }
    }
}
