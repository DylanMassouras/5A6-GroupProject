package com.example.duofinder.model

/**
 * A local group-finding post passed to the details screen.
 * isUserCreated controls removal; it is a prototype flag, not account authentication.
 */
data class GroupRequest(
    val id: Int,
    val gameName: String,
    val playerName: String,
    val platform: String,
    val description: String,
    val imageUrl: String,
    val isUserCreated: Boolean
)
