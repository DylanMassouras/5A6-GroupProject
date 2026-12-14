package com.example.duofinder.data.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Instant

/** Loads and writes game sessions, validating start times before submitting changes to Supabase. */
class SessionRepositorySupabase(
    private val supabase: SupabaseClient
) : SessionRepository {

    override suspend fun listSessions(
        gameName: String?,
        platform: String?
    ): Result<List<GameSession>> = databaseResult {
        supabase.from("sessions").select {
            filter {
                if (!gameName.isNullOrBlank()) {
                    eq("game_name", gameName.trim())
                }

                if (!platform.isNullOrBlank()) {
                    eq("platform", platform.trim())
                }
            }

            order("session_start_time", Order.ASCENDING)
        }.decodeList<GameSession>()
    }

    override suspend fun findSession(
        sessionId: String
    ): Result<GameSession?> = databaseResult {
        supabase.from("sessions").select {
            filter {
                eq("id", sessionId)
            }
        }.decodeSingleOrNull<GameSession>()
    }

    override suspend fun createSession(
        gameName: String,
        platform: String,
        sessionStartTime: String,
        capacity: Int,
        description: String,
        imageUrl: String?
    ): Result<GameSession> = databaseResult { currentUserId ->
        require(gameName.isNotBlank()) {
            "Enter a game name."
        }

        require(platform.isNotBlank()) {
            "Enter a platform."
        }

        require(capacity >= 2) {
            "A groups capacity must be atleast 2 a host and one other."
        }

        val startTime = Instant.parse(sessionStartTime)

        val values = buildJsonObject {
            put("host_id", currentUserId)
            put("game_name", gameName.trim())
            put("platform", platform.trim())
            put("session_start_time", startTime.toString())
            put("capacity", capacity)
            put("description", description.trim())
            put("image_url", imageUrl?.trim())
        }

        supabase.from("sessions").insert(values) {
            select()
        }.decodeSingle<GameSession>()
    }

    override suspend fun updateSession(
        session: GameSession
    ): Result<GameSession> = databaseResult {
        val startTime = Instant.parse(session.sessionStartTime)

        val parameters = buildJsonObject {
            put("p_session_id", session.id)
            put("p_game_name", session.gameName.trim())
            put("p_platform", session.platform.trim())
            put("p_session_start_time", startTime.toString())
            put("p_capacity", session.capacity)
            put("p_description", session.description.trim())
            put("p_image_url", session.imageUrl?.trim())
        }

        supabase.postgrest.rpc(
            function = "update_session",
            parameters = parameters
        ).decodeSingle<GameSession>()
    }

    override suspend fun deleteSession(
        sessionId: String
    ): Result<Unit> = databaseResult {
        val parameters = buildJsonObject {
            put("p_session_id", sessionId)
        }

        supabase.postgrest.rpc(
            function = "delete_session",
            parameters = parameters
        )
    }

    override suspend fun deleteExpiredSessions(): Result<Unit> = databaseResult {
        supabase.postgrest.rpc(function = "delete_expired_sessions")
    }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(
                supabase.auth.currentUserOrNull()
            ) {
                "Sign in before accessing sessions."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
