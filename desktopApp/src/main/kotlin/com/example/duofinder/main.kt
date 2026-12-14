package com.example.duofinder

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

/** Opens the desktop window and ends the app when it closes. */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "DuoFinder",
    ) {
        App()
    }
}
