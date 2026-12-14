package com.example.duofinder.navigation

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.serializer

// Day 34: resolve external URIs into existing type-safe navigation keys.
class RouterDeepLinkResolver {
    private val matchers: List<DeepLinkMatcher<*, *>> = listOf(
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/discord?sendResult={sendResult}"),
            serializer = serializer<AppRoute.DiscordGame>()
        ),
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/tournament?sendResult={sendResult}"),
            serializer = serializer<AppRoute.TournamentGame>()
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
        val normalized = if (uri.startsWith("http://localhost:8080/#/"))
            uri.replaceFirst("http://localhost:8080/#/", "duofinder://app/") else uri
        val request = DeepLinkRequest(uri = normalized)
        for (matcher in matchers) {
            val target = matcher.match(request)?.key as? AppRoute ?: continue
            // Android Back should cancel the picker and return directly to Tournament Check-in.
            if (target is AppRoute.TournamentGame && target.sendResult) return listOf(target)
            return if (target == AppRoute.GameBrowserScreen) listOf(target)
            else listOf(AppRoute.GameBrowserScreen, target)
        }
        return null
    }
}
