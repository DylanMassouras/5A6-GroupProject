package com.example.duofinder.data.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionMember(
    @SerialName("session_id")
    val sessionId: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("joined_at")
    val joinedAt: String
)
