package com.example.duofinder.data.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SessionRealtime(
    private val supabase: SupabaseClient
) {
    suspend fun listen(
        userId: String,
        onChange: suspend () -> Unit
    ): Unit = coroutineScope {
        val channel = supabase.channel("session-discovery-$userId")

        val sessionChanges =
            channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                table = "sessions"
            }

        val memberChanges =
            channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                table = "session_members"
            }

        try {
            launch(start = CoroutineStart.UNDISPATCHED) {
                sessionChanges.collect {
                    onChange()
                }
            }

            launch(start = CoroutineStart.UNDISPATCHED) {
                memberChanges.collect {
                    onChange()
                }
            }

            launch(start = CoroutineStart.UNDISPATCHED) {
                channel.status.collect { status ->
                    if (status == RealtimeChannel.Status.SUBSCRIBED) {
                        onChange()
                    }
                }
            }

            channel.subscribe(blockUntilSubscribed = true)

            awaitCancellation()
        } finally {
            withContext(NonCancellable) {
                supabase.realtime.removeChannel(channel)
            }
        }
    }
}
