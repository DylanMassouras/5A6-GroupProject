package com.example.duofinder.auth

import kotlinx.coroutines.flow.Flow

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
