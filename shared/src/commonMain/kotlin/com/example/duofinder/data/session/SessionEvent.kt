package com.example.duofinder.data.session

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionEvent(
    val id: String,

    @SerialName("actor_id")
    val actorId: String,

    @SerialName("session_id")
    val sessionId: String? = null,

    /** member_joined, member_left, session_expired, session_started, member_kicked, session_unfilled, lobby_closed or session_invite. */
    val kind: String,

    @SerialName("created_at")
    val createdAt: String,

    /** Set for session_expired events, since the session itself is already deleted. */
    @SerialName("session_title")
    val sessionTitle: String? = null
)

interface SessionEventRepository {
    suspend fun listMyEvents(): Result<List<SessionEvent>>

    suspend fun dismiss(eventId: String): Result<Unit>
}

class SessionEventRepositorySupabase(
    private val supabase: io.github.jan.supabase.SupabaseClient
) : SessionEventRepository {
    override suspend fun listMyEvents(): Result<List<SessionEvent>> = call {
        supabase.from("session_events").select {
            order("created_at", Order.DESCENDING)
            limit(50)
        }.decodeList<SessionEvent>()
    }

    override suspend fun dismiss(eventId: String): Result<Unit> = call {
        supabase.from("session_events").delete {
            filter { eq("id", eventId) }
        }
        Unit
    }

    private suspend fun <T> call(operation: suspend () -> T): Result<T> = try {
        supabase.auth.awaitInitialization()
        checkNotNull(supabase.auth.currentUserOrNull()) { "Sign in before reading notifications." }
        Result.success(operation())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
