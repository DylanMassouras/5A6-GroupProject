package com.example.duofinder

import androidx.navigation3.runtime.NavKey
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.RouterDeepLinkResolver as LauncherLinkResolver
import com.example.duofinder.navigation.matchDeepLink

/**
 * Deep link resolver for DuoFinder.
 * Resolves launcher links and the original in-app links for a new DuoFinder window.
 */
class RouterDeepLinkResolver {
    private val launcherLinks by lazy { LauncherLinkResolver() }

    /**
     * Resolves an incoming [uriString] into a list of [NavKey]s forming a synthetic back stack.
     *
     * @param uriString The URI string to resolve (e.g. `"duofinder://requests/req_123"`).
     * @return A list of [NavKey] representing the back stack, or `null` if the URI does not match any route.
     */
    fun resolve(uriString: String?): List<NavKey>? {
        if (uriString?.startsWith("duofinder://app/") == true) {
            return launcherLinks.resolve(uriString)
        }
        val targetKey = matchDeepLink(uriString) ?: return null
        return if (targetKey == AppRoute.GameBrowserScreen) {
            listOf(AppRoute.GameBrowserScreen)
        } else {
            listOf(AppRoute.GameBrowserScreen, targetKey)
        }
    }
}
