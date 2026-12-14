package com.example.duofinder.auth

/** Distinguishes restoring a saved session from a user-initiated authentication request. */
data class AuthUiState(
    val isInitializing: Boolean = true,
    val isBusy: Boolean = false,
    val user: AuthUser? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)
