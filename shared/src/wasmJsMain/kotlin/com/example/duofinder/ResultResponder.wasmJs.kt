@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.duofinder

import androidx.compose.runtime.Composable

@JsFun("() => document.referrer")
private external fun launcherReferrer(): String

@JsFun("(prefix, value) => { window.location.href = prefix + encodeURIComponent(value); }")
private external fun returnToLauncher(prefix: String, value: String)

@Composable
actual fun rememberResultResponder(launcher: Launcher): (String) -> Unit = { result ->
    returnToLauncher(launcher.webCallbackPrefix(launcherReferrer()), result)
}
