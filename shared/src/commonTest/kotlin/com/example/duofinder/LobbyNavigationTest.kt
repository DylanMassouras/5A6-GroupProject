package com.example.duofinder

import com.example.duofinder.models.GroupRequest
import com.example.duofinder.navigation.*
import kotlin.test.*

class LobbyNavigationTest {
    private val lobby = GroupRequest("42", "host", "Portal 2", "Alex", "PC", "", "")

    @Test fun approvedPlayersEnterTheLobby() {
        assertEquals(AppRoute.Lobby("42"), lobby.sessionDestination("host"))
        assertEquals(AppRoute.RequestDetails("42"), lobby.sessionDestination("guest"))
        assertEquals(AppRoute.RequestDetails("42"), lobby.sessionDestination(null))
        val joined = lobby.copy(memberIds = listOf("guest"))
        assertEquals(AppRoute.Lobby("42"), joined.sessionDestination("guest"))
    }

    @Test fun sessionScreensHighlightFind() {
        for (screen in listOf(AppRoute.CreateSession, AppRoute.RequestDetails("42"), AppRoute.Lobby("42"))) {
            assertEquals(AppRoute.PlayerSearchScreen, screen.bottomTab())
        }
    }

    @Test fun chatAndFriendScreensKeepTheirNavigationTab() {
        assertEquals(AppRoute.UserCenterScreen(2), AppRoute.ChatsScreen.bottomTab())
        assertEquals(AppRoute.UserCenterScreen(2), AppRoute.GroupChat("42", "Duo").bottomTab())
        assertEquals(AppRoute.UserCenterScreen(1), AppRoute.FindOthers.bottomTab())
        assertEquals(AppRoute.UserCenterScreen(), AppRoute.UserCenterScreen(3).bottomTab())
    }

    @Test fun communityTabsStayDistinct() {
        val tabs = (0..2).map { AppRoute.UserCenterScreen(it) }
        assertEquals(tabs, tabs.map { it.bottomTab() })
    }
}
