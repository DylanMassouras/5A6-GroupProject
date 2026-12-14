package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.AccountRepository
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.models.User
import com.example.duofinder.models.validateLogin
import com.example.duofinder.models.validateRegistration
import com.example.duofinder.models.validatedProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountState(
    val initializing: Boolean = true,
    val userId: String? = null,
    val email: String? = null,
    val profile: UserProfileData? = null,
    val loadingProfile: Boolean = false,
    val profileError: String? = null,
    val friendsError: String? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val confirmationEmail: String? = null,
    val message: String? = null
)

class AccountViewModel(
    private val repository: AccountRepository,
    private val blocks: com.example.duofinder.data.block.BlockRepository? = null
) : ViewModel() {
    private val mutableState = MutableStateFlow(AccountState())
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.identity.collectLatest { identity ->
                // Never retain one account's profile when signed out or switched to another account.
                mutableState.value = AccountState(
                    initializing = identity.initializing, userId = identity.userId, email = identity.email,
                    loadingProfile = identity.userId != null,
                    busy = mutableState.value.busy
                )
                identity.userId?.let { loadProfile(it) }
            }
        }
    }

    private suspend fun loadProfile(id: String) {
        try {
            val profile = repository.loadProfile(id)
            if (state.value.userId != id) return
            mutableState.update { it.copy(profile = profile, loadingProfile = false, profileError = null) }
            if (profile != null) loadFriends(id)
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            if (state.value.userId == id) mutableState.update {
                it.copy(loadingProfile = false, profileError = "Could not load your profile. Check your connection and retry.")
            }
        }
    }

    private suspend fun loadFriends(id: String) {
        try {
            val friends = repository.loadFriends(id)
            if (state.value.userId == id) mutableState.update {
                it.copy(profile = it.profile?.copy(friends = friends), friendsError = null)
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            if (state.value.userId == id) mutableState.update {
                it.copy(friendsError = "Could not load friends. Try again.")
            }
        }
    }

    fun retryProfile() {
        val id = state.value.userId ?: return
        if (state.value.loadingProfile || state.value.busy) return
        mutableState.update { it.copy(loadingProfile = true, profileError = null) }
        viewModelScope.launch { loadProfile(id) }
    }

    fun retryFriends() {
        val id = state.value.userId ?: return
        perform { loadFriends(id) }
    }

    /** Reloads friends without the busy flag, for realtime updates. */
    fun refreshFriends() {
        val id = state.value.userId ?: return
        viewModelScope.launch { loadFriends(id) }
    }

    fun authenticate(register: Boolean, email: String, password: String, confirmation: String) {
        val valid = if (register) validateRegistration(email, password, confirmation).isValid
                    else validateLogin(email, password).isValid
        val address = email.trim()
        if (!valid || state.value.initializing || state.value.userId != null) return
        if (register && state.value.confirmationEmail == address) return
        perform {
            if (register) {
                if (repository.register(address, password)) mutableState.update {
                    if (it.userId != null) it else it.copy(
                        confirmationEmail = address,
                        message = "Check $address for a confirmation link. Check spam too, then return to log in. If you already have an account, try logging in."
                    )
                }
            } else repository.login(address, password)
        }
    }

    fun changeRegistrationEmail() {
        mutableState.update { it.copy(confirmationEmail = null, message = null, error = null) }
    }

    fun logout() = perform { repository.logout() }

    fun saveProfile(draft: UserProfileData) {
        val before = state.value
        val id = before.userId ?: return
        if (before.loadingProfile || before.profileError != null) return
        val valid = validatedProfile(draft.copy(userId = id)) ?: return
        perform {
            val saved = repository.saveProfile(valid, create = before.profile == null)
            if (state.value.userId == id) mutableState.update {
                it.copy(profile = saved.copy(friends = it.profile?.friends.orEmpty()), message = "Profile saved.")
            }
        }
    }

    fun removeFriend(friend: User) {
        val id = state.value.userId ?: return
        val friendshipId = friend.friendshipId ?: return
        perform {
            repository.removeFriend(friendshipId)
            // Change the UI only after the server accepts the operation.
            if (state.value.userId == id) mutableState.update {
                it.copy(profile = it.profile?.let { profile -> profile.copy(
                    friends = profile.friends.filterNot { existing -> existing.friendshipId == friendshipId }
                ) })
            }
        }
    }

    // Blocking also cancels the friendship on the server, so the friend leaves the list.
    fun blockFriend(friend: User) {
        val id = state.value.userId ?: return
        val blockedId = friend.id ?: return
        val repo = blocks ?: return
        perform {
            repo.blockUser(blockedId).getOrThrow()
            if (state.value.userId == id) mutableState.update {
                it.copy(profile = it.profile?.let { profile -> profile.copy(
                    friends = profile.friends.filterNot { existing -> existing.id == blockedId }
                ) })
            }
        }
    }

    fun clearFeedback() = mutableState.update { it.copy(error = null, message = null) }

    private fun perform(action: suspend () -> Unit) {
        if (state.value.busy) return
        val startingUser = state.value.userId
        mutableState.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                // A late failure from the previous account must not appear on the next account.
                if (state.value.userId == startingUser) {
                    mutableState.update { it.copy(error = accountErrorMessage(e)) }
                }
            }
            finally { mutableState.update { it.copy(busy = false) } }
        }
    }
}

internal fun accountErrorMessage(error: Exception): String {
    val message = error.message.orEmpty().lowercase()
    return when {
        "introduction" in message && ("pgrst204" in message || "42703" in message || "schema cache" in message) ->
            "Introductions are unavailable. Copy your text and clear the introduction to save the rest of your profile."
        "invalid_credentials" in message || "invalid login" in message -> "Email or password is incorrect."
        "email_not_confirmed" in message || "email not confirmed" in message -> "Confirm your email before logging in."
        "user_already_exists" in message || "already registered" in message -> "Try logging in with this email address."
        "profiles_username_unique" in message || "23505" in message -> "That username is already taken. Choose another."
        "email_address_invalid" in message || "invalid email" in message ->
            "Check the spelling of your email address and try again."
        "signup_disabled" in message || "signups not allowed" in message ->
            "Registration is currently unavailable. Existing players can still log in."
        "over_email_send_rate_limit" in message ->
            "Wait a few minutes before requesting another email. Check your inbox and spam folder."
        "weak_password" in message -> "Choose a stronger password and try again."
        "429" in message || "rate limit" in message -> "Too many attempts. Please wait before trying again."
        else -> "Could not complete this action. Check your connection and try again."
    }
}
