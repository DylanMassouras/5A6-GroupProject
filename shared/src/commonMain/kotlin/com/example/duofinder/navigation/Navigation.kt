package com.example.duofinder.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Shared User State Data Class
data class UserProfileData(
    val username: String = "john finder",
    val mbti: String = "INTJ",
    val interests: List<String> = listOf("Valorant", "Overwatch", "Roblox"),
    val friends: List<String> = listOf(),
    val platform: String = "",
    val skillLevel: String = "",
    val playStyle: String = ""
)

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
    data object Login : AppRoute() {
        override val screenTitle = "Log in"
    }

    @Serializable
    data object Register : AppRoute() {
        override val screenTitle = "Create account"
    }

    @Serializable
    data object ProfileDisplay : AppRoute() {
        override val screenTitle = "User Profile"
    }

    @Serializable
    data object CreateProfile : AppRoute() {
        override val screenTitle = "Create Profile"
    }

    @Serializable
    data object EditProfile : AppRoute() {
        override val screenTitle = "Edit Profile"
    }

    @Serializable
    data object AboutUs : AppRoute() {
        override val screenTitle = "About DuoFinder"
    }

    @Serializable
    data object GameBrowserScreen : AppRoute() {
        override val screenTitle = "Browse Games"
    }

    @Serializable
    data object PlayerSearchScreen : AppRoute() {
        override val screenTitle = "Find Others"
    }

    @Serializable
    data object UserCenterScreen : AppRoute() {
        override val screenTitle = "User Profile"
    }
}
