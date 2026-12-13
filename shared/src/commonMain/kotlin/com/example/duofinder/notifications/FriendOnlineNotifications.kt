package com.example.duofinder.notifications

import com.example.duofinder.data.presence.PresenceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FriendOnlineNotification(val userId: String, val name: String, val activity: String?)

/**
 * Notifications for friends who are currently online. An entry disappears when the friend goes
 * offline, and a dismissed entry returns only after the friend has gone offline and come back.
 */
object FriendOnlineNotifications {
    private val mutableItems = MutableStateFlow(emptyList<FriendOnlineNotification>())
    val items: StateFlow<List<FriendOnlineNotification>> = mutableItems.asStateFlow()

    private val dismissed = mutableSetOf<String>()
    private var online = emptySet<String>()

    /**
     * Syncs with the latest presence. [friends] maps friend user id to display name.
     * Returns the friends who just came online, excluding the first sync after sign-in.
     */
    fun update(presence: Map<String, PresenceInfo>, friends: Map<String, String>): List<FriendOnlineNotification> {
        // Wait for the friend list so friends already online at sign-in are not announced as new.
        if (friends.isEmpty() && !synced) return emptyList()
        val current = presence.filterKeys { it in friends }
        val previous = online
        val firstSync = !synced
        synced = true
        online = current.keys
        dismissed.retainAll(online)

        mutableItems.value = current.map { (id, info) ->
            FriendOnlineNotification(id, friends.getValue(id), info.activity)
        }.filter { it.userId !in dismissed }.sortedBy { it.name.lowercase() }

        if (firstSync) return emptyList()
        return mutableItems.value.filter { it.userId !in previous }
    }

    private var synced = false

    fun dismiss(userId: String) {
        dismissed += userId
        mutableItems.value = mutableItems.value.filterNot { it.userId == userId }
    }

    fun dismissAll() {
        dismissed += mutableItems.value.map { it.userId }
        mutableItems.value = emptyList()
    }

    /** Forgets everything, e.g. on sign-out. */
    fun reset() {
        dismissed.clear()
        online = emptySet()
        synced = false
        mutableItems.value = emptyList()
    }
}
