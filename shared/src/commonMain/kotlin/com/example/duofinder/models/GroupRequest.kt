package com.example.duofinder.models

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
    val isUserCreated: Boolean,
    val sessionStartTime: Long? = null,
    val capacity: Int = 2
) {
    fun isExpired(nowEpochMillis: Long): Boolean {
        val startsAt = sessionStartTime ?: return false
        return nowEpochMillis >= startsAt
    }
}