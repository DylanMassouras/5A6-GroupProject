package com.example.duofinder.navigation

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.serializer
import kotlin.io.encoding.Base64

/** Maps a supported incoming URI to the navigation stack the app should display. */
class RouterDeepLinkResolver {
    private val matchers: List<DeepLinkMatcher<*, *>> = listOf(
        UriDeepLinkMatcher(
            uriPattern = DeepLinkUri("duofinder://app/steam?sendResult={sendResult}"),
            serializer = serializer<AppRoute.SteamGame>()
        ),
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
        val browserPrefix = "http://localhost:8080/#/"
        val normalized = if (uri.startsWith(browserPrefix)) {
            uri.replaceFirst(browserPrefix, "duofinder://app/")
        } else {
            uri
        }
        val steamPrefix = "duofinder://app/steam?sendResult=true&game="
        if (normalized.startsWith(steamPrefix)) {
            val payload = normalized.removePrefix(steamPrefix)
            if (payload.length !in 1..536) return null
            val game = try {
                Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
                    .decode(payload).decodeToString(throwOnInvalidSequence = true).trim()
            } catch (_: Exception) {
                return null
            }
            if (game.isBlank() || game.length > 100 || game.any { it.isISOControl() }) return null
            return listOf(AppRoute.GameBrowserScreen, AppRoute.SteamGame(true, game))
        }
        when (normalized) {
            "duofinder://app/friends" -> return listOf(AppRoute.GameBrowserScreen, AppRoute.UserCenterScreen(1))
            "duofinder://app/create-session" -> return listOf(AppRoute.GameBrowserScreen, AppRoute.CreateSession)
        }
        val request = DeepLinkRequest(uri = normalized)
        for (matcher in matchers) {
            val target = matcher.match(request)?.key as? AppRoute ?: continue
            // Back cancels the picker and returns to Tournament Check-in.
            if (target is AppRoute.TournamentGame && target.sendResult) return listOf(target)
            if (target == AppRoute.GameBrowserScreen) {
                return listOf(target)
            }
            return listOf(AppRoute.GameBrowserScreen, target)
        }
        return null
    }
}
