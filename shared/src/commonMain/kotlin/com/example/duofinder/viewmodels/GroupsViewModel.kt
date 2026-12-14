package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.group.GroupRepository
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.data.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MemberInfo(val userId: String, val name: String, val avatarUrl: String? = null)

data class GroupsState(
    val groups: List<SavedGroup> = emptyList(),
    val members: Map<String, List<MemberInfo>> = emptyMap(),
    val ownerNames: Map<String, String> = emptyMap(),
    val ownerPhotos: Map<String, String?> = emptyMap(),
    val load: UiState<Unit> = UiState.Success(Unit),
    val busy: Boolean = false,
    val actionError: String? = null
) {
    val loading get() = load.isLoading
    val error get() = load.errorMessage ?: actionError
}

/** Loads saved groups and their members and manages changes to the selected group. */
class GroupsViewModel(
    private val repository: GroupRepository,
    private val profiles: ProfileRepository,
    val currentUserId: String?
) : ViewModel() {
    private val mutableState = MutableStateFlow(GroupsState())
    val state = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() {
        mutableState.update { it.copy(load = UiState.Loading, actionError = null) }
        viewModelScope.launch {
            // RLS returns both owned groups and groups the user was added to.
            val result = repository.listGroups()
            mutableState.update {
                it.copy(
                    groups = result.getOrDefault(it.groups),
                    load = if (result.isFailure) UiState.Error("Could not load your groups.") else UiState.Success(Unit)
                )
            }
            val loaded = result.getOrNull() ?: return@launch
            loaded.forEach { loadMembers(it.id) }
            val ownerIds = loaded.map { it.ownerId }.distinct()
            if (ownerIds.isNotEmpty()) {
                val people = profiles.findProfiles(ownerIds).getOrNull() ?: return@launch
                mutableState.update { it.copy(
                    ownerNames = people.associate { person -> person.id to person.username },
                    ownerPhotos = people.associate { person -> person.id to person.avatarUrl }
                ) }
            }
        }
    }

    fun loadMembers(groupId: String) {
        viewModelScope.launch {
            val members = repository.listMembers(groupId).getOrNull() ?: return@launch
            val people = if (members.isEmpty()) emptyMap() else
                profiles.findProfiles(members.map { it.userId }).getOrNull().orEmpty().associateBy { it.id }
            mutableState.update {
                it.copy(members = it.members + (groupId to members.map { m -> MemberInfo(m.userId, people[m.userId]?.username ?: "Player", people[m.userId]?.avatarUrl) }))
            }
        }
    }

    fun create(name: String, description: String, onCreated: () -> Unit = {}) = mutate("Could not create the group.") {
        repository.createGroup(name, description).map { created ->
            mutableState.update { it.copy(groups = listOf(created) + it.groups, members = it.members + (created.id to emptyList())) }
            onCreated()
        }
    }

    fun createWithMembers(name: String, memberIds: Set<String>, onCreated: () -> Unit = {}) = mutate("Could not create the chat.") {
        repository.createGroup(name, "").map { created ->
            mutableState.update { it.copy(groups = listOf(created) + it.groups) }
            memberIds.forEach { repository.addMember(created.id, it) }
            loadMembers(created.id)
            onCreated()
        }
    }

    fun delete(groupId: String) = mutate("Could not delete the group.") {
        repository.deleteGroup(groupId).map {
            mutableState.update { state ->
                state.copy(groups = state.groups.filterNot { it.id == groupId }, members = state.members - groupId)
            }
        }
    }

    fun leave(groupId: String) = mutate("Could not leave the group.") {
        repository.leaveGroup(groupId).map {
            mutableState.update { state ->
                state.copy(groups = state.groups.filterNot { it.id == groupId }, members = state.members - groupId)
            }
        }
    }

    fun addMember(groupId: String, userId: String) = mutate("Could not add this player to the group.") {
        repository.addMember(groupId, userId).map { loadMembers(groupId) }
    }

    fun removeMember(groupId: String, userId: String) = mutate("Could not remove this player.") {
        repository.removeMember(groupId, userId).map { loadMembers(groupId) }
    }

    fun clearError() = mutableState.update { it.copy(actionError = null) }

    private fun mutate(failure: String, call: suspend () -> Result<Unit>) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, actionError = null) }
        viewModelScope.launch {
            val result = call()
            mutableState.update { it.copy(busy = false, actionError = if (result.isFailure) failure else null) }
        }
    }
}
