package com.example.duofinder.data.friend

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Friendship(
    val id: String,

    @SerialName("requester_id")
    val requesterId: String,

    @SerialName("recipient_id")
    val recipientId: String,

    val status: String,

    @SerialName("created_at")
    val createdAt: String
)
