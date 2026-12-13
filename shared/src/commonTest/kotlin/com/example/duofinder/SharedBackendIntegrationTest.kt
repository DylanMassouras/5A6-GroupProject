package com.example.duofinder

import com.example.duofinder.auth.AuthRepositorySupabase
import com.example.duofinder.data.SharedAccountRepository
import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.friend.FriendshipRepositorySupabase
import com.example.duofinder.data.profile.*
import io.github.jan.supabase.functions.Functions
import com.example.duofinder.models.Game
import com.example.duofinder.models.DuoGoal
import com.example.duofinder.models.TeamChat
import com.example.duofinder.models.suggestIntroduction
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.*
import kotlin.test.*

/** Runs the real shared repositories and SDK against a simulated HTTP server, without live accounts. */
class SharedBackendIntegrationTest {
    @Test fun suggestionsUseTheSignedInSessionAndOnlyPresetFields() = runTest {
        val backend = Backend()
        try {
            val player = UserProfileData(username = "private", introduction = "not for the model",
                interests = listOf(Game(1, "custom"), Game(2, "Minecraft")), playStyle = "my custom text")
            val request = assertNotNull(introductionRequest(player, DuoGoal.Fun, TeamChat.Pings, IntroTone.Relaxed))
            assertFailsWith<IllegalStateException> { backend.client.requestIntroduction(request) }
            backend.accounts.login("player@example.com", "test-password")
            // Ktor runs outside the test scheduler. Use a real clock for the network timeout.
            val result = withContext(Dispatchers.Default) {
                generateIntroduction("Local", request, enabled = true) { backend.client.requestIntroduction(it) }
            }
            assertEquals(IntroPreview("Let's play Minecraft!", IntroSource.Gemini), result)
            assertEquals(setOf("games", "goal", "chat", "tone"), backend.requestedIntro?.keys)
            assertEquals("Minecraft", backend.requestedIntro?.get("games")?.jsonArray?.single()?.jsonPrimitive?.content)
            assertTrue(backend.writes.isEmpty())
        } finally { backend.client.close() }
    }

    @Test fun signInCreateEditAndLogoutUseOneSessionAndPreserveProfileFields() = runTest {
        val backend = Backend()
        try {
            backend.accounts.login("player@example.com", "test-password")
            assertEquals(Backend.owner, backend.accounts.identity.first { !it.initializing }.userId)
            val draft = UserProfileData(userId = Backend.owner, username = "Player_1", mbti = "INFP",
                interests = listOf(Game(1, "Custom game")), platform = "PC", additionalPlatforms = listOf("Xbox"),
                skillLevel = "Beginner", playStyle = "Co-op", avatarUrl = "existing-avatar")
            val created = backend.accounts.saveProfile(draft, create = true)
            assertEquals(listOf("Custom game"), created.interests.map { it.name })
            assertEquals("INFP", created.mbti)
            assertEquals("existing-avatar", created.avatarUrl)
            val insert = backend.writes.single()
            assertFalse("introduction" in insert)
            assertFalse("created_at" in insert)
            assertEquals(listOf("PC", "Xbox"), insert.getValue("platforms").jsonArray.map { it.jsonPrimitive.content })
            val edited = backend.accounts.saveProfile(created.copy(username = "Player_2"), create = false)
            assertEquals("Player_2", edited.username)
            assertFalse("introduction" in backend.writes.last())
            assertEquals("existing-avatar", edited.avatarUrl)
            assertEquals("eq.${Backend.owner}", backend.updateOwner)
            assertFailsWith<IllegalArgumentException> {
                backend.accounts.saveProfile(edited.copy(userId = Backend.friend), create = false)
            }
            assertEquals(2, backend.writes.size)
            backend.accounts.logout()
            assertNull(backend.accounts.identity.first { !it.initializing }.userId)
            assertEquals("local", backend.logoutScope)
            assertFailsWith<IllegalStateException> { backend.accounts.saveProfile(draft, create = true) }
            assertEquals(2, backend.writes.size)
        } finally { backend.client.close() }
    }

    @Test fun onlyApprovedTextIsSavedAndSurvivesReloadUntilCleared() = runTest {
        val backend = Backend()
        try {
            backend.accounts.login("player@example.com", "test-password")
            val draft = UserProfileData(userId = Backend.owner, username = "Player_1", mbti = "INFP",
                interests = listOf(Game(1, "Minecraft")), platform = "PC", skillLevel = "Advanced", playStyle = "Co-op")
            val preview = assertNotNull(suggestIntroduction(draft, DuoGoal.Fun, TeamChat.Voice))
            assertTrue(backend.writes.isEmpty())
            val approved = "$preview See you on Saturday!"
            backend.accounts.saveProfile(draft.copy(introduction = approved), create = true)
            val loaded = assertNotNull(backend.accounts.loadProfile(Backend.owner))
            assertEquals(approved, loaded.introduction)
            assertEquals("INFP", loaded.mbti)
            backend.accounts.saveProfile(loaded.copy(introduction = "Written by hand"), create = false)
            val edited = assertNotNull(backend.accounts.loadProfile(Backend.owner))
            assertEquals("Written by hand", edited.introduction)
            backend.accounts.saveProfile(edited.copy(introduction = ""), create = false)
            assertEquals("", backend.accounts.loadProfile(Backend.owner)?.introduction)
            assertEquals(3, backend.writes.size)
        } finally { backend.client.close() }
    }

