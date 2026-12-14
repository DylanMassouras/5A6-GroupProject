package com.example.duofinder.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Shared User State Data Class


data class NavigationIdentifier(
    val destination: AppRoute,
    val label: String,
    val icon: String = ""
)

/** Base route contract matching class architecture */
interface ScreenKey {
    val screenTitle: String
}

@Serializable
sealed class AppRoute : NavKey, ScreenKey {
    @Serializable
    data class SteamGame(val sendResult: Boolean = false, val game: String? = null) : AppRoute() {
        override val screenTitle = "Choose a game for Steam"
    }
    @Serializable
    data class DiscordGame(val sendResult: Boolean = false) : AppRoute() {
        override val screenTitle = "Choose a game for Discord"
    }
    @Serializable
    data class TournamentGame(val sendResult: Boolean = false) : AppRoute() {
        override val screenTitle = "Tournament check-in"
    }

    @Serializable
    data object Login : AppRoute() { override val screenTitle = "Log in" }

    @Serializable
    data object Register : AppRoute() { override val screenTitle = "Create account" }

    @Serializable
    data object GameBrowserScreen : AppRoute() {
        override val screenTitle = "Browse Games"
    }

    @Serializable
    data object PlayerSearchScreen : AppRoute() {
        override val screenTitle = "Lobbies"
    }

    @Serializable
    data object ChatsScreen : AppRoute() {
        override val screenTitle = "Chats"
    }

    @Serializable
    data object Notifications : AppRoute() {
        override val screenTitle = "Notifications"
    }

    @Serializable
    data object FindOthers : AppRoute() {
        override val screenTitle = "Find Others"
    }

    @Serializable
    data object CreateSession : AppRoute() {
        override val screenTitle = "Create Session"
    }

    @Serializable
    data class RequestDetails(val requestId: String) : AppRoute() {
        override val screenTitle = "Session Details"
    }

    @Serializable
    data class Lobby(val requestId: String) : AppRoute() {
        override val screenTitle = "Lobby"
    }

    @Serializable
    data class UserProfile(val userId: String, val username: String) : AppRoute() {
        override val screenTitle = username
    }

    @Serializable
    data class GroupChat(val groupId: String, val groupName: String) : AppRoute() {
        override val screenTitle = groupName
    }

    @Serializable
    data class UserCenterScreen(val initialTab: Int = 0) : AppRoute() {
        override val screenTitle: String
            get() = when (initialTab) {
                1 -> "Friends List"
                2 -> "Groups"
                else -> "User Profile"
            }
    }
}
