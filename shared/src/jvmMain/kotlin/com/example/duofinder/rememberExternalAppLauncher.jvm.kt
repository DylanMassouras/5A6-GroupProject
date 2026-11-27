package com.example.duofinder

import androidx.compose.runtime.Composable
import java.awt.Desktop
import java.net.URI

@Composable
actual fun rememberExternalAppLauncher(
    onResult: ((String) -> Unit)?
): (uriString: String) -> Unit {
    return { uriString ->
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI(uriString))
                onResult?.invoke("Success")
            } else {
                onResult?.invoke("Desktop browse not supported")
            }
        } catch (e: Exception) {
            onResult?.invoke("Error: ${e.message}")
        }
    }
}
