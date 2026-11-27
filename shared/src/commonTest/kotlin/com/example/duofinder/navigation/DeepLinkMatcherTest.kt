package com.example.duofinder.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeepLinkMatcherTest {

    @Test
    fun testMatchLogin() {
        assertEquals(AppRoute.Login, matchDeepLink("duofinder://login"))
        assertEquals(AppRoute.Login, matchDeepLink("https://duofinder.example.com/login"))
        assertEquals(AppRoute.Login, matchDeepLink("https://duofinder.example.com/login/"))
    }

    @Test
    fun testMatchRegister() {
        assertEquals(AppRoute.Register, matchDeepLink("duofinder://register"))
        assertEquals(AppRoute.Register, matchDeepLink("https://duofinder.example.com/register"))
    }

    @Test
    fun testMatchGames() {
        assertEquals(AppRoute.GameBrowserScreen, matchDeepLink("duofinder://games"))
        assertEquals(AppRoute.GameBrowserScreen, matchDeepLink("https://duofinder.example.com/games"))
    }

    @Test
    fun testMatchSessions() {
        assertEquals(AppRoute.PlayerSearchScreen, matchDeepLink("duofinder://sessions"))
        assertEquals(AppRoute.PlayerSearchScreen, matchDeepLink("https://duofinder.example.com/sessions"))
    }

    @Test
    fun testMatchNotifications() {
        assertEquals(AppRoute.Notifications, matchDeepLink("duofinder://notifications"))
        assertEquals(AppRoute.Notifications, matchDeepLink("https://duofinder.example.com/notifications"))
    }

    @Test
    fun testMatchFindOthers() {
        assertEquals(AppRoute.FindOthers, matchDeepLink("duofinder://find-others"))
        assertEquals(AppRoute.FindOthers, matchDeepLink("https://duofinder.example.com/find-others"))
    }

    @Test
    fun testMatchCreateSession() {
        assertEquals(AppRoute.CreateSession, matchDeepLink("duofinder://create-session"))
        assertEquals(AppRoute.CreateSession, matchDeepLink("https://duofinder.example.com/create-session"))
    }

    @Test
    fun testMatchRequestDetailsPath() {
        val expected = AppRoute.RequestDetails("req_12345")
        assertEquals(expected, matchDeepLink("duofinder://requests/req_12345"))
        assertEquals(expected, matchDeepLink("https://duofinder.example.com/requests/req_12345"))
    }

    @Test
    fun testMatchRequestDetailsQuery() {
        val expected = AppRoute.RequestDetails("req_999")
        assertEquals(expected, matchDeepLink("duofinder://requests?requestId=req_999"))
        assertEquals(expected, matchDeepLink("https://duofinder.example.com/requests?requestId=req_999"))
    }

    @Test
    fun testMatchProfileAndFriendsList() {
        assertEquals(AppRoute.UserCenterScreen(0), matchDeepLink("duofinder://profile"))
        assertEquals(AppRoute.UserCenterScreen(0), matchDeepLink("https://duofinder.example.com/profile"))
        assertEquals(AppRoute.UserCenterScreen(1), matchDeepLink("duofinder://friends"))
        assertEquals(AppRoute.UserCenterScreen(1), matchDeepLink("https://duofinder.example.com/friends"))
        assertEquals(AppRoute.UserCenterScreen(2), matchDeepLink("duofinder://groups"))
        assertEquals(AppRoute.UserCenterScreen(2), matchDeepLink("https://duofinder.example.com/groups"))
    }

    @Test
    fun testInvalidOrUnknownDeepLinks() {
        assertNull(matchDeepLink(null))
        assertNull(matchDeepLink(""))
        assertNull(matchDeepLink("   "))
        assertNull(matchDeepLink("duofinder://unknown-route"))
        assertNull(matchDeepLink("https://google.com"))
    }
}
