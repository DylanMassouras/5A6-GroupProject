package com.example.duofinder

import androidx.compose.runtime.Composable
import java.awt.Desktop
import java.net.URI
import java.net.URLEncoder

/** Creates the platform callback used to return a game selection to the launcher. */
@Composable
actual fun rememberResultResponder(launcher: Launcher): (String) -> Unit = { result ->
    val encoded = URLEncoder.encode(result, "UTF-8").replace("+", "%20")
    Desktop.getDesktop().browse(URI(launcher.callbackPrefix + encoded))
}
