package com.example.duofinder

import androidx.compose.runtime.Composable

/** Each local web launcher owns a callback page. Android returns to the calling activity. */
enum class Launcher(val callbackPrefix: String) {
    DISCORD("http://localhost:8081/#/callback?result="),
    STEAM("http://localhost:8081/#/callback?result="),
    TOURNAMENT("http://localhost:8083/#/callback?result=")
}

/** Creates the platform callback used to return a game selection to the launcher. */
// The Steam launcher may run on a different local development port.
// Preserve the original return address when the browser omits its referrer.
internal fun Launcher.webCallbackPrefix(referrer: String): String {
    if (this != Launcher.STEAM) return callbackPrefix
    val local = Regex("""http://(localhost|127[.]0[.]0[.]1):([0-9]{1,5})(?:/.*)?""")
        .matchEntire(referrer) ?: return callbackPrefix
    val port = local.groupValues[2].toInt()
    if (port !in 1024..65535 || port == 8080 || port == 8083) return callbackPrefix
    return "http://${local.groupValues[1]}:$port/#/callback?result="
}

@Composable
expect fun rememberResultResponder(launcher: Launcher = Launcher.DISCORD): (String) -> Unit
