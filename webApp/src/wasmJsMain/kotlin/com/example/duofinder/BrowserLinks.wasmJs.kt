@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.duofinder

import com.example.duofinder.navigation.ExternalUriHandler

@JsFun("(callback) => { const send = () => callback(window.location.href); send(); window.addEventListener('hashchange', send); window.addEventListener('popstate', send); }")
private external fun listen(callback: (String) -> Unit)

/** Forwards the initial browser location and subsequent history changes to shared navigation. */
actual fun observeBrowserLinks() { listen { ExternalUriHandler.onNewUri(it) } }
