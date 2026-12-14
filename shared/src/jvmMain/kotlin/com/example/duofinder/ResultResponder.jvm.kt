package com.example.duofinder

import androidx.compose.runtime.Composable
import java.awt.Desktop
import java.net.URI
import java.net.URLEncoder

/** Creates the platform callback used to return a game selection to the launcher. */
@Composable
actual fun rememberResultResponder(): (String) -> Unit = { result ->
    Desktop.getDesktop().browse(URI("http://localhost:8081/#/callback?result=" + URLEncoder.encode(result, "UTF-8").replace("+", "%20")))
}
