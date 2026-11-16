package com.example.duofinder.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.session.GameSession
import com.example.duofinder.data.session.SessionMemberRepository
import com.example.duofinder.data.session.SessionRepository
import com.example.duofinder.models.GroupRequest
import kotlin.time.Instant

/**
 * Observable session posts shared by the screens, backed by Supabase sessions.
 * Host names come from profiles because sessions only store the host id.
 */
class RequestProvider(
    private val sessions: SessionRepository,
    private val profiles: ProfileRepository,
    private val members: SessionMemberRepository
) {
    var requests by mutableStateOf<List<GroupRequest>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    suspend fun refresh() {
        loading = true
        sessions.listSessions()
            .mapCatching { list -> list.toRequests() }
            .onSuccess { requests = it; error = null }
            .onFailure { error = "Could not load sessions. Sign in and try again." }
        loading = false
    }

    suspend fun addRequest(
        gameName: String,
        platform: String,
        description: String,
        imageUrl: String,
        sessionStartTime: Long,
        capacity: Int
    ): Result<GroupRequest> {
        require(capacity >= 2) { "A groups capacity must be atleast 2 a host and one other." }
        return sessions.createSession(
            gameName = gameName,
            platform = platform,
            sessionStartTime = Instant.fromEpochMilliseconds(sessionStartTime).toString(),
            capacity = capacity,
            description = description,
            imageUrl = imageUrl.ifBlank { null }
        ).mapCatching { created ->
            created.toRequests().first().also { requests = listOf(it) + requests }
        }
    }

    suspend fun removeRequest(id: String): Result<Unit> =
        sessions.deleteSession(id).onSuccess { requests = requests.filterNot { it.id == id } }

    fun findRequest(id: String): GroupRequest? = requests.firstOrNull { it.id == id }

    private suspend fun List<GameSession>.toRequests(): List<GroupRequest> {
        if (isEmpty()) {
            return emptyList()
        }

        val hostIds = map { it.hostId }.distinct()
        val hostProfiles = profiles.findProfiles(hostIds).getOrThrow()
        val sessionPosts = mutableListOf<GroupRequest>()

        for (session in this) {
            var hostName = "Unknown player"

            for (profile in hostProfiles) {
                if (profile.id == session.hostId) {
                    hostName = profile.username
                    break
                }
            }

            val sessionMembers = members.listMembers(session.id).getOrThrow()
            var additionalPlayerCount = 0

            for (member in sessionMembers) {
                if (member.userId != session.hostId) {
                    additionalPlayerCount++
                }
            }

            val post = session.toRequest(
                hostName = hostName,
                additionalPlayerCount = additionalPlayerCount
            )

            sessionPosts.add(post)
        }

        return sessionPosts
    }

    private suspend fun GameSession.toRequests(): List<GroupRequest> = listOf(this).toRequests()

    private fun GameSession.toRequest(
        hostName: String,
        additionalPlayerCount: Int
    ) = GroupRequest(
        id = id,
        hostId = hostId,
        gameName = gameName,
        playerName = hostName,
        platform = platform,
        description = description,
        imageUrl = imageUrl.orEmpty(),
        sessionStartTime = runCatching { Instant.parse(sessionStartTime).toEpochMilliseconds() }.getOrNull(),
        capacity = capacity,
        additionalPlayerCount = additionalPlayerCount
    )
}

val LocalRequestProvider = staticCompositionLocalOf<RequestProvider> {
    error("RequestProvider was not supplied")
}
