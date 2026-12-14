package com.example.duofinder.data.block

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Persists block relationships for the signed-in player in Supabase. */
class BlockRepositorySupabase(
    private val supabase: SupabaseClient
) : BlockRepository {

    override suspend fun listBlockedUserIds(): Result<List<String>> =
        databaseResult { currentUserId ->
            supabase.from("user_blocks").select {
                filter {
                    eq("blocker_id", currentUserId)
                }
            }.decodeList<BlockRecord>().map { it.blockedId }
        }

    override suspend fun blockUser(
        userId: String
    ): Result<Unit> = changeBlock("block_user", userId)

    override suspend fun unblockUser(
        userId: String
    ): Result<Unit> = changeBlock("unblock_user", userId)

    private suspend fun changeBlock(
        functionName: String,
        userId: String
    ): Result<Unit> = databaseResult { currentUserId ->
        require(userId.isNotBlank()) {
            "Choose a user."
        }

        require(userId != currentUserId) {
            "You cannot block yourself."
        }

        supabase.postgrest.rpc(
            function = functionName,
            parameters = buildJsonObject {
                put("p_user_id", userId)
            }
        )
    }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(
                supabase.auth.currentUserOrNull()
            ) {
                "Sign in before managing blocked users."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}

@Serializable
private data class BlockRecord(
    @SerialName("blocker_id")
    val blockerId: String,

    @SerialName("blocked_id")
    val blockedId: String,

    @SerialName("created_at")
    val createdAt: String
)
