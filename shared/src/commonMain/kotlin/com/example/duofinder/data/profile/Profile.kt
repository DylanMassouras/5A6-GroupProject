package com.example.duofinder.data.profile

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Supabase profile record. Field mappings translate database column names into Kotlin
 * properties.
 */
@Serializable
data class Profile(
    val id: String,
    val username: String,

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("favourite_games")
    val favouriteGames: List<String> = emptyList(),

    val platforms: List<String> = emptyList(),

    @SerialName("skill_level")
    val skillLevel: String? = null,

    @SerialName("play_preferences")
    val playPreferences: String? = null,

    val mbti: String? = null,

    @SerialName("has_microphone")
    val hasMicrophone: Boolean? = null,

    @SerialName("created_at")
    val createdAt: String? = null,
    val introduction: String? = null
)
