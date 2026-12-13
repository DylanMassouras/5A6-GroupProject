package com.example.duofinder.data.session

import com.example.duofinder.data.group.GroupMessage
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Realtime table changes exposed as cold [Flow]s. Each emission means "something relevant changed,
 * reload"; collectors get their own channel, and failed channels are reopened automatically.
 */
class SessionRealtime(
    private val supabase: SupabaseClient
) {
    fun sessionChanges(userId: String): Flow<Unit> =
        tableChanges("session-discovery-$userId", listOf("sessions", "session_members"))

    /** Notification sources: join requests, friend requests, group memberships and session events. */
    fun notificationChanges(userId: String): Flow<Unit> = tableChanges(
        "notifications-$userId",
        listOf("join_requests", "friendships", "group_members", "session_members", "session_events")
    )

    /** Live friend list: emits when a friendship involving the user changes. */
    fun friendshipChanges(userId: String): Flow<Unit> =
        tableChanges("friendships-$userId", listOf("friendships"))

    /** Live group chat; RLS limits events to groups the user can access. */
    fun groupChatChanges(groupId: String): Flow<Unit> =
        tableChanges("group-chat-$groupId", listOf("group_messages", "group_members"))

    /** Every new chat message in the user's groups; RLS limits events to groups the user can access. */
    fun newGroupMessages(): Flow<GroupMessage> =
        newMessageFlow().retryWhen { cause, _ ->
            if (cause is CancellationException) {
                false
            } else {
                delay(RECONNECT_DELAY_MS)
                true
            }
        }

    private fun newMessageFlow(): Flow<GroupMessage> = channelFlow {
        val channel = supabase.channel("group-messages-${Random.nextLong().toULong().toString(16)}")
        val inserts = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
            table = "group_messages"
        }

        try {
            launch(start = CoroutineStart.UNDISPATCHED) {
                inserts.collect { send(it.decodeRecord<GroupMessage>()) }
            }
            channel.subscribe(blockUntilSubscribed = true)
            awaitCancellation()
        } finally {
            withContext(NonCancellable) {
                supabase.realtime.removeChannel(channel)
            }
        }
    }

    suspend fun listen(userId: String, onChange: suspend () -> Unit): Unit =
        sessionChanges(userId).collect { onChange() }

    suspend fun listenForNotifications(userId: String, onChange: suspend () -> Unit): Unit =
        notificationChanges(userId).collect { onChange() }

    suspend fun listenForFriendships(userId: String, onChange: suspend () -> Unit): Unit =
        friendshipChanges(userId).collect { onChange() }

    suspend fun listenForGroupMessages(groupId: String, onChange: suspend () -> Unit): Unit =
        groupChatChanges(groupId).collect { onChange() }

    private fun tableChanges(channelName: String, tables: List<String>): Flow<Unit> =
        channelChanges(channelName, tables).retryWhen { cause, _ ->
            if (cause is CancellationException) {
                false
            } else {
                delay(RECONNECT_DELAY_MS)
                true
            }
        }

    private fun channelChanges(channelName: String, tables: List<String>): Flow<Unit> = channelFlow {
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
                    changes.collect { send(Unit) }
                }
            }

            // Emitting on (re)subscribe catches anything missed while disconnected.
            launch(start = CoroutineStart.UNDISPATCHED) {
                channel.status.collect { status ->
                    if (status == RealtimeChannel.Status.SUBSCRIBED) {
                        send(Unit)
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

    private companion object {
        const val RECONNECT_DELAY_MS = 3_000L
    }
}
