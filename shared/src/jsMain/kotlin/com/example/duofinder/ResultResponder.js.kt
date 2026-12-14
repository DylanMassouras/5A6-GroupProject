package com.example.duofinder

import androidx.compose.runtime.Composable
import web.window.window

private external fun encodeURIComponent(value: String): String

/** Creates the platform callback used to return a game selection to the launcher. */
@Composable
actual fun rememberResultResponder(): (String) -> Unit = { result ->
    window.location.href = "http://localhost:8081/#/callback?result=${encodeURIComponent(result)}"
}
