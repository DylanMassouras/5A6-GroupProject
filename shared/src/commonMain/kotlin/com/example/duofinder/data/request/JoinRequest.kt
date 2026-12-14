package com.example.duofinder.data.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Tracks a player's request to join a specific session and the host's response. */
@Serializable
data class JoinRequest(
    val id: String,

    @SerialName("session_id")
    val sessionId: String,

    @SerialName("requester_id")
    val requesterId: String,

    val status: String,

    @SerialName("created_at")
    val createdAt: String
)
