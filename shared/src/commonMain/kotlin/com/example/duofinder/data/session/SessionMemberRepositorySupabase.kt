package com.example.duofinder.data.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SessionMemberRepositorySupabase(
    private val supabase: SupabaseClient
) : SessionMemberRepository {

    override suspend fun listMembers(
        sessionId: String
    ): Result<List<SessionMember>> = databaseResult {
        supabase.from("session_members").select {
            filter {
                eq("session_id", sessionId)
            }
            order("joined_at", Order.ASCENDING)
        }.decodeList<SessionMember>()
    }

    override suspend fun leaveSession(
        sessionId: String
    ): Result<Unit> = databaseResult {
        val parameters = buildJsonObject {
            put("p_session_id", sessionId)
        }

        supabase.postgrest.rpc(
            function = "leave_session",
            parameters = parameters
        )

        Unit
    }

    private suspend fun <T> databaseResult(
        operation: suspend () -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            checkNotNull(supabase.auth.currentUserOrNull()) {
                "Sign in before accessing session members."
            }

            Result.success(operation())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
