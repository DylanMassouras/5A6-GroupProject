package com.example.duofinder

import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.navigation.ExternalUriHandler
import com.example.duofinder.navigation.RouterDeepLinkResolver
import kotlin.test.*

class DeepLinkTest {
    @Test fun steamReturnOnlyForSteamShortcuts() {
        val resolver = RouterDeepLinkResolver()
        try {
            for (base in listOf("duofinder://app/", "http://localhost:8080/#/")) {
                for (path in listOf("sessions", "friends", "create-session")) {
                    val link = "$base$path?source=steam"
                    ExternalUriHandler.onNewUri(link)
                    assertTrue(ExternalUriHandler.fromSteam)
                    assertNotNull(resolver.resolve(link))
                    assertEquals(resolver.resolve(base + path), resolver.resolve(link))
                }
                ExternalUriHandler.onNewUri(base + "steam?sendResult=true&game=UG9ydGFsIDI")
                assertTrue(ExternalUriHandler.fromSteam)
                ExternalUriHandler.onNewUri(base + "discord?sendResult=true")
                assertFalse(ExternalUriHandler.fromSteam)
            }
        } finally {
            ExternalUriHandler.listener = {}
            ExternalUriHandler.listener = null
        }
    }

    @Test fun receivesSteamTitle() {
        val resolver = RouterDeepLinkResolver()
        for (base in listOf("duofinder://app/", "http://localhost:8080/#/")) {
            val link = base + "steam?sendResult=true&game="
            assertEquals(AppRoute.SteamGame(true, "Duo & Co. #2"), resolver.resolve(link + "RHVvICYgQ28uICMy")?.last())
            assertNull(resolver.resolve(link + "%%%"))
        }
    }

    @Test
    fun returnRequestResolvesOnAndroidAndWeb() {
        val resolver = RouterDeepLinkResolver()
        val expected = listOf(AppRoute.GameBrowserScreen, AppRoute.DiscordGame(true))
        assertEquals(expected, resolver.resolve("duofinder://app/discord?sendResult=true"))
        assertEquals(expected, resolver.resolve("http://localhost:8080/#/discord?sendResult=true"))
        assertEquals(listOf(AppRoute.GameBrowserScreen, AppRoute.DiscordGame(false)),
            resolver.resolve("duofinder://app/discord?sendResult=false"))
        assertNull(resolver.resolve("http://untrusted.example/#/discord?sendResult=true"))
    }
    @Test
    fun launcherLinksResolveWithHomeBackStack() {
        val resolver = RouterDeepLinkResolver()
        assertEquals(listOf(AppRoute.GameBrowserScreen), resolver.resolve("duofinder://app/home"))
        mapOf("sessions" to AppRoute.PlayerSearchScreen, "players" to AppRoute.FindOthers,
            "profile" to AppRoute.UserCenterScreen()).forEach { (path, route) ->
            assertEquals(listOf(AppRoute.GameBrowserScreen, route), resolver.resolve("duofinder://app/$path"))
        }
        assertNull(resolver.resolve("duofinder://other/profile"))
        assertNull(resolver.resolve("https://app/profile"))
        assertNull(resolver.resolve("duofinder://app/unknown"))
    }

    @Test
    fun coldAndWarmLinksAreDeliveredOnce() {
        ExternalUriHandler.listener = null
        val received = mutableListOf<String>()
        try {
            ExternalUriHandler.onNewUri("duofinder://app/sessions")
            ExternalUriHandler.listener = { received.add(it) }
            ExternalUriHandler.onNewUri("duofinder://app/profile")
            ExternalUriHandler.listener = null
            ExternalUriHandler.listener = { received.add(it) }
            assertEquals(listOf("duofinder://app/sessions", "duofinder://app/profile"), received)
        } finally {
            ExternalUriHandler.listener = null
        }
    }
}
