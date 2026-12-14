package com.example.duofinder

import androidx.compose.runtime.Composable
import kotlinx.browser.window

/** Opens an external URI through the host platform. Result support depends on the platform. */
@Composable
actual fun rememberExternalAppLauncher(
    onResult: ((String) -> Unit)?
): (uriString: String) -> Unit {
    return { uriString ->
        try {
            window.open(uriString, "_blank")
            onResult?.invoke("Success")
        } catch (e: Exception) {
            onResult?.invoke("Error: ${e.message}")
        }
    }
}
