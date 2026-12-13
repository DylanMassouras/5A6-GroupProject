package com.example.duofinder.data.friend

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class FriendIdRow(@SerialName("friend_id") val friendId: String)

/** Reads any user's accepted friends; RLS alone only exposes the caller's own friendships. */
interface PublicFriendsRepository {
    suspend fun listFriendIds(userId: String): Result<List<String>>

    /** True when [userId] has blocked the signed-in user. */
    suspend fun isBlockedBy(userId: String): Result<Boolean>
}

class PublicFriendsRepositorySupabase(
    private val supabase: SupabaseClient
) : PublicFriendsRepository {
    override suspend fun isBlockedBy(userId: String): Result<Boolean> =
        try {
            supabase.auth.awaitInitialization()
            Result.success(
                supabase.postgrest.rpc(
                    function = "is_blocked_by",
                    parameters = buildJsonObject { put("p_user_id", userId) }
                ).decodeAs<Boolean>()
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }

    override suspend fun listFriendIds(userId: String): Result<List<String>> =
        try {
            supabase.auth.awaitInitialization()
            Result.success(
                supabase.postgrest.rpc(
                    function = "list_user_friend_ids",
                    parameters = buildJsonObject { put("p_user_id", userId) }
                ).decodeList<FriendIdRow>().map { it.friendId }
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
}
