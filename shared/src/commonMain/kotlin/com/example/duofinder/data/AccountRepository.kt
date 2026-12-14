package com.example.duofinder.data

import com.example.duofinder.auth.AuthRepository
import com.example.duofinder.data.friend.FriendshipRepository
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.di.AppModule
import com.example.duofinder.models.Game
import com.example.duofinder.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

data class AccountIdentity(
    val initializing: Boolean = false,
    val userId: String? = null,
    val email: String? = null
)

interface AccountRepository {
    val identity: Flow<AccountIdentity>
    suspend fun login(email: String, password: String)
    /** Returns true when email confirmation is required before signing in. */
    suspend fun register(email: String, password: String): Boolean
    suspend fun logout()
    suspend fun loadProfile(userId: String): UserProfileData?
    suspend fun saveProfile(profile: UserProfileData, create: Boolean): UserProfileData
    suspend fun removeFriend(friendshipId: String)
    suspend fun loadFriends(userId: String): List<User>
}

object AccountServices {
    val repository: AccountRepository by lazy {
        SharedAccountRepository(AppModule.authRepository, AppModule.profileRepository, AppModule.friendshipRepository)
    }
}

/** Adapts the shared backend to screen state; database/auth operations stay in the shared repositories. */
class SharedAccountRepository(
    private val auth: AuthRepository,
    private val profiles: ProfileRepository,
    private val friendships: FriendshipRepository
) : AccountRepository {
    override val identity = auth.currentUser.map { user ->
        AccountIdentity(userId = user?.id, email = user?.email)
    }.onStart { emit(AccountIdentity(initializing = true)) }.distinctUntilChanged()

    override suspend fun login(email: String, password: String) {
        auth.signIn(email, password).getOrThrow()
    }

    override suspend fun register(email: String, password: String): Boolean =
        auth.signUp(email, password).getOrThrow() == null

    override suspend fun logout() { auth.signOut().getOrThrow() }

    override suspend fun loadProfile(userId: String): UserProfileData? =
        profiles.findProfile(userId).getOrThrow()?.toUserProfile()

    override suspend fun saveProfile(profile: UserProfileData, create: Boolean): UserProfileData {
        val values = profile.toStoredProfile()
        val saved = if (create) profiles.createProfile(values) else profiles.updateProfile(values)
        return saved.getOrThrow().toUserProfile().copy(friends = profile.friends)
    }

    override suspend fun loadFriends(userId: String): List<User> {
        val accepted = friendships.listFriends().getOrThrow()
            .filter { friendship ->
                val involvesUser = friendship.requesterId == userId || friendship.recipientId == userId
                friendship.status == "accepted" && involvesUser
            }
        if (accepted.isEmpty()) return emptyList()
        val friendsByRelationship = accepted.associateWith { friendship ->
            if (friendship.requesterId == userId) {
                friendship.recipientId
            } else {
                friendship.requesterId
            }
        }
        val friendIds = friendsByRelationship.values.toList()
        val profilesById = profiles.findProfiles(friendIds).getOrThrow().associateBy { it.id }

        return friendsByRelationship.mapNotNull { (friendship, friendId) ->
            val profile = profilesById[friendId] ?: return@mapNotNull null
            User(
                userName = profile.username,
                password = "",
                email = "",
                id = profile.id,
                friendshipId = friendship.id,
                avatarUrl = profile.avatarUrl
            )
        }
    }

    override suspend fun removeFriend(friendshipId: String) {
        friendships.removeFriend(friendshipId).getOrThrow()
    }
}

/** Expands stored game names and keeps secondary platforms for the next edit. */
internal fun Profile.toUserProfile() = UserProfileData(
    userId = id,
    introduction = introduction,
    username = username,
    mbti = mbti ?: "INTJ",
    avatarUrl = avatarUrl,
    createdAt = createdAt,
    interests = favouriteGames.mapIndexed { index, name ->
        createSampleGames().find { it.name == name } ?: Game(-index - 1, name)
    },
    platform = platforms.firstOrNull().orEmpty(),
    additionalPlatforms = platforms.drop(1),
    skillLevel = skillLevel.orEmpty(),
    playStyle = playPreferences.orEmpty(),
    hasMicrophone = hasMicrophone == true
)

/** Converts the edit draft back to the database representation, including secondary platforms. */
internal fun UserProfileData.toStoredProfile() = Profile(
    id = requireNotNull(userId),
    introduction = introduction,
    username = username,
    avatarUrl = avatarUrl,
    createdAt = createdAt,
    favouriteGames = interests.map { it.name },
    platforms = (listOf(platform) + additionalPlatforms).filter { it.isNotBlank() }.distinct(),
    skillLevel = skillLevel,
    playPreferences = playStyle,
    mbti = mbti,
    hasMicrophone = hasMicrophone
)
