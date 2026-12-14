package com.example.duofinder

import androidx.compose.runtime.Composable

/** Each local web launcher owns a callback page. Android returns to the calling activity. */
enum class Launcher(val callbackPrefix: String) {
    DISCORD("http://localhost:8081/#/callback?result="),
    TOURNAMENT("http://localhost:8083/#/callback?result=")
}

@Composable
expect fun rememberResultResponder(launcher: Launcher = Launcher.DISCORD): (String) -> Unit
