package com.example.duofinder.data.session

interface SessionRepository {
    suspend fun listSessions(
        gameName: String? = null,
        platform: String? = null
    ): Result<List<GameSession>>

    suspend fun findSession(
        sessionId: String
    ): Result<GameSession?>

    suspend fun createSession(
        gameName: String,
        platform: String,
        sessionStartTime: String,
        capacity: Int,
        description: String = "",
        imageUrl: String? = null
    ): Result<GameSession>

    suspend fun updateSession(
        session: GameSession
    ): Result<GameSession>

    suspend fun deleteSession(
        sessionId: String
    ): Result<Unit>

    /** Deletes every session whose start time has passed, whoever hosts it. */
    suspend fun deleteExpiredSessions(): Result<Unit>
}
