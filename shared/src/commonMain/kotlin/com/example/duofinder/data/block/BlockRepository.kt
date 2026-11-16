package com.example.duofinder.data.block

interface BlockRepository {

    suspend fun listBlockedUserIds(): Result<List<String>>

    suspend fun blockUser(
        userId: String
    ): Result<Unit>

    suspend fun unblockUser(
        userId: String
    ): Result<Unit>
}
