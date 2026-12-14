package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.friend.Friendship
import com.example.duofinder.data.friend.FriendshipRepository
import com.example.duofinder.data.group.GroupRepository
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.request.JoinRequest
import com.example.duofinder.data.request.JoinRequestRepository
import com.example.duofinder.data.session.SessionEvent
import com.example.duofinder.data.session.SessionEventRepository
import com.example.duofinder.data.session.SessionRepository
import com.example.duofinder.notifications.FriendOnlineNotifications
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JoinNotification(val request: JoinRequest, val requesterName: String, val sessionTitle: String)
data class FriendNotification(val friendship: Friendship, val requesterName: String)
data class FriendAcceptedNotification(val friendship: Friendship, val friendName: String)
data class GroupNotification(val groupId: String, val groupName: String, val ownerName: String, val joinedAt: String)
data class RosterNotification(val event: SessionEvent, val playerName: String, val sessionTitle: String) {
    val joined get() = event.kind == "member_joined"
    val expired get() = event.kind == "session_expired"
    val started get() = event.kind == "session_started"
    val kicked get() = event.kind == "member_kicked"
    val unfilled get() = event.kind == "session_unfilled"
    val closed get() = event.kind == "lobby_closed"
    val invite get() = event.kind == "session_invite"
}
data class JoinResultNotification(val request: JoinRequest, val sessionTitle: String, val accepted: Boolean)

data class NotificationsState(
    val joinRequests: List<JoinNotification> = emptyList(),
    val friendRequests: List<FriendNotification> = emptyList(),
    val acceptedFriends: List<FriendAcceptedNotification> = emptyList(),
    val groupAdds: List<GroupNotification> = emptyList(),
    val joinResults: List<JoinResultNotification> = emptyList(),
    val rosterEvents: List<RosterNotification> = emptyList(),
    val load: UiState<Unit> = UiState.Success(Unit),
    val busyId: String? = null,
    val actionError: String? = null
) {
    val loading get() = load.isLoading
    val error get() = load.errorMessage ?: actionError
    val count get() = joinRequests.size + friendRequests.size + acceptedFriends.size + groupAdds.size + joinResults.size + rosterEvents.size
}

