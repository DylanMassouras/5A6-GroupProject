package com.example.duofinder

import com.example.duofinder.navigation.AppRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RouterDeepLinkResolverTest {

    private val resolver = RouterDeepLinkResolver()

    @Test
    fun testResolveMainScreen() {
        val stack = resolver.resolve("duofinder://games")
        assertEquals(listOf(AppRoute.GameBrowserScreen), stack)
    }

    @Test
    fun testResolveRequestDetailsSyntheticBackStack() {
        val stack = resolver.resolve("duofinder://requests/req_456")
        val expected = listOf(
            AppRoute.GameBrowserScreen,
            AppRoute.RequestDetails("req_456")
        )
        assertEquals(expected, stack)
    }

    @Test
    fun testResolveFriendsSyntheticBackStack() {
        val stack = resolver.resolve("https://duofinder.example.com/friends")
        val expected = listOf(
            AppRoute.GameBrowserScreen,
            AppRoute.UserCenterScreen(1)
        )
        assertEquals(expected, stack)
    }

    @Test
    fun testResolveUnknownLinkReturnsNull() {
        assertNull(resolver.resolve(null))
        assertNull(resolver.resolve(""))
        assertNull(resolver.resolve("duofinder://invalid"))
    }
}
