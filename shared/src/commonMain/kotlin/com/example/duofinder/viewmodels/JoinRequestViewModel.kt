package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.request.JoinRequest
import com.example.duofinder.data.request.JoinRequestRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JoinRequestState(
    val requests: List<JoinRequest> = emptyList(),
    val requesterNames: Map<String, String> = emptyMap(),
    val requesterProfiles: Map<String, Profile> = emptyMap(),
    val sessionId: String? = null,
    val busy: Boolean = false,
    val error: String? = null
)

/**
 * Coordinates player requests and host decisions so the UI can refresh the roster after
 * acceptance.
 */
class JoinRequestViewModel(
    private val requests: JoinRequestRepository,
    private val profiles: ProfileRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(JoinRequestState())
    val state = mutableState.asStateFlow()

    fun refresh() {
        load(sessionId = null)
    }

    fun loadSessionRequests(sessionId: String) {
        load(sessionId)
    }

    fun requestToJoin(sessionId: String) {
        changeRequest { requests.requestToJoin(sessionId).getOrThrow() }
    }

    fun accept(
        requestId: String,
        onAccepted: suspend () -> Unit
    ) {
        changeRequest {
            val acceptedRequest = requests.acceptRequest(requestId).getOrThrow()

            onAccepted()

            acceptedRequest
        }
    }

    fun decline(requestId: String) {
        changeRequest { requests.declineRequest(requestId).getOrThrow() }
    }

    fun cancel(requestId: String) {
        changeRequest { requests.cancelRequest(requestId).getOrThrow() }
    }

    private fun load(sessionId: String?) {
        if (state.value.busy) {
            return
        }

        if (state.value.sessionId != sessionId) {
            mutableState.value = JoinRequestState(
                sessionId = sessionId
            )
        }
        perform {
            val loaded = if (sessionId == null) {
                requests.listMyRequests().getOrThrow()
            } else {
                requests.listSessionRequests(sessionId).getOrThrow()
            }
            val found = profiles.findProfiles(
                loaded.map { it.requesterId }.distinct()
            ).getOrThrow()
            val names = found.associate { it.id to it.username }
            JoinRequestState(
                requests = loaded,
                requesterNames = names,
                requesterProfiles = found.associateBy { it.id },
                sessionId = sessionId
            )
        }
    }

    private fun changeRequest(action: suspend () -> JoinRequest) {
        perform {
            val updated = action()
            state.value.copy(
                requests = state.value.requests.filterNot { it.id == updated.id } + updated
            )
        }
    }

    private fun perform(action: suspend () -> JoinRequestState) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                mutableState.value = action().copy(busy = false, error = null)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.update {
                    it.copy(error = "Could not update join requests. " +
                        "The session may be full or expired. Try again.")
                }
            } finally {
                mutableState.update { it.copy(busy = false) }
            }
        }
    }
}
