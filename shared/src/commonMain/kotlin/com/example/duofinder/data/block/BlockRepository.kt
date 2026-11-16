package com.example.duofinder.data.block

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class Block(
    @SerialName("blocker_id") val blockerId: String,
    @SerialName("blocked_id") val blockedId: String
)

interface BlockRepository {
    /** Ids of the players the current user has blocked. */
    suspend fun listBlockedIds(): Result<Set<String>>

    suspend fun block(userId: String): Result<Unit>

    suspend fun unblock(userId: String): Result<Unit>
}

class BlockRepositorySupabase(private val supabase: SupabaseClient) : BlockRepository {

    override suspend fun listBlockedIds(): Result<Set<String>> = databaseResult { currentUserId ->
        supabase.from("blocks").select {
            filter { eq("blocker_id", currentUserId) }
        }.decodeList<Block>().map { it.blockedId }.toSet()
    }

    override suspend fun block(userId: String): Result<Unit> = databaseResult { currentUserId ->
        supabase.from("blocks").insert(buildJsonObject {
            put("blocker_id", currentUserId)
            put("blocked_id", userId)
        })
        Unit
    }

    override suspend fun unblock(userId: String): Result<Unit> = databaseResult { currentUserId ->
        supabase.from("blocks").delete {
            filter {
                eq("blocker_id", currentUserId)
                eq("blocked_id", userId)
            }
        }
        Unit
    }

    private suspend fun <T> databaseResult(operation: suspend (currentUserId: String) -> T): Result<T> =
        try {
            supabase.auth.awaitInitialization()
            val user = checkNotNull(supabase.auth.currentUserOrNull()) { "Sign in before managing blocked players." }
            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
}
