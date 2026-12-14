package com.example.duofinder.data.block

/** Defines account-level blocking independently of the UI that initiates it. */
interface BlockRepository {
    suspend fun listBlockedUserIds(): Result<List<String>>

    suspend fun blockUser(userId: String): Result<Unit>

    suspend fun unblockUser(userId: String): Result<Unit>
}
