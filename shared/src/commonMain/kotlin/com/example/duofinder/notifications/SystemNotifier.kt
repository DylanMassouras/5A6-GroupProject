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

/** Shows an operating-system notification. Platforms without support ignore the call. */
interface SystemNotifier {
    fun notify(title: String, body: String)
}

@Composable
expect fun rememberSystemNotifier(): SystemNotifier

/** The chat currently on screen; its messages are not announced. */
object ActiveChat {
    var groupId: String? = null
}

/** Announces chat messages from other members through the platform notifier. */
@Composable
fun AnnounceNewChatMessages(userId: String?) {
    if (userId == null) return
    val notifier = rememberSystemNotifier()
    val currentNotifier by rememberUpdatedState(notifier)

    LaunchedEffect(userId) {
        val groupNames = mutableMapOf<String, String>()
        AppModule.sessionRealtime.newGroupMessages().collect { message ->
            if (message.senderId == userId || message.groupId == ActiveChat.groupId) return@collect
            val name = groupNames[message.groupId]
                ?: AppModule.groupRepository.findGroup(message.groupId).getOrNull()?.name
                    ?.also { groupNames[message.groupId] = it }
                ?: "New message"
            currentNotifier.notify(name, message.body)
        }
    }
}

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

        while (currentCoroutineContext().isActive) {
            try {
                AppModule.sessionRealtime.listenForNotifications(userId) { check() }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                delay(5_000)
            }
        }
    }
}
