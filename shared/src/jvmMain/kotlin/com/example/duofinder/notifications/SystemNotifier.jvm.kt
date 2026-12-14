package com.example.duofinder.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage

/** Returns the platform notification implementation for the current composition. */
@Composable
actual fun rememberSystemNotifier(): SystemNotifier = remember { DesktopSystemNotifier() }

private class DesktopSystemNotifier : SystemNotifier {
    private val trayIcon: TrayIcon? by lazy {
        if (!SystemTray.isSupported()) return@lazy null
        runCatching {
            TrayIcon(BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), "DuoFinder")
                .also { SystemTray.getSystemTray().add(it) }
        }.getOrNull()
    }

    override fun notify(title: String, body: String) {
        trayIcon?.displayMessage(title, body, TrayIcon.MessageType.INFO)
    }
}
