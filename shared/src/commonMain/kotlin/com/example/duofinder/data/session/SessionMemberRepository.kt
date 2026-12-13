package com.example.duofinder.data.session

interface SessionMemberRepository {
    suspend fun listMembers(
        sessionId: String
    ): Result<List<SessionMember>>

    suspend fun leaveSession(
        sessionId: String
    ): Result<Unit>

    /** Host only. The kicked player may request to join again. */
    suspend fun kickMember(
        sessionId: String,
        userId: String
    ): Result<Unit>

    /** Host only. Lets an unfilled lobby with more than 2 players go ahead instead of expiring. */
    suspend fun setProceed(
        sessionId: String,
        proceed: Boolean
    ): Result<Unit>

    /** Host only. Returns the id of the session's group chat, creating it on first use. */
    suspend fun ensureChat(
        sessionId: String
    ): Result<String>

    /** Warns hosts of unfilled lobbies that are about to start so they can go ahead. */
    suspend fun notifyUnfilledSessions(): Result<Unit>

    /** Host only. Removes every player, closes the lobby and deletes the session. */
    suspend fun closeLobby(
        sessionId: String
    ): Result<Unit>
}
