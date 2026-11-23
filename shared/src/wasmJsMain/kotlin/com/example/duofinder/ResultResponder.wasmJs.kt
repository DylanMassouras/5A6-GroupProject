@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.duofinder

import androidx.compose.runtime.Composable

@JsFun("(value) => { window.location.href = 'http://localhost:8081/#/callback?result=' + encodeURIComponent(value); }")
private external fun returnToLauncher(value: String)

@Composable
actual fun rememberResultResponder(): (String) -> Unit = ::returnToLauncher

