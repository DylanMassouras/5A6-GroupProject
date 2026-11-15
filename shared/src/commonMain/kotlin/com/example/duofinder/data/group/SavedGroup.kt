package com.example.duofinder.data.group

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SavedGroup(
    val id: String,

    @SerialName("owner_id")
    val ownerId: String,

    val name: String,

    val description: String = "",

    @SerialName("created_at")
    val createdAt: String
)
