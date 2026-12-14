@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.duofinder

import androidx.compose.runtime.Composable

@JsFun("(value) => { window.location.href = 'http://localhost:8081/#/callback?result=' + encodeURIComponent(value); }")
private external fun returnToLauncher(value: String)

/** Creates the platform callback used to return a game selection to the launcher. */
@Composable
actual fun rememberResultResponder(): (String) -> Unit = ::returnToLauncher
