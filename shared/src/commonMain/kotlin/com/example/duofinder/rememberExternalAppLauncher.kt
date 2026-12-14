package com.example.duofinder

import androidx.compose.runtime.Composable

/** Opens an external URI through the host platform. Result support depends on the platform. */
@Composable
expect fun rememberExternalAppLauncher(
    onResult: ((String) -> Unit)? = null
): (uriString: String) -> Unit
