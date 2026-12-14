package com.example.duofinder.navigation

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.serializer

/** Maps a supported incoming URI to the navigation stack the app should display. */
class RouterDeepLinkResolver {
    private val matchers: List<DeepLinkMatcher<*, *>> = listOf(
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/discord?sendResult={sendResult}"),
            serializer = serializer<AppRoute.DiscordGame>()
        ),
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/home"),
            serializer = serializer<AppRoute.GameBrowserScreen>()
        ),
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/sessions"),
            serializer = serializer<AppRoute.PlayerSearchScreen>()
        ),
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/chats"),
            serializer = serializer<AppRoute.ChatsScreen>()
        ),
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/players"),
            serializer = serializer<AppRoute.FindOthers>()
        ),
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/profile"),
            serializer = serializer<AppRoute.UserCenterScreen>()
        )
    )

    fun resolve(uri: String): List<AppRoute>? {
        val browserPrefix = "http://localhost:8080/#/"
        val normalized = if (uri.startsWith(browserPrefix)) {
            uri.replaceFirst(browserPrefix, "duofinder://app/")
        } else {
            uri
        }
        val request = DeepLinkRequest(uri = normalized)
        for (matcher in matchers) {
            val target = matcher.match(request)?.key as? AppRoute ?: continue
            if (target == AppRoute.GameBrowserScreen) {
                return listOf(target)
            }
            return listOf(AppRoute.GameBrowserScreen, target)
        }
        return null
    }
}
