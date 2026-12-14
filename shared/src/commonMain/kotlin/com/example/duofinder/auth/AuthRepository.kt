package com.example.duofinder.auth

import kotlinx.coroutines.flow.Flow

/**
 * Exposes the current identity as a stream. Sign-in, registration and sign-out report their
 * outcomes separately.
 */
interface AuthRepository {
    val currentUser: Flow<AuthUser?>

    suspend fun signIn(
        email: String,
        password: String
    ): Result<AuthUser>

    suspend fun signUp(
        email: String,
        password: String
    ): Result<AuthUser?>

    suspend fun signOut(): Result<Unit>
}
