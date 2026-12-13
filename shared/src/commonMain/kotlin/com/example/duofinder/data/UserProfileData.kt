package com.example.duofinder.data

import com.example.duofinder.models.Game
import com.example.duofinder.models.User

data class UserProfileData(
    val username: String = "",
    val mbti: String = "INTJ",
    val interests: List<Game> = emptyList(),
    val friends: List<User> = emptyList(),
    val platform: String = "",
    val skillLevel: String = "",
    val playStyle: String = "",
    val hasMicrophone: Boolean = false,
    val userId: String? = null,
    val avatarUrl: String? = null,
    val createdAt: String? = null,
    // Preserve other platforms already saved by another client when editing the primary platform.
    val additionalPlatforms: List<String> = emptyList(),
    val introduction: String? = null
)
