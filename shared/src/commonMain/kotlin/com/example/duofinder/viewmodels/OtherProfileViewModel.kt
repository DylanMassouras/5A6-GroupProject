package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.friend.PublicFriendsRepository
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.toUserProfile
import com.example.duofinder.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OtherProfileState(
    val profile: UserProfileData? = null,
    val friends: List<User> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class OtherProfileViewModel(
    private val userId: String,
    private val profiles: ProfileRepository,
    private val publicFriends: PublicFriendsRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(OtherProfileState())
    val state = mutableState.asStateFlow()

    init { refresh() }

    fun refresh() {
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            // Fail closed: if the block check itself fails, don't reveal the profile.
            if (publicFriends.isBlockedBy(userId).getOrDefault(true)) {
                mutableState.update {
                    OtherProfileState(loading = false, error = "This profile is not available.")
                }
                return@launch
            }
            val profile = profiles.findProfile(userId)
            val friendIds = publicFriends.listFriendIds(userId).getOrNull().orEmpty()
            val people = if (friendIds.isEmpty()) emptyList() else
                profiles.findProfiles(friendIds).getOrNull().orEmpty()

            mutableState.update {
                it.copy(
                    profile = profile.getOrNull()?.toUserProfile(),
                    friends = people.map { p -> User(p.username, "", "", p.id, avatarUrl = p.avatarUrl) },
                    loading = false,
                    error = if (profile.getOrNull() == null) "This profile is not available." else null
                )
            }
        }
    }
}
