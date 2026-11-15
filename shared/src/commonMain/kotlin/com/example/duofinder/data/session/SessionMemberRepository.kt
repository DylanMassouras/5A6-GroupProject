package com.example.duofinder.data.session

interface SessionMemberRepository {
    suspend fun listMembers(
        sessionId: String
    ): Result<List<SessionMember>>

    suspend fun leaveSession(
        sessionId: String
    ): Result<Unit>
}
