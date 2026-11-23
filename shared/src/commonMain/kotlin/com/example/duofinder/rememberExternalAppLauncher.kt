package com.example.duofinder

import androidx.compose.runtime.Composable

@Composable
expect fun rememberExternalAppLauncher(
    onResult: ((String) -> Unit)? = null
): (uriString: String) -> Unit
