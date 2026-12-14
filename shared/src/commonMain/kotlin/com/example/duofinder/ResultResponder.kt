package com.example.duofinder

import androidx.compose.runtime.Composable

/** Creates the platform callback used to return a game selection to the launcher. */
@Composable
expect fun rememberResultResponder(): (String) -> Unit
