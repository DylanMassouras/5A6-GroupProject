package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.request.JoinRequest
import com.example.duofinder.data.request.JoinRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JoinRequestState(
    val myRequests: List<JoinRequest> = emptyList(),
    val sessionRequests: List<JoinRequest> = emptyList(),
    val requesterNames: Map<String, String> = emptyMap(),
    val busy: Boolean = false,
    val error: String? = null
) {
    fun pendingFor(sessionId: String) =
        myRequests.firstOrNull { it.sessionId == sessionId && it.status == "pending" }
}

class JoinRequestViewModel(
    private val repository: JoinRequestRepository,
    private val profiles: ProfileRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(JoinRequestState())
    val state = mutableState.asStateFlow()

    fun refresh() = run("Could not load join requests.") {
        repository.listMyRequests().map { list -> mutableState.update { it.copy(myRequests = list) } }
    }

    fun loadSessionRequests(sessionId: String) = run("Could not load requests for this session.") {
        repository.listSessionRequests(sessionId).mapCatching { list ->
            val names = if (list.isEmpty()) emptyMap() else
                profiles.findProfiles(list.map { it.requesterId }.distinct()).getOrThrow()
                    .associate { it.id to it.username }
            mutableStateUpdate(list, names)
        }
    }

    private fun mutableStateUpdate(list: List<JoinRequest>, names: Map<String, String>) {
        mutableState.update { it.copy(sessionRequests = list, requesterNames = it.requesterNames + names) }
    }

    fun requestToJoin(sessionId: String) = run("Could not send your join request.") {
        repository.requestToJoin(sessionId).map { created ->
            mutableState.update { it.copy(myRequests = it.myRequests + created) }
        }
    }

    fun cancel(requestId: String) = change(requestId, "Could not cancel the request.") {
        repository.cancelRequest(it)
    }

    fun accept(requestId: String) = change(requestId, "Could not accept the request.") {
        repository.acceptRequest(it)
    }

    fun decline(requestId: String) = change(requestId, "Could not decline the request.") {
        repository.declineRequest(it)
    }

    fun clearError() = mutableState.update { it.copy(error = null) }

    private fun change(
        requestId: String,
        failure: String,
        call: suspend (String) -> Result<JoinRequest>
    ) = run(failure) {
        call(requestId).map { updated ->
            mutableState.update { state ->
                fun List<JoinRequest>.replace() = map { if (it.id == updated.id) updated else it }
                state.copy(myRequests = state.myRequests.replace(), sessionRequests = state.sessionRequests.replace())
            }
        }
    }

    private fun run(failure: String, block: suspend () -> Result<Unit>) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            val result = block()
            mutableState.update { it.copy(busy = false, error = if (result.isFailure) failure else null) }
        }
    }
}
