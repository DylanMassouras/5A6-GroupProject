package com.example.duofinder

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.duofinder.data.friend.Friendship
import com.example.duofinder.data.friend.FriendshipRepository
import com.example.duofinder.data.group.GroupMember
import com.example.duofinder.data.group.GroupRepository
import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.request.JoinRequest
import com.example.duofinder.data.request.JoinRequestRepository
import com.example.duofinder.data.session.GameSession
import com.example.duofinder.data.session.SessionEvent
import com.example.duofinder.data.session.SessionEventRepository
import com.example.duofinder.data.session.SessionRepository
import com.example.duofinder.viewmodels.NotificationsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val myRequests = mutableListOf<JoinRequest>()
    private val hostRequests = mutableListOf<JoinRequest>()

    private val session = GameSession("s1", "host", "Apex", "PC", "2099-01-01T00:00:00Z", 4)

    private var onRead: (() -> Unit)? = null
    private var reads = 0
    private val joinRepo = object : JoinRequestRepository {
        override suspend fun listMyRequests() = Result.success(myRequests.toList())
        override suspend fun listPendingForHost(): Result<List<JoinRequest>> {
            reads++
            val snapshot = hostRequests.toList()
            onRead?.invoke()
            return Result.success(snapshot)
        }
        override suspend fun listSessionRequests(sessionId: String) = TODO()
        override suspend fun requestToJoin(sessionId: String) = TODO()
        override suspend fun acceptRequest(requestId: String) = TODO()
        override suspend fun declineRequest(requestId: String) = TODO()
        override suspend fun cancelRequest(requestId: String) = TODO()
    }

    private val acceptedFriendships = mutableListOf<Friendship>()

    private val friendRepo = object : FriendshipRepository {
        override suspend fun listFriends() = Result.success(acceptedFriendships.toList())
        override suspend fun listIncomingRequests() = Result.success(emptyList<Friendship>())
        override suspend fun listOutgoingRequests() = TODO()
        override suspend fun sendRequest(recipientId: String) = TODO()
        override suspend fun respondToRequest(friendshipId: String, accept: Boolean) = TODO()
        override suspend fun cancelRequest(friendshipId: String) = TODO()
        override suspend fun removeFriend(friendshipId: String) = TODO()
    }

    private val groupRepo = object : GroupRepository {
        override suspend fun listGroups() = Result.success(emptyList<SavedGroup>())
        override suspend fun listMyMemberships() = Result.success(emptyList<GroupMember>())
        override suspend fun findGroup(groupId: String) = TODO()
        override suspend fun createGroup(name: String, description: String) = TODO()
        override suspend fun updateGroup(groupId: String, name: String, description: String) = TODO()
        override suspend fun deleteGroup(groupId: String) = TODO()
        override suspend fun listMembers(groupId: String) = TODO()
        override suspend fun addMember(groupId: String, userId: String) = TODO()
        override suspend fun removeMember(groupId: String, userId: String) = TODO()
        override suspend fun leaveGroup(groupId: String) = TODO()
    }

    private val sessionRepo = object : SessionRepository {
        override suspend fun listSessions(gameName: String?, platform: String?) = Result.success(listOf(session))
        override suspend fun findSession(sessionId: String) = TODO()
        override suspend fun createSession(
            gameName: String, platform: String, sessionStartTime: String,
            capacity: Int, description: String, imageUrl: String?
        ) = TODO()
        override suspend fun updateSession(session: GameSession) = TODO()
        override suspend fun deleteSession(sessionId: String) = TODO()
        override suspend fun deleteExpiredSessions() = Result.success(Unit)
    }

    private val profileRepo = object : ProfileRepository {
        override suspend fun findProfile(userId: String) = TODO()
        override suspend fun findProfiles(userIds: List<String>) = Result.success(emptyList<Profile>())
        override suspend fun listProfiles() = TODO()
        override suspend fun createProfile(username: String) = TODO()
        override suspend fun createProfile(profile: Profile) = TODO()
        override suspend fun updateProfile(profile: Profile) = TODO()
    }

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private val events = mutableListOf<SessionEvent>()

    private val eventRepo = object : SessionEventRepository {
        override suspend fun listMyEvents() = Result.success(events.toList())
        override suspend fun dismiss(eventId: String): Result<Unit> {
            events.removeAll { it.id == eventId }
            return Result.success(Unit)
        }
    }

    private fun createModel() = ViewModelProvider.create(
        store,
        viewModelFactory {
            initializer {
                NotificationsViewModel(joinRepo, friendRepo, groupRepo, sessionRepo, profileRepo, eventRepo, "me")
            }
        }
    ).get(NotificationsViewModel::class)

    @Test fun acceptedFriendRequestsNotifyOnlyTheRequester() = runTest(dispatcher) {
        acceptedFriendships += Friendship("f1", "me", "p2", "accepted", "2026-01-01")
        acceptedFriendships += Friendship("f2", "p3", "me", "accepted", "2026-01-02")
        val model = createModel()
        advanceUntilIdle()

        assertEquals(listOf("f1"), model.state.value.acceptedFriends.map { it.friendship.id })

        model.dismissFriendAccepted("f1")
        assertEquals(0, model.state.value.acceptedFriends.size)
    }

    @Test fun leaveEventsReachRemainingPlayersAndCanBeDismissed() = runTest(dispatcher) {
        events += SessionEvent("e1", "p2", "s1", "member_left", "2026-01-01")
        events += SessionEvent("e2", "p3", "s1", "member_joined", "2026-01-02")
        val model = createModel()
        advanceUntilIdle()

        assertEquals(listOf(false, true), model.state.value.rosterEvents.map { it.joined })

        model.dismissRosterEvent("e1")
        advanceUntilIdle()
        assertEquals(listOf("e2"), model.state.value.rosterEvents.map { it.event.id })
        assertEquals(listOf("e2"), events.map { it.id })
    }

    @Test fun requesterSeesDecisionsAndCanDismissThem() = runTest(dispatcher) {
        myRequests += JoinRequest("r1", "s1", "me", "accepted", "2026-01-01")
        myRequests += JoinRequest("r2", "s1", "me", "pending", "2026-01-02")
        val model = createModel()
        advanceUntilIdle()

        assertEquals(listOf("r1"), model.state.value.joinResults.map { it.request.id })
        assertTrue(model.state.value.joinResults.single().accepted)
        assertEquals(1, model.state.value.count)

        model.dismissJoinResult("r1")
        model.refresh()
        advanceUntilIdle()
        assertEquals(0, model.state.value.count)
    }

    @Test fun realtimeBurstDuringRefreshLoadsNewRequestOnce() = runTest(dispatcher) {
        val model = createModel()
        onRead = {
            onRead = null
            hostRequests += JoinRequest("new", "s1", "other", "pending", "2026-01-03")
            repeat(4) { model.refresh() }
        }
        advanceUntilIdle()
        assertEquals(2, reads)
        assertEquals("new", model.state.value.joinRequests.single().request.id)
    }

    @Test fun hostSeesPendingRequests() = runTest(dispatcher) {
        hostRequests += JoinRequest("r3", "s1", "other", "pending", "2026-01-03")
        val model = createModel()
        advanceUntilIdle()

        assertEquals(1, model.state.value.joinRequests.size)
        assertEquals("Apex (PC)", model.state.value.joinRequests.single().sessionTitle)
    }
}
