package com.example.duofinder.data.friend

/** Separates incoming invitations, outgoing requests and established friendships. */
interface FriendshipRepository {
    suspend fun listFriends(): Result<List<Friendship>>

    suspend fun listIncomingRequests(): Result<List<Friendship>>

    suspend fun listOutgoingRequests(): Result<List<Friendship>>

    suspend fun sendRequest(
        recipientId: String
    ): Result<Friendship>

    suspend fun respondToRequest(
        friendshipId: String,
        accept: Boolean
    ): Result<Friendship>

    suspend fun cancelRequest(
        friendshipId: String
    ): Result<Friendship>

    suspend fun removeFriend(
        friendshipId: String
    ): Result<Friendship>
}
