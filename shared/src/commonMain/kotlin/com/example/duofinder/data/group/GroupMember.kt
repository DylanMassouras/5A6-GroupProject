package com.example.duofinder.data.group

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Links a player to a saved group. The group owner is tracked on the group itself. */
@Serializable
data class GroupMember(
    @SerialName("group_id")
    val groupId: String,

    @SerialName("user_id")
    val userId: String,

    @SerialName("joined_at")
    val joinedAt: String
)
