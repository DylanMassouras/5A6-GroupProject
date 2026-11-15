package com.example.duofinder.data.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
