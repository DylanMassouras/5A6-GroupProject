package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.group.GroupMessage
import com.example.duofinder.data.group.GroupMessageRepository
import com.example.duofinder.data.group.GroupRepository
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupChatState(
    val messages: List<GroupMessage> = emptyList(),
    val names: Map<String, String> = emptyMap(),
    val avatarUrls: Map<String, String?> = emptyMap(),
    val memberIds: List<String> = emptyList(),
    val ownerId: String? = null,
    val load: UiState<Unit> = UiState.Success(Unit),
    val sending: Boolean = false,
    val actionError: String? = null
) {
    // Keep the last successful lookup through temporary connection errors.
    // A successful response replaces stale photos, including removed avatars.
    internal fun withProfiles(people: List<Profile>?): GroupChatState =
        if (people == null) this else copy(
            names = people.associate { it.id to it.username },
            avatarUrls = people.associate { it.id to it.avatarUrl?.takeIf(String::isNotBlank) }
        )

    val loading get() = load.isLoading
    val error get() = load.errorMessage ?: actionError
}

/** Coordinates message history, member names and sending for one group conversation. */
class GroupChatViewModel(
    private val groupId: String,
    private val messages: GroupMessageRepository,
    private val groups: GroupRepository,
    private val profiles: ProfileRepository,
    val currentUserId: String?
) : ViewModel() {
    private val mutableState = MutableStateFlow(GroupChatState())
    val state = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            mutableState.update { if (it.messages.isEmpty()) it.copy(load = UiState.Loading) else it }
            val loaded = messages.listMessages(groupId)
            val group = groups.findGroup(groupId).getOrNull()
            val members = groups.listMembers(groupId).getOrNull().orEmpty().map { it.userId }
            val senders = loaded.getOrDefault(state.value.messages).map { it.senderId }
            val ids = (senders + members + listOfNotNull(group?.ownerId, currentUserId)).distinct()
            val people = if (ids.isEmpty()) emptyList() else profiles.findProfiles(ids).getOrNull()

            mutableState.update {
                it.withProfiles(people).copy(
                    messages = loaded.getOrDefault(it.messages),
                    memberIds = members,
                    ownerId = group?.ownerId ?: it.ownerId,
                    load = if (loaded.isFailure) UiState.Error("Could not load messages.") else UiState.Success(Unit)
                )
            }
        }
    }

    fun send(text: String, onSent: () -> Unit = {}) {
        if (text.isBlank() || state.value.sending) return
        mutableState.update { it.copy(sending = true, actionError = null) }
        viewModelScope.launch {
            val result = messages.sendMessage(groupId, text)
            mutableState.update { current ->
                current.copy(
                    sending = false,
                    messages = result.getOrNull()?.let { sent ->
                        if (current.messages.any { it.id == sent.id }) current.messages else current.messages + sent
                    } ?: current.messages,
                    actionError = if (result.isFailure) "Could not send the message." else null
                )
            }
            if (result.isSuccess) onSent()
        }
    }
}
