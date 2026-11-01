package com.example.assignment3


import kotlinx.serialization.Serializable

// Shared User State Data Class
data class UserProfileData(
    val username: String = "john finder",
    val mbti: String = "INTJ",
    val interests: List<String> = listOf("Valorant", "Overwatch", "Roblox"),
    val friends: List<String> = listOf()
)

/** Base route contract matching class architecture */
interface ScreenKey {
    val screenTitle: String
}

@Serializable
sealed class AppRoute : ScreenKey {
    @Serializable
    object ProfileDisplay : AppRoute() {
        override val screenTitle = "User Profile"
    }

    @Serializable
    object CreateProfile : AppRoute() {
        override val screenTitle = "Create Profile"
    }

    @Serializable
    object EditProfile : AppRoute() {
        override val screenTitle = "Edit Profile"
    }

    @Serializable
    object AboutUs : AppRoute() {
        override val screenTitle = "About DuoFinder"
    }


}