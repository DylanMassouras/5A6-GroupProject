package com.example.duofinder.data.request

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Loads requests and submits player and host actions for the authenticated account. */
class JoinRequestRepositorySupabase(
    private val supabase: SupabaseClient
) : JoinRequestRepository {

    override suspend fun listMyRequests(): Result<List<JoinRequest>> =
        databaseResult { currentUserId ->
            supabase.from("join_requests").select {
                filter {
                    eq("requester_id", currentUserId)
                }
                order("created_at", Order.DESCENDING)
            }.decodeList<JoinRequest>()
        }

    override suspend fun listPendingForHost(): Result<List<JoinRequest>> =
        databaseResult { currentUserId ->
            // Row-level security only returns the user's own requests and requests to hosted sessions.
            supabase.from("join_requests").select {
                filter {
                    eq("status", "pending")
                    neq("requester_id", currentUserId)
                }
                order("created_at", Order.DESCENDING)
            }.decodeList<JoinRequest>()
        }

    override suspend fun listSessionRequests(
        sessionId: String
    ): Result<List<JoinRequest>> = databaseResult {
        supabase.from("join_requests").select {
            filter {
                eq("session_id", sessionId)
            }
            order("created_at", Order.DESCENDING)
        }.decodeList<JoinRequest>()
    }

    override suspend fun requestToJoin(
        sessionId: String
    ): Result<JoinRequest> =
        requestAction("request_to_join", "p_session_id", sessionId)

    override suspend fun acceptRequest(
        requestId: String
    ): Result<JoinRequest> =
        requestAction("accept_join_request", "p_request_id", requestId)

    override suspend fun declineRequest(
        requestId: String
    ): Result<JoinRequest> =
        requestAction("decline_join_request", "p_request_id", requestId)

    override suspend fun cancelRequest(
        requestId: String
    ): Result<JoinRequest> =
        requestAction("cancel_join_request", "p_request_id", requestId)

    private suspend fun requestAction(
        functionName: String,
        parameterName: String,
        id: String
    ): Result<JoinRequest> = databaseResult {
        val parameters = buildJsonObject {
            put(parameterName, id)
        }

        supabase.postgrest.rpc(
            function = functionName,
            parameters = parameters
        ).decodeSingle<JoinRequest>()
    }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(
                supabase.auth.currentUserOrNull()
            ) {
                "Sign in before accessing join requests."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
