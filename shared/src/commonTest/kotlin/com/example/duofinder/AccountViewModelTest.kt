package com.example.duofinder

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.duofinder.data.*
import com.example.duofinder.models.*
import com.example.duofinder.viewmodels.AccountViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var store: ViewModelStore
    private lateinit var backend: FakeAccounts
    private lateinit var model: AccountViewModel

    @BeforeTest fun setUp() {
        Dispatchers.setMain(dispatcher)
        store = ViewModelStore()
        backend = FakeAccounts()
        model = ViewModelProvider.create(store, viewModelFactory { initializer {
            AccountViewModel(
                backend
            )
        } })
            .get(AccountViewModel::class)
    }
    @AfterTest fun tearDown() { store.clear(); Dispatchers.resetMain() }

    @Test fun restoredSessionLoadsProfileAndLogoutClearsIt() = runTest(dispatcher) {
        backend.identity.value = AccountIdentity(userId = "owner")
        advanceUntilIdle()
        assertEquals("Player_1", model.state.value.profile?.username)
        model.logout(); advanceUntilIdle()
        assertNull(model.state.value.userId)
        assertNull(model.state.value.profile)
        model.saveProfile(backend.profile!!); advanceUntilIdle()
        assertEquals(0, backend.saves)
    }

    @Test fun registrationCanCorrectEmailWithoutDuplicateRequests() = runTest(dispatcher) {
        advanceUntilIdle()
        fun submit(email: String) = model.authenticate(true, email, "test-password-123", "test-password-123")
        submit(" player@example.com ")
        submit("player@example.com")
        advanceUntilIdle()
        assertEquals("player@example.com", model.state.value.confirmationEmail)
        submit("player@example.com")
        advanceUntilIdle()
        assertEquals(listOf("player@example.com"), backend.attempts)
        model.changeRegistrationEmail()
        assertNull(model.state.value.confirmationEmail)
        submit("correct@example.com")
        advanceUntilIdle()
        assertEquals("correct@example.com", model.state.value.confirmationEmail)
        assertNull(model.state.value.userId)
    }

    @Test fun rateLimitedRegistrationCanRetryThenLogIn() = runTest(dispatcher) {
        advanceUntilIdle()
        backend.limitOnce = true
        fun submit() = model.authenticate(true, "player@example.com", "test-password-123", "test-password-123")
        submit()
        advanceUntilIdle()
        assertTrue(model.state.value.error.orEmpty().contains("inbox"))
        assertNull(model.state.value.confirmationEmail)
        submit()
        advanceUntilIdle()
        assertNull(model.state.value.error)
        assertEquals("player@example.com", model.state.value.confirmationEmail)
        model.authenticate(false, "player@example.com", "test-password-123", "")
        advanceUntilIdle()
        assertEquals("owner", model.state.value.userId)
        assertNull(model.state.value.confirmationEmail)
    }

    @Test fun confirmationDoesNotPretendTheUserIsSignedIn() = runTest(dispatcher) {
        advanceUntilIdle()
        model.authenticate(true, "player@example.com", "test-password-123", "test-password-123")
        advanceUntilIdle()
        assertNull(model.state.value.userId)
        assertTrue(model.state.value.message.orEmpty().contains("confirm"))
    }

    @Test fun loadFailureBlocksSavingInsteadOfOverwritingAnUnknownProfile() = runTest(dispatcher) {
        backend.failLoad = true
        backend.identity.value = AccountIdentity(userId = "owner")
        advanceUntilIdle()
        assertNotNull(model.state.value.profileError)
        model.saveProfile(backend.profile!!); advanceUntilIdle()
        assertEquals(0, backend.saves)
        backend.failLoad = false
        model.retryProfile(); advanceUntilIdle()
        assertNotNull(model.state.value.profile)
    }

    @Test fun failedSaveKeepsExistingProfileAndSuccessfulSaveUsesAuthenticatedId() = runTest(dispatcher) {
        backend.identity.value = AccountIdentity(userId = "owner")
        advanceUntilIdle()
        backend.failSave = true
        model.saveProfile(backend.profile!!.copy(username = "NewName", userId = "someone-else"))
        advanceUntilIdle()
        assertEquals("Player_1", model.state.value.profile?.username)
        assertNotNull(model.state.value.error)
        backend.failSave = false
        model.saveProfile(backend.profile!!.copy(username = "NewName", userId = "someone-else"))
        advanceUntilIdle()
        assertEquals("owner", backend.savedId)
        assertEquals("NewName", model.state.value.profile?.username)
        assertFalse(backend.created)
    }

    @Test fun missingProfileCreatesOneAndFailedRemovalKeepsFriend() = runTest(dispatcher) {
        val draft = backend.profile!!
        backend.profile = null
        backend.identity.value = AccountIdentity(userId = "owner")
        advanceUntilIdle()
        model.saveProfile(draft); advanceUntilIdle()
        assertTrue(backend.created)
        model.retryFriends(); advanceUntilIdle()
        val friend = model.state.value.profile!!.friends.single()
        backend.failRemove = true
        model.removeFriend(friend); advanceUntilIdle()
        assertEquals(1, model.state.value.profile!!.friends.size)
        backend.failRemove = false
        model.removeFriend(friend); advanceUntilIdle()
        assertTrue(model.state.value.profile!!.friends.isEmpty())
    }

    @Test fun accountSwitchNeverKeepsPreviousUsersProfile() = runTest(dispatcher) {
        backend.identity.value = AccountIdentity(userId = "owner")
        advanceUntilIdle()
        backend.profile = null
        backend.identity.value = AccountIdentity(userId = "new-user")
        advanceUntilIdle()
        assertEquals("new-user", model.state.value.userId)
        assertNull(model.state.value.profile)
    }

    private class FakeAccounts : AccountRepository {
        override val identity = MutableStateFlow(AccountIdentity())
        var profile: UserProfileData? = UserProfileData(userId = "owner", username = "Player_1",
            interests = listOf(Game(1, "Minecraft")), platform = "PC", skillLevel = "Beginner", playStyle = "Co-op")
        var failLoad = false; var failSave = false; var failRemove = false
        var saves = 0; var created = false; var savedId: String? = null
        override suspend fun login(email: String, password: String) { identity.value = AccountIdentity(userId = "owner") }
        var limitOnce = false
        val attempts = mutableListOf<String>()
        override suspend fun register(email: String, password: String): Boolean {
            if (limitOnce) {
                limitOnce = false
                error("over_email_send_rate_limit")
            }
            attempts += email
            return true
        }
        override suspend fun logout() { identity.value = AccountIdentity() }
        override suspend fun loadProfile(userId: String): UserProfileData? {
            check(!failLoad); return profile
        }
        override suspend fun saveProfile(profile: UserProfileData, create: Boolean): UserProfileData {
            saves++; check(!failSave); savedId = profile.userId; created = create
            this.profile = profile; return profile
        }
        override suspend fun loadFriends(userId: String) = listOf(User("Friend", "", "", "friend-id", "relationship-id"))
        override suspend fun removeFriend(friendshipId: String) { check(!failRemove) }
    }
}
