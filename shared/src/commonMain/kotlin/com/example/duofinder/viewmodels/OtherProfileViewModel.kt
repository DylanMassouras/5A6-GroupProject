package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.friend.PublicFriendsRepository
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.toUserProfile
import com.example.duofinder.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OtherProfileContent(
    val profile: UserProfileData,
    val friends: List<User> = emptyList()
)

/** Loads the selected player's public profile and the viewer's relationship with that player. */
class OtherProfileViewModel(
    private val userId: String,
    private val profiles: ProfileRepository,
    private val publicFriends: PublicFriendsRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow<UiState<OtherProfileContent>>(UiState.Loading)
    val state: StateFlow<UiState<OtherProfileContent>> = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() {
        // Keep showing the loaded profile while a refresh runs; only a first load shows the spinner.
        if (mutableState.value !is UiState.Success) mutableState.value = UiState.Loading
        viewModelScope.launch {
            mutableState.value = load()
        }
    }

    private suspend fun load(): UiState<OtherProfileContent> {
        // Fail closed: if the block check itself fails, don't reveal the profile.
        val blocked = publicFriends.isBlockedBy(userId)
        if (blocked.isFailure) {
            return UiState.Error("Could not check profile access: ${blocked.exceptionOrNull()?.message}")
        }
        if (blocked.getOrNull() == true) return UiState.Error("This profile is not available.")

        val profile = profiles.findProfile(userId).let { result ->
            result.getOrNull()?.toUserProfile()
                ?: return UiState.Error(
                    "Could not load profile: ${result.exceptionOrNull()?.message ?: "not found"}"
                )
        }
        val friendIds = publicFriends.listFriendIds(userId).getOrNull().orEmpty()
        val people = if (friendIds.isEmpty()) emptyList() else
            profiles.findProfiles(friendIds).getOrNull().orEmpty()

        return UiState.Success(
            OtherProfileContent(
                profile = profile,
                friends = people.map { p -> User(p.username, "", "", p.id, avatarUrl = p.avatarUrl) }
            )
        )
    }
}