    @Test fun friendsUseRealIdsBatchProfilesAndExistingRemovalRpc() = runTest {
        val backend = Backend()
        try {
            backend.accounts.login("player@example.com", "test-password")
            val friend = backend.accounts.loadFriends(Backend.owner).single()
            assertEquals(Backend.friend, friend.id)
            assertEquals("friendship-1", friend.friendshipId)
            assertEquals("Friend_1", friend.userName)
            assertTrue(backend.profileFilter.orEmpty().contains(Backend.friend))
            backend.accounts.removeFriend(friend.friendshipId!!)
            assertEquals("friendship-1", backend.removedId)
        } finally { backend.client.close() }
    }

    @Test fun emailConfirmationDoesNotCreateAnAuthenticatedSession() = runTest {
        val backend = Backend()
        try {
            assertTrue(backend.accounts.register("player@example.com", "test-password"))
            assertNull(backend.accounts.identity.first { !it.initializing }.userId)
            assertTrue(backend.writes.isEmpty())
        } finally { backend.client.close() }
    }

    private class Backend {
        companion object {
            const val owner = "11111111-1111-4111-8111-111111111111"
            const val friend = "22222222-2222-4222-8222-222222222222"
        }
        val writes = mutableListOf<JsonObject>()
        var requestedIntro: JsonObject? = null
        var stored = JsonObject(emptyMap())
        var updateOwner: String? = null
        var profileFilter: String? = null
        var logoutScope: String? = null
        var removedId: String? = null
        private val friendship = """{"id":"friendship-1","requester_id":"$owner","recipient_id":"$friend","status":"accepted","created_at":"2026-11-15T12:00:00Z"}"""
        private val engine = MockEngine { request ->
            val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
            val path = request.url.encodedPath
            val response = when {
                path == "/auth/v1/token" -> """{"access_token":"test-access-token","refresh_token":"test-refresh-token","token_type":"bearer","expires_in":3600,"user":{"id":"$owner","email":"player@example.com","aud":"authenticated"}}"""
                path == "/auth/v1/signup" -> """{"id":"$owner","email":"player@example.com","aud":"authenticated","identities":[]}"""
                path == "/auth/v1/logout" -> {
                    logoutScope = request.url.parameters["scope"]
                    "{}"
                }
                else -> {
                    assertEquals("Bearer test-access-token", request.headers[HttpHeaders.Authorization])
                    when {
                        path == "/functions/v1/profile-intro" -> {
                            requestedIntro = Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
                            """{"introduction":"Let's play Minecraft!"}"""
                        }
                        path == "/rest/v1/profiles" && request.method != HttpMethod.Get -> {
                            val body = Json.parseToJsonElement(request.body.toByteArray().decodeToString())
                            val values = (if (body is JsonArray) body.single() else body).jsonObject
                            writes.add(values)
                            if (request.method == HttpMethod.Patch) updateOwner = request.url.parameters["id"]
                            stored = JsonObject(stored + values)
                            "[$stored]"
                        }
                        path == "/rest/v1/profiles" -> {
                            profileFilter = request.url.parameters["id"]
                            if (profileFilter == "eq.$owner") "[$stored]"
                            else """[{"id":"$friend","username":"Friend_1"}]"""
                        }
                        path == "/rest/v1/friendships" -> "[$friendship]"
                        path == "/rest/v1/rpc/remove_friend" -> {
                            val values = Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
                            removedId = values.getValue("p_friendship_id").jsonPrimitive.content
                            "[$friendship]"
                        }
                        else -> error("Unexpected request: ${request.method.value} $path")
                    }
                }
            }
            respond(response, HttpStatusCode.OK, jsonHeaders)
        }
        val client = createSupabaseClient("https://test.supabase.co", "test-publishable-key") {
            httpEngine = engine
            install(Auth) {
                // Host tests have no Android Application/Looper to observe.
                enableLifecycleCallbacks = false
                sessionManager = MemorySessionManager()
                codeVerifierCache = MemoryCodeVerifierCache()
                autoLoadFromStorage = false
                autoSaveToStorage = false
                alwaysAutoRefresh = false
            }
            install(Postgrest)
            install(Functions)
        }
        val accounts = SharedAccountRepository(AuthRepositorySupabase(client),
            ProfileRepositorySupabase(client), FriendshipRepositorySupabase(client))
    }
}
