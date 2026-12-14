package com.example.duofinder

import com.example.duofinder.navigation.ExternalUriHandler
import kotlinx.browser.window

/** Forwards the initial browser location and subsequent history changes to shared navigation. */
actual fun observeBrowserLinks() {
    ExternalUriHandler.onNewUri(window.location.href)
    window.addEventListener("hashchange", { ExternalUriHandler.onNewUri(window.location.href) })
    window.addEventListener("popstate", { ExternalUriHandler.onNewUri(window.location.href) })
}