/** Builds the notification hub from the existing join request, friendship and group tables. */
class NotificationsViewModel(
    private val joinRequests: JoinRequestRepository,
    private val friendships: FriendshipRepository,
    private val groups: GroupRepository,
    private val sessions: SessionRepository,
    private val profiles: ProfileRepository,
    private val sessionEvents: SessionEventRepository,
    private val currentUserId: String?,
    private val onFriendsChanged: () -> Unit = {}
) : ViewModel() {
    private val mutableState = MutableStateFlow(NotificationsState())
    val state = mutableState.asStateFlow()
    private val dismissedResults = mutableSetOf<String>()
    private val dismissedFriendAccepts = mutableSetOf<String>()
    private val dismissedGroups = mutableSetOf<String>()

    // Realtime events received during a fetch may be newer than its snapshot.
    private var refreshPending = false

    init { refresh() }

    fun dismissGroup(groupId: String) {
        dismissedGroups += groupId
        mutableState.update { current ->
            current.copy(groupAdds = current.groupAdds.filterNot { it.groupId == groupId })
        }
    }

    /**
     * Clears every notification that needs no answer. Pending join and friend requests stay
     * until accepted or declined.
     */
    fun dismissAll() {
        val current = state.value
        dismissedResults += current.joinResults.map { it.request.id }
        dismissedFriendAccepts += current.acceptedFriends.map { it.friendship.id }
        dismissedGroups += current.groupAdds.map { it.groupId }
        mutableState.update {
            it.copy(joinResults = emptyList(), acceptedFriends = emptyList(), groupAdds = emptyList(), rosterEvents = emptyList())
        }
        FriendOnlineNotifications.dismissAll()
        current.rosterEvents.forEach { item ->
            viewModelScope.launch { sessionEvents.dismiss(item.event.id) }
        }
    }

    fun dismissFriendAccepted(friendshipId: String) {
        dismissedFriendAccepts += friendshipId
        mutableState.update { current ->
            current.copy(acceptedFriends = current.acceptedFriends.filterNot { it.friendship.id == friendshipId })
        }
    }

    fun dismissRosterEvent(eventId: String) {
        mutableState.update { current ->
            current.copy(rosterEvents = current.rosterEvents.filterNot { it.event.id == eventId })
        }
        viewModelScope.launch { sessionEvents.dismiss(eventId) }
    }

    fun dismissJoinResult(requestId: String) {
        dismissedResults += requestId
        mutableState.update { current ->
            current.copy(joinResults = current.joinResults.filterNot { it.request.id == requestId })
        }
    }

    fun refresh() {
        if (currentUserId == null) {
            return
        }

        if (state.value.loading) {
            refreshPending = true
            return
        }

        mutableState.update {
            it.copy(load = UiState.Loading, actionError = null)
        }
        viewModelScope.launch {
            val result = runCatching {
                val joins = joinRequests.listPendingForHost().getOrThrow()
                val decided = joinRequests.listMyRequests().getOrThrow()
                    .filter { (it.status == "accepted" || it.status == "declined") && it.id !in dismissedResults }
                val rosterChanges = sessionEvents.listMyEvents().getOrThrow()
                val friends = friendships.listIncomingRequests().getOrThrow()
                // Only requests I sent that the other user accepted; declined ones are never surfaced.
                val accepted = friendships.listFriends().getOrThrow()
                    .filter { it.requesterId == currentUserId && it.id !in dismissedFriendAccepts }
                val memberships = groups.listMyMemberships().getOrThrow()
                val savedGroups = if (memberships.isEmpty()) {
                    emptyList()
                } else {
                    groups.listGroups().getOrThrow()
                }

                val needsSessionDetails = joins.isNotEmpty() || decided.isNotEmpty() || rosterChanges.isNotEmpty()
                val sessionList = if (needsSessionDetails) {
                    sessions.listSessions().getOrThrow()
                } else {
                    emptyList()
                }

                val addedGroups = memberships.mapNotNull { member ->
                    val group = savedGroups.firstOrNull { candidate ->
                        candidate.id == member.groupId &&
                            candidate.ownerId != currentUserId &&
                            candidate.id !in dismissedGroups
                    } ?: return@mapNotNull null
                    member to group
                }

                // Fetch each display name once, even when a player appears in several sections.
                val peopleIds = linkedSetOf<String>()
                joins.forEach { peopleIds.add(it.requesterId) }
                friends.forEach { peopleIds.add(it.requesterId) }
                accepted.forEach { peopleIds.add(it.recipientId) }
                addedGroups.forEach { (_, group) -> peopleIds.add(group.ownerId) }
                rosterChanges.forEach { peopleIds.add(it.actorId) }

                val names = if (peopleIds.isEmpty()) {
                    emptyMap()
                } else {
                    profiles.findProfiles(peopleIds.toList()).getOrThrow().associate { it.id to it.username }
                }

                NotificationsState(
                    joinRequests = joins.map { request ->
                        val session = sessionList.firstOrNull { it.id == request.sessionId }
                        JoinNotification(request, names[request.requesterId] ?: "A player",
                            session?.let { "${it.gameName} (${it.platform})" } ?: "your session")
                    },
                    rosterEvents = rosterChanges.mapNotNull { event ->
                        if (event.sessionTitle != null && event.kind != "session_invite") {
                            return@mapNotNull RosterNotification(event, "", event.sessionTitle)
                        }
                        sessionList.firstOrNull { it.id == event.sessionId }?.let { session ->
                            RosterNotification(event, names[event.actorId] ?: "A player", "${session.gameName} (${session.platform})")
                        }
                    },
                    friendRequests = friends.map { FriendNotification(it, names[it.requesterId] ?: "A player") },
                    acceptedFriends = accepted.map { FriendAcceptedNotification(it, names[it.recipientId] ?: "A player") },
                    joinResults = decided.mapNotNull { request ->
                        sessionList.firstOrNull { it.id == request.sessionId }?.let { session ->
                            JoinResultNotification(
                                request,
                                "${session.gameName} (${session.platform})",
                                request.status == "accepted"
                            )
                        }
                    },
                    groupAdds = addedGroups.map { (member, group) ->
                        GroupNotification(group.id, group.name, names[group.ownerId] ?: "A player", member.joinedAt)
                    }
                )
            }.onFailure { exception ->
                if (exception is CancellationException) {
                    throw exception
                }
            }

            mutableState.update { currentState ->
                val loadedState = result.getOrNull()

                if (loadedState != null) {
                    loadedState.copy(
                        load = UiState.Success(Unit),
                        busyId = currentState.busyId
                    )
                } else {
                    currentState.copy(
                        load = UiState.Error("Could not load notifications.")
                    )
                }
            }
            if (refreshPending) {
                refreshPending = false
                refresh()
            }
        }
    }

    fun answerJoin(requestId: String, accept: Boolean) = act(requestId, "Could not answer the join request.") {
        if (accept) joinRequests.acceptRequest(requestId).map { } else joinRequests.declineRequest(requestId).map { }
    }

    fun answerFriend(friendshipId: String, accept: Boolean) = act(friendshipId, "Could not answer the friend request.") {
        friendships.respondToRequest(friendshipId, accept).map { if (accept) onFriendsChanged() }
    }

    private fun act(id: String, failure: String, call: suspend () -> Result<Unit>) {
        if (state.value.busyId != null) return
        mutableState.update { it.copy(busyId = id, actionError = null) }
        viewModelScope.launch {
            try {
                val result = call()

                if (result.isSuccess) {
                    refresh()
                } else {
                    mutableState.update {
                        it.copy(actionError = failure)
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.update {
                    it.copy(actionError = failure)
                }
            } finally {
                mutableState.update {
                    it.copy(busyId = null)
                }
            }
        }
    }
}
