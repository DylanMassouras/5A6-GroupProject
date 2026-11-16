package com.example.duofinder.data.request

interface JoinRequestRepository {
    suspend fun listMyRequests(): Result<List<JoinRequest>>

    /** Pending requests other players made to sessions the current user hosts. */
    suspend fun listPendingForHost(): Result<List<JoinRequest>>

    suspend fun listSessionRequests(
        sessionId: String
    ): Result<List<JoinRequest>>

    suspend fun requestToJoin(
        sessionId: String
    ): Result<JoinRequest>

    suspend fun acceptRequest(
        requestId: String
    ): Result<JoinRequest>

    suspend fun declineRequest(
        requestId: String
    ): Result<JoinRequest>

    suspend fun cancelRequest(
        requestId: String
    ): Result<JoinRequest>
}
