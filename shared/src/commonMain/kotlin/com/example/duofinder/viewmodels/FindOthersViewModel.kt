package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.block.BlockRepository
import com.example.duofinder.data.friend.Friendship
import com.example.duofinder.data.friend.FriendshipRepository
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FriendStatus { None, Friends, RequestSent, RequestReceived, Blocked }

data class PlayerEntry(val profile: Profile, val status: FriendStatus, val friendshipId: String?)

data class FindOthersState(
    val players: List<PlayerEntry> = emptyList(),
    val loading: Boolean = false,
    val busyUserId: String? = null,
    val error: String? = null
)

class FindOthersViewModel(
    private val profiles: ProfileRepository,
    private val friendships: FriendshipRepository,
    private val blocks: BlockRepository,
    private val currentUserId: String?,
    private val onFriendsChanged: () -> Unit = {}
) : ViewModel() {
    private val mutableState = MutableStateFlow(FindOthersState())
    val state = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() {
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = runCatching {
                val blocked = blocks.listBlockedIds().getOrDefault(emptySet())
                val everyone = profiles.listProfiles().getOrThrow()
                val friends = friendships.listFriends().getOrThrow()
                val incoming = friendships.listIncomingRequests().getOrThrow()
                val outgoing = friendships.listOutgoingRequests().getOrThrow()
                everyone.filter { it.id != currentUserId }.map { profile ->
                    fun Friendship.involves() = requesterId == profile.id || recipientId == profile.id
                    if (profile.id in blocked) PlayerEntry(profile, FriendStatus.Blocked, null)
                    else friends.firstOrNull { it.involves() }?.let { PlayerEntry(profile, FriendStatus.Friends, it.id) }
                        ?: incoming.firstOrNull { it.involves() }?.let { PlayerEntry(profile, FriendStatus.RequestReceived, it.id) }
                        ?: outgoing.firstOrNull { it.involves() }?.let { PlayerEntry(profile, FriendStatus.RequestSent, it.id) }
                        ?: PlayerEntry(profile, FriendStatus.None, null)
                }
            }
            mutableState.update {
                it.copy(
                    players = result.getOrDefault(it.players),
                    loading = false,
                    error = if (result.isFailure) "Could not load players." else null
                )
            }
        }
    }

    fun sendRequest(entry: PlayerEntry) = act(entry, "Could not send the friend request.") {
        friendships.sendRequest(entry.profile.id)
    }

    fun cancelRequest(entry: PlayerEntry) = act(entry, "Could not cancel the friend request.") {
        friendships.cancelRequest(entry.friendshipId.orEmpty())
    }

    fun respond(entry: PlayerEntry, accept: Boolean) = act(entry, "Could not answer the friend request.") {
        friendships.respondToRequest(entry.friendshipId.orEmpty(), accept)
    }

    fun removeFriend(entry: PlayerEntry) = act(entry, "Could not remove this friend.") {
        friendships.removeFriend(entry.friendshipId.orEmpty())
    }

    fun block(entry: PlayerEntry) = act(entry, "Could not block this player.") {
        // Blocking ends any existing friendship or pending request first.
        val id = entry.friendshipId.orEmpty()
        when (entry.status) {
            FriendStatus.Friends -> friendships.removeFriend(id)
            FriendStatus.RequestSent -> friendships.cancelRequest(id)
            FriendStatus.RequestReceived -> friendships.respondToRequest(id, false)
            else -> Result.success(null)
        }.mapCatching { blocks.block(entry.profile.id).getOrThrow() }
    }

    fun unblock(entry: PlayerEntry) = act(entry, "Could not unblock this player.") {
        blocks.unblock(entry.profile.id)
    }

    private fun act(entry: PlayerEntry, failure: String, call: suspend () -> Result<Any?>) {
        if (state.value.busyUserId != null) return
        mutableState.update { it.copy(busyUserId = entry.profile.id, error = null) }
        viewModelScope.launch {
            val result = call()
            if (result.isSuccess) {
                onFriendsChanged()
                refresh()
            }
            mutableState.update {
                it.copy(busyUserId = null, error = if (result.isFailure) failure else it.error)
            }
        }
    }
}
