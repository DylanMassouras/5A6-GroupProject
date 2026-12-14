package com.example.duofinder.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.example.duofinder.di.AppModule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge

/**
 * Announces new join requests, friend requests and roster changes through the platform notifier
 * while the app is running. Items already present at sign-in are not announced.
 */
@Composable
fun AnnounceNewNotifications(userId: String?) {
    if (userId == null) return
    val notifier = rememberSystemNotifier()
    val currentNotifier by rememberUpdatedState(notifier)

    LaunchedEffect(userId) {
        val seen = mutableSetOf<String>()
        var seeded = false

        suspend fun check() {
            val found = mutableListOf<Pair<String, Pair<String, String>>>()

            AppModule.joinRequestRepository.listPendingForHost().getOrNull()?.forEach {
                found += "join-${it.id}" to ("Join request" to "A player wants to join your session.")
            }
            AppModule.friendshipRepository.listIncomingRequests().getOrNull()?.forEach {
                found += "friend-${it.id}" to ("Friend request" to "A player sent you a friend request.")
            }
            AppModule.sessionEventRepository.listMyEvents().getOrNull()?.forEach {
                found += "event-${it.id}" to
                    when (it.kind) {
                        "session_expired" -> "Session expired" to
                            "${it.sessionTitle ?: "A session"} expired before it filled up."
                        "session_unfilled" -> "Lobby not full" to
                            "${it.sessionTitle ?: "A session"} is about to expire. Open your lobby to go ahead anyway."
                        "lobby_closed" -> "Lobby closed" to
                            "The host closed the ${it.sessionTitle ?: "session"} lobby."
                        "session_started" -> "Session starting" to
                            "${it.sessionTitle ?: "A session"} is starting without a full lobby."
                        "member_kicked" -> "Removed from session" to
                            "You were removed from ${it.sessionTitle ?: "a session"}."
                        "session_invite" -> "Game invite" to
                            "A friend invited you to ${it.sessionTitle ?: "a session"}."
                        "member_left" -> "Player left" to "A player left one of your sessions."
                        else -> "Player joined" to "A player joined one of your sessions."
                    }
            }

            val fresh = found.filter { seen.add(it.first) }
            if (seeded) {
                fresh.forEach { (_, message) -> currentNotifier.notify(message.first, message.second) }
            }
            seeded = true
        }

        // Seed immediately even if the realtime connection takes a while.
        // Serialize reads so the same event cannot produce two alerts.
        val fallback = flow {
            while (currentCoroutineContext().isActive) {
                emit(Unit)
                delay(30_000)
            }
        }
        while (currentCoroutineContext().isActive) {
            try {
                merge(fallback, AppModule.sessionRealtime.notificationChanges(userId))
                    .conflate().collect { check() }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                delay(5_000)
            }
        }
    }
}
