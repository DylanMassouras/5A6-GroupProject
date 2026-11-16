package com.example.duofinder.models

/**
 * A session post. The id is the Supabase session id; hostId identifies who may remove it.
 */
data class GroupRequest(
    val id: String,
    val hostId: String,
    val gameName: String,
    val playerName: String,
    val platform: String,
    val description: String,
    val imageUrl: String,
    val sessionStartTime: Long? = null,
    val capacity: Int = 2
) {
    fun isExpired(nowEpochMillis: Long): Boolean {
        val startsAt = sessionStartTime ?: return false
        return nowEpochMillis >= startsAt
    }
}