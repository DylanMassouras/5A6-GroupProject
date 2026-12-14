package com.example.duofinder

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

/** Starts observing browser links before mounting the shared Compose application. */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    observeBrowserLinks()
    ComposeViewport {
        App()
    }
}

/** Forwards the initial browser location and subsequent history changes to shared navigation. */
expect fun observeBrowserLinks()
