package com.example.duofinder.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.example.duofinder.di.AppModule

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
