package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.group.GroupMessage
import com.example.duofinder.data.group.GroupMessageRepository
import com.example.duofinder.data.group.GroupRepository
import com.example.duofinder.data.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupChatState(
    val messages: List<GroupMessage> = emptyList(),
    val names: Map<String, String> = emptyMap(),
    val memberIds: List<String> = emptyList(),
    val ownerId: String? = null,
    val loading: Boolean = false,
    val sending: Boolean = false,
    val error: String? = null
)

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
            mutableState.update { it.copy(loading = it.messages.isEmpty()) }
            val loaded = messages.listMessages(groupId)
            val group = groups.findGroup(groupId).getOrNull()
            val members = groups.listMembers(groupId).getOrNull().orEmpty().map { it.userId }
            val ids = (loaded.getOrNull().orEmpty().map { it.senderId } + members + listOfNotNull(group?.ownerId)).distinct()
            val names = if (ids.isEmpty()) emptyMap() else
                profiles.findProfiles(ids).getOrNull().orEmpty().associate { it.id to it.username }

            mutableState.update {
                it.copy(
                    messages = loaded.getOrDefault(it.messages),
                    names = it.names + names,
                    memberIds = members,
                    ownerId = group?.ownerId ?: it.ownerId,
                    loading = false,
                    error = if (loaded.isFailure) "Could not load messages." else null
                )
            }
        }
    }

    fun send(text: String, onSent: () -> Unit = {}) {
        if (text.isBlank() || state.value.sending) return
        mutableState.update { it.copy(sending = true, error = null) }
        viewModelScope.launch {
            val result = messages.sendMessage(groupId, text)
            mutableState.update { current ->
                current.copy(
                    sending = false,
                    messages = result.getOrNull()?.let { sent ->
                        if (current.messages.any { it.id == sent.id }) current.messages else current.messages + sent
                    } ?: current.messages,
                    error = if (result.isFailure) "Could not send the message." else null
                )
            }
            if (result.isSuccess) onSent()
        }
    }
}
