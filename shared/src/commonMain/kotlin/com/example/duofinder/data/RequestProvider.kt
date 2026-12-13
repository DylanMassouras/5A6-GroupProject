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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant
import kotlin.time.Clock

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

    private val sessionListLock = Mutex()

    fun clear() {
        requests = emptyList()
        loading = false
        error = null
    }

    suspend fun refresh() {
        sessionListLock.withLock {
            loading = true

            try {
                val sessionsFromDatabase = sessions.listSessions().getOrThrow()
                val now = Clock.System.now().toEpochMilliseconds()

                // Expired lobbies stay until their players leave; the server only sends the
                // one-time expiry notices and clears lobbies that were abandoned long ago.
                if (sessionsFromDatabase.any { it.hasExpired(now) && !it.expiryNotified }) {
                    sessions.deleteExpiredSessions()
                }

                val updatedRequests = sessionsFromDatabase.toRequests()

                // Best effort heads-up for hosts whose unfilled lobby is about to expire.
                if (updatedRequests.any { it.canWarnUnfilled(now) }) members.notifyUnfilledSessions()

                requests = updatedRequests
                error = null
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                error = "Could not load sessions. Sign in and try again."
            } finally {
                loading = false
            }
        }
    }

    /** Milliseconds until the next listed session starts, capped so the hub rechecks regularly. */
    fun millisUntilNextExpiry(maxMillis: Long = 60_000): Long {
        val now = Clock.System.now().toEpochMilliseconds()
        val next = requests.mapNotNull { it.sessionStartTime }.filter { it > now }.minOrNull()
        return if (next == null) maxMillis else (next - now + 500).coerceIn(1_000, maxMillis)
    }

    private fun GroupRequest.canWarnUnfilled(nowEpochMillis: Long): Boolean {
        val startsAt = sessionStartTime ?: return false
        return canProceedUnfilled && !proceedAnyway && startsAt - nowEpochMillis <= 5 * 60_000L
    }

    private fun GameSession.hasExpired(nowEpochMillis: Long): Boolean {
        val startsAt = runCatching { Instant.parse(sessionStartTime).toEpochMilliseconds() }.getOrNull()
        return startsAt != null && nowEpochMillis >= startsAt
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
            sessionListLock.withLock {
                val createdRequest = created.toRequests().first()
                val updatedRequests = mutableListOf<GroupRequest>()

                updatedRequests.add(createdRequest)

                for (existingRequest in requests) {
                    if (existingRequest.id != createdRequest.id) {
                        updatedRequests.add(existingRequest)
                    }
                }

                requests = updatedRequests

                createdRequest
            }
        }
    }

    suspend fun updateRequest(
        id: String,
        gameName: String,
        platform: String,
        description: String,
        imageUrl: String,
        sessionStartTime: Long,
        capacity: Int
    ): Result<Unit> {
        try {
            require(capacity >= 2) {
                "A groups capacity must be atleast 2 a host and one other."
            }

            val existingSession = sessions.findSession(id).getOrThrow()

            if (existingSession == null) {
                return Result.failure(
                    IllegalStateException("This session no longer exists.")
                )
            }

            val now = Clock.System.now().toEpochMilliseconds()
            require(Instant.parse(existingSession.sessionStartTime).toEpochMilliseconds() > now) {
                "Expired sessions cannot be edited."
            }
            require(sessionStartTime > now) { "Choose a future start time." }
            val roster = members.listMembers(id).getOrThrow()
            val occupied = 1 + roster.map { it.userId }.distinct().count {
                it != existingSession.hostId
            }
            require(capacity >= occupied) {
                "Capacity cannot be smaller than the current roster."
            }

            val updatedSession = existingSession.copy(
                gameName = gameName,
                platform = platform,
                description = description,
                imageUrl = imageUrl.ifBlank { null },
                sessionStartTime =
                    Instant.fromEpochMilliseconds(sessionStartTime).toString(),
                capacity = capacity
            )

            sessions.updateSession(updatedSession).getOrThrow()
            refresh()

            return Result.success(Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            return Result.failure(exception)
        }
    }

    suspend fun removeRequest(id: String): Result<Unit> {
        return sessionListLock.withLock {
            val result = sessions.deleteSession(id)

            if (result.isSuccess) {
                val remainingRequests = mutableListOf<GroupRequest>()

                for (existingRequest in requests) {
                    if (existingRequest.id != id) {
                        remainingRequests.add(existingRequest)
                    }
                }

                requests = remainingRequests
            }

            result
        }
    }

    suspend fun leaveSession(sessionId: String): Result<Unit> {
        val result = members.leaveSession(sessionId)

        if (result.isFailure) {
            return result
        }

        refresh()

        return Result.success(Unit)
    }

    suspend fun kickMember(sessionId: String, userId: String): Result<Unit> =
        members.kickMember(sessionId, userId).onSuccess { refresh() }

    suspend fun setProceed(sessionId: String, proceed: Boolean): Result<Unit> =
        members.setProceed(sessionId, proceed).onSuccess { refresh() }

    suspend fun ensureChat(sessionId: String): Result<String> =
        members.ensureChat(sessionId)

    suspend fun closeLobby(sessionId: String): Result<Unit> =
        members.closeLobby(sessionId).onSuccess { refresh() }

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
            var hostAvatarUrl: String? = null

            for (profile in hostProfiles) {
                if (profile.id == session.hostId) {
                    hostName = profile.username
                    hostAvatarUrl = profile.avatarUrl
                    break
                }
            }

            val sessionMembers = members.listMembers(session.id).getOrThrow()
            val memberIds = mutableListOf<String>()
            var additionalPlayerCount = 0

            for (member in sessionMembers) {
                memberIds.add(member.userId)

                if (member.userId != session.hostId) {
                    additionalPlayerCount++
                }
            }

            val memberNames = mutableMapOf<String, String>()
            val memberAvatarUrls = mutableMapOf<String, String?>()

            if (memberIds.isNotEmpty()) {
                val memberProfiles = profiles.findProfiles(memberIds).getOrThrow()

                for (memberId in memberIds) {
                    memberNames[memberId] = "Unknown player"
                }

                for (profile in memberProfiles) {
                    memberNames[profile.id] = profile.username
                    memberAvatarUrls[profile.id] = profile.avatarUrl
                }
            }

            val post = session.toRequest(
                hostName = hostName,
                hostAvatarUrl = hostAvatarUrl,
                additionalPlayerCount = additionalPlayerCount,
                memberIds = memberIds,
                memberNames = memberNames,
                memberAvatarUrls = memberAvatarUrls
            )

            sessionPosts.add(post)
        }

        return sessionPosts
    }

    private suspend fun GameSession.toRequests(): List<GroupRequest> = listOf(this).toRequests()

    private fun GameSession.toRequest(
        hostName: String,
        hostAvatarUrl: String?,
        additionalPlayerCount: Int,
        memberIds: List<String>,
        memberNames: Map<String, String>,
        memberAvatarUrls: Map<String, String?>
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
        additionalPlayerCount = additionalPlayerCount,
        hostAvatarUrl = hostAvatarUrl,
        memberIds = memberIds,
        memberNames = memberNames,
        memberAvatarUrls = memberAvatarUrls,
        proceedAnyway = proceedAnyway,
        chatGroupId = chatGroupId
    )
}

val LocalRequestProvider = staticCompositionLocalOf<RequestProvider> {
    error("RequestProvider was not supplied")
}
