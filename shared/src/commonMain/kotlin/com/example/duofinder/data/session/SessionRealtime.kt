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
import kotlin.random.Random

class SessionRealtime(
    private val supabase: SupabaseClient
) {
    suspend fun listen(
        userId: String,
        onChange: suspend () -> Unit
    ): Unit = listenToTables("session-discovery-$userId", listOf("sessions", "session_members"), onChange)

    /** Notification sources: join requests, friend requests and group memberships. */
    suspend fun listenForNotifications(
        userId: String,
        onChange: suspend () -> Unit
    ): Unit = listenToTables(
        "notifications-$userId",
        listOf("join_requests", "friendships", "group_members", "session_members", "session_events"),
        onChange
    )

    /** Live friend list: fires when a friendship involving the user changes. */
    suspend fun listenForFriendships(
        userId: String,
        onChange: suspend () -> Unit
    ): Unit = listenToTables("friendships-$userId", listOf("friendships"), onChange)

    /** Live updates for the group chat; RLS limits events to groups the user can access. */
    suspend fun listenForGroupMessages(
        groupId: String,
        onChange: suspend () -> Unit
    ): Unit = listenToTables("group-chat-$groupId", listOf("group_messages", "group_members"), onChange)

    private suspend fun listenToTables(
        channelName: String,
        tables: List<String>,
        onChange: suspend () -> Unit
    ): Unit = coroutineScope {
        // Channels are cached by name; two listeners sharing one would clobber each other.
        val channel = supabase.channel("$channelName-${Random.nextLong().toULong().toString(16)}")

        val changeFlows = tables.map { tableName ->
            channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                table = tableName
            }
        }

        try {
            changeFlows.forEach { changes ->
                launch(start = CoroutineStart.UNDISPATCHED) {
                    changes.collect {
                        onChange()
                    }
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
