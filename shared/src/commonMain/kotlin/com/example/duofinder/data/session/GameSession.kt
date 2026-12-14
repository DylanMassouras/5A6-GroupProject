package com.example.duofinder.data.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Database representation of a hosted game. The start time is an instant string and capacity
 * includes the host.
 */
@Serializable
data class GameSession(
    val id: String,

    @SerialName("host_id")
    val hostId: String,

    @SerialName("game_name")
    val gameName: String,

    val platform: String,

    @SerialName("session_start_time")
    val sessionStartTime: String,

    val capacity: Int,

    val description: String = "",

    @SerialName("image_url")
    val imageUrl: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("proceed_anyway")
    val proceedAnyway: Boolean = false,

    @SerialName("chat_group_id")
    val chatGroupId: String? = null,

    @SerialName("expiry_notified")
    val expiryNotified: Boolean = false
)
