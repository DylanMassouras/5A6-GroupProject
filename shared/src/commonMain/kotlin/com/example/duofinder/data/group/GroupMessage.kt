package com.example.duofinder.data.group

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class GroupMessage(
    val id: String,

    @SerialName("group_id")
    val groupId: String,

    @SerialName("sender_id")
    val senderId: String,

    val body: String,

    @SerialName("created_at")
    val createdAt: String
)

interface GroupMessageRepository {
    /** Oldest first. */
    suspend fun listMessages(groupId: String): Result<List<GroupMessage>>

    suspend fun sendMessage(groupId: String, body: String): Result<GroupMessage>
}

class GroupMessageRepositorySupabase(
    private val supabase: SupabaseClient
) : GroupMessageRepository {

    override suspend fun listMessages(groupId: String): Result<List<GroupMessage>> = databaseResult {
        supabase.from("group_messages").select {
            filter { eq("group_id", groupId) }
            order("created_at", Order.ASCENDING)
        }.decodeList<GroupMessage>()
    }

    override suspend fun sendMessage(groupId: String, body: String): Result<GroupMessage> =
        databaseResult { currentUserId ->
            val values = buildJsonObject {
                put("group_id", groupId)
                put("sender_id", currentUserId)
                put("body", body.trim())
            }

            supabase.from("group_messages").insert(values) {
                select()
            }.decodeSingle<GroupMessage>()
        }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(supabase.auth.currentUserOrNull()) {
                "Sign in before using group chat."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
