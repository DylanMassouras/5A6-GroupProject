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
    val capacity: Int = 2,
    val additionalPlayerCount: Int? = null,
    val hostAvatarUrl: String? = null
) {
    val availableSpots: Int?
        get() {
            val playerCount = additionalPlayerCount

            if (playerCount == null) {
                return null
            }

            val hostCount = 1
            val totalPlayers = hostCount + playerCount
            val remainingSpots = capacity - totalPlayers

            if (remainingSpots < 0) {
                return 0
            }

            return remainingSpots
        }

    val isFull: Boolean
        get() {
            val spots = availableSpots

            if (spots == null) {
                return false
            }

            if (spots == 0) {
                return true
            }

            return false
        }

    fun isExpired(nowEpochMillis: Long): Boolean {
        val startsAt = sessionStartTime ?: return false
        return nowEpochMillis >= startsAt
    }
}
