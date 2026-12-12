package com.example.duofinder.data.presence

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.presenceDataFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Someone who is currently online, and what they are doing. */
data class PresenceInfo(val activity: String? = null)

/** What this user broadcasts while online. */
data class OwnPresence(val activity: String?)

/** User-controlled presence privacy; in memory, so it resets when the app restarts. */
object PresenceSettings {
    val appearOffline = MutableStateFlow(false)
}

interface PresenceRepository {
    /**
     * Joins the shared presence channel while collected and emits everyone else who is online,
     * keyed by user id. [own] controls what this user broadcasts; null stops broadcasting.
     */
    fun observe(userId: String, own: Flow<OwnPresence?>): Flow<Map<String, PresenceInfo>>
}

@Serializable
private data class PresencePayload(
    @SerialName("user_id") val userId: String,
    val status: String = "online",
    val activity: String? = null
)

class PresenceRepositorySupabase(private val supabase: SupabaseClient) : PresenceRepository {
    override fun observe(userId: String, own: Flow<OwnPresence?>): Flow<Map<String, PresenceInfo>> = channelFlow {
        val channel = supabase.channel("presence-global")
        val others = channel.presenceDataFlow<PresencePayload>()
        try {
            launch {
                others.collect { list ->
                    send(
                        list.filter { it.userId != userId }
                            .associate { it.userId to PresenceInfo(it.activity) }
                    )
                }
            }
            channel.subscribe(blockUntilSubscribed = true)
            launch {
                own.collectLatest { presence ->
                    try {
                        if (presence == null) channel.untrack()
                        else channel.track(
                            kotlinx.serialization.json.Json.encodeToJsonElement(
                                PresencePayload.serializer(),
                                PresencePayload(userId, "online", presence.activity)
                            ) as kotlinx.serialization.json.JsonObject
                        )
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        // Presence is best effort; the next change retries.
                    }
                }
            }
            awaitCancellation()
        } finally {
            withContext(NonCancellable) {
                runCatching { channel.untrack() }
                supabase.realtime.removeChannel(channel)
            }
        }
    }
}
