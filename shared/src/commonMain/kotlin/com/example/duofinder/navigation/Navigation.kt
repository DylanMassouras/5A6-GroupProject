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
    data object Login : AppRoute() { override val screenTitle = "Log in" }

    @Serializable
    data object Register : AppRoute() { override val screenTitle = "Create account" }

    @Serializable
    data object GameBrowserScreen : AppRoute() {
        override val screenTitle = "Browse Games"
    }

    @Serializable
    data object PlayerSearchScreen : AppRoute() {
        override val screenTitle = "Find Players"
    }

    @Serializable
    data class RequestDetails(val requestId: Int) : AppRoute() {
        override val screenTitle = "Session Details"
    }

    @Serializable
    data object UserCenterScreen : AppRoute() {
        override val screenTitle = "User Profile"
    }
}
