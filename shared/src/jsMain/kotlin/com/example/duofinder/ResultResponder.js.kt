package com.example.duofinder

import androidx.compose.runtime.Composable
import web.dom.document
import web.window.window

private external fun encodeURIComponent(value: String): String

@Composable
actual fun rememberResultResponder(launcher: Launcher): (String) -> Unit = { result ->
    window.location.href = launcher.webCallbackPrefix(document.referrer) + encodeURIComponent(result)
}
