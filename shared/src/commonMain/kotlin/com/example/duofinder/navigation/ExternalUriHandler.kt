package com.example.duofinder.navigation

/**
 * Holds a link received before the navigation listener is attached and delivers it when the
 * listener becomes available.
 */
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
