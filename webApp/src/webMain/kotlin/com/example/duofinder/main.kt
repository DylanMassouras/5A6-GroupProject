package com.example.duofinder

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    observeBrowserLinks()
    ComposeViewport {
        App()
    }
}

expect fun observeBrowserLinks()
