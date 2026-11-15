package com.example.duofinder.auth

data class AuthUiState(
    val isInitializing: Boolean = true,
    val isBusy: Boolean = false,
    val user: AuthUser? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)
