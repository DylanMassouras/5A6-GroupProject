package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.block.BlockRepository
import com.example.duofinder.data.friend.FriendshipRepository
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FriendStatus {
    None,
    RequestSent,
    RequestReceived,
    Friends,
    Blocked
}

data class PlayerEntry(
    val profile: Profile,
    val status: FriendStatus,
    val friendshipId: String? = null
)

data class FindOthersState(
    val players: List<PlayerEntry> = emptyList(),
    val load: UiState<Unit> = UiState.Success(Unit),
    val busyUserId: String? = null
) {
    val loading get() = load.isLoading
    val error get() = load.errorMessage
}

/** Combines player profiles with friendship status for search results and available actions. */
class FindOthersViewModel(
    private val profiles: ProfileRepository,
    private val friendships: FriendshipRepository,
    private val blocks: BlockRepository,
    private val currentUserId: String,
    private val onFriendsChanged: () -> Unit
) : ViewModel() {

    private val mutableState = MutableStateFlow(FindOthersState())
    val state = mutableState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        perform()
    }

    fun sendRequest(entry: PlayerEntry) {
        perform(entry.profile.id) {
            friendships.sendRequest(entry.profile.id).getOrThrow()
        }
    }

    fun cancelRequest(entry: PlayerEntry) {
        perform(entry.profile.id) {
            friendships.cancelRequest(
                requireNotNull(entry.friendshipId)
            ).getOrThrow()
        }
    }

    fun respond(entry: PlayerEntry, accept: Boolean) {
        perform(entry.profile.id) {
            friendships.respondToRequest(
                requireNotNull(entry.friendshipId),
                accept
            ).getOrThrow()
        }
    }

    fun removeFriend(entry: PlayerEntry) {
        perform(entry.profile.id) {
            friendships.removeFriend(
                requireNotNull(entry.friendshipId)
            ).getOrThrow()
        }
    }

    fun block(entry: PlayerEntry) {
        perform(entry.profile.id) {
            blocks.blockUser(entry.profile.id).getOrThrow()
        }
    }

    fun unblock(entry: PlayerEntry) {
        perform(entry.profile.id) {
            blocks.unblockUser(entry.profile.id).getOrThrow()
        }
    }

    private suspend fun loadPlayers(): List<PlayerEntry> {
        val people = profiles.listProfiles().getOrThrow()
        val blockedIds = blocks.listBlockedUserIds()
            .getOrThrow().toSet()

        val relationships = (
            friendships.listFriends().getOrThrow() +
            friendships.listIncomingRequests().getOrThrow() +
            friendships.listOutgoingRequests().getOrThrow()
        ).associateBy {
            if (it.requesterId == currentUserId) {
                it.recipientId
            } else {
                it.requesterId
            }
        }

        return people.filterNot { it.id == currentUserId }
            .map { profile ->
                val friendship = relationships[profile.id]

                val status = when {
                    profile.id in blockedIds ->
                        FriendStatus.Blocked

                    friendship?.status == "accepted" ->
                        FriendStatus.Friends

                    friendship?.status == "pending" &&
                        friendship.requesterId == currentUserId ->
                        FriendStatus.RequestSent

                    friendship?.status == "pending" ->
                        FriendStatus.RequestReceived

                    else -> FriendStatus.None
                }

                PlayerEntry(profile, status, friendship?.id)
            }
    }

    private fun perform(
        userId: String? = null,
        action: suspend () -> Unit = {}
    ) {
        if (state.value.loading || state.value.busyUserId != null) {
            return
        }

        mutableState.update {
            it.copy(
                load = UiState.Loading,
                busyUserId = userId
            )
        }

        viewModelScope.launch {
            try {
                action()

                if (userId != null) {
                    onFriendsChanged()
                }

                val players = loadPlayers()
                mutableState.update {
                    it.copy(players = players)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.update {
                    it.copy(
                        load = UiState.Error(
                            "Could not load players or complete the action. Try again."
                        )
                    )
                }
            } finally {
                mutableState.update {
                    it.copy(
                        load = if (it.load is UiState.Loading) UiState.Success(Unit) else it.load,
                        busyUserId = null
                    )
                }
            }
        }
    }
}
