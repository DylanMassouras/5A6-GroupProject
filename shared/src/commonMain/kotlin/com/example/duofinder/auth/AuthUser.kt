package com.example.duofinder.auth

/** Identity returned by authentication. Profile preferences are stored separately. */
data class AuthUser(
    val id: String,
    val email: String?
)
