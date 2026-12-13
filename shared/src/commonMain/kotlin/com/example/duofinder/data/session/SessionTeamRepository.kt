package com.example.duofinder.data.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement

/** Saving a session's roster as a group and inviting friends or saved groups to a session. */
interface SessionTeamRepository {
    /** Saves the roster as a group owned by the caller and returns the new group's id. */
    suspend fun saveTeam(sessionId: String, name: String): Result<String>

    /** Returns how many invites were actually sent. */
    suspend fun invite(sessionId: String, userIds: List<String>): Result<Int>
}

class SessionTeamRepositorySupabase(
    private val supabase: SupabaseClient
) : SessionTeamRepository {
    override suspend fun saveTeam(sessionId: String, name: String): Result<String> = call {
        supabase.postgrest.rpc(
            function = "save_session_team",
            parameters = buildJsonObject {
                put("p_session_id", sessionId)
                put("p_name", name.trim())
            }
        ).decodeAs<String>()
    }

    override suspend fun invite(sessionId: String, userIds: List<String>): Result<Int> = call {
        supabase.postgrest.rpc(
            function = "invite_to_session",
            parameters = buildJsonObject {
                put("p_session_id", sessionId)
                put("p_user_ids", buildJsonArray { userIds.distinct().forEach { add(JsonPrimitive(it)) } })
            }
        ).decodeAs<Int>()
    }

    private suspend fun <T> call(operation: suspend () -> T): Result<T> = try {
        supabase.auth.awaitInitialization()
        checkNotNull(supabase.auth.currentUserOrNull()) { "Sign in first." }
        Result.success(operation())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
