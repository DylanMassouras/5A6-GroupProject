package com.example.duofinder.navigation

// Day 34: retain a cold-start link until Compose attaches its listener.
object ExternalUriHandler {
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

    fun onNewUri(uri: String) {
        cached = uri
        listener?.let { callback ->
            cached = null
            callback(uri)
        }
    }
}
