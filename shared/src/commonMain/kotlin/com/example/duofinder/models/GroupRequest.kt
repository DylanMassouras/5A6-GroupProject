package com.example.duofinder.models

const val MinPlayersToProceed = 2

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
    val hostAvatarUrl: String? = null,
    val memberIds: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberAvatarUrls: Map<String, String?> = emptyMap(),
    val proceedAnyway: Boolean = false,
    val chatGroupId: String? = null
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

    /** Players in the lobby including the host. */
    val playerCount: Int
        get() = 1 + (additionalPlayerCount ?: 0)

    /** The host may go ahead with an unfilled lobby once it holds more than 2 players. */
    val canProceedUnfilled: Boolean
        get() = !isFull && playerCount > MinPlayersToProceed

    fun isExpired(nowEpochMillis: Long): Boolean {
        val startsAt = sessionStartTime ?: return false
        return nowEpochMillis >= startsAt
    }
}
