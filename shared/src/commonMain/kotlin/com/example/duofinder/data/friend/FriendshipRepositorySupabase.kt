package com.example.duofinder.data.friend

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Reads and updates friendship records from the current account's perspective. */
class FriendshipRepositorySupabase(
    private val supabase: SupabaseClient
) : FriendshipRepository {

    override suspend fun listFriends(): Result<List<Friendship>> =
        listFriendships("accepted")

    override suspend fun listIncomingRequests(): Result<List<Friendship>> =
        listFriendships("pending", "recipient_id")

    override suspend fun listOutgoingRequests(): Result<List<Friendship>> =
        listFriendships("pending", "requester_id")

    override suspend fun sendRequest(
        recipientId: String
    ): Result<Friendship> = friendshipAction(
        "send_friend_request",
        buildJsonObject {
            put("p_recipient_id", recipientId)
        }
    )

    override suspend fun respondToRequest(
        friendshipId: String,
        accept: Boolean
    ): Result<Friendship> = friendshipAction(
        "respond_to_friend_request",
        buildJsonObject {
            put("p_friendship_id", friendshipId)
            put("p_accept", accept)
        }
    )

    override suspend fun cancelRequest(
        friendshipId: String
    ): Result<Friendship> = friendshipAction(
        "cancel_friend_request",
        buildJsonObject {
            put("p_friendship_id", friendshipId)
        }
    )

    override suspend fun removeFriend(
        friendshipId: String
    ): Result<Friendship> = friendshipAction(
        "remove_friend",
        buildJsonObject {
            put("p_friendship_id", friendshipId)
        }
    )

    private suspend fun listFriendships(
        status: String,
        participantColumn: String? = null
    ): Result<List<Friendship>> = databaseResult { currentUserId ->
        supabase.from("friendships").select {
            filter {
                eq("status", status)

                if (participantColumn != null) {
                    eq(participantColumn, currentUserId)
                } else {
                    or {
                        eq("requester_id", currentUserId)
                        eq("recipient_id", currentUserId)
                    }
                }
            }

            order("created_at", Order.DESCENDING)
        }.decodeList<Friendship>()
    }

    private suspend fun friendshipAction(
        functionName: String,
        parameters: JsonObject
    ): Result<Friendship> = databaseResult {
        supabase.postgrest.rpc(
            function = functionName,
            parameters = parameters
        ).decodeSingle<Friendship>()
    }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(
                supabase.auth.currentUserOrNull()
            ) {
                "Sign in before accessing friendships."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
