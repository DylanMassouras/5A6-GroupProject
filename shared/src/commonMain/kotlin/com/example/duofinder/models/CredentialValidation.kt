package com.example.duofinder.models

// Provisional registration rule; align with the shared auth service before integration.
const val RegistrationPasswordMinimum = 8

data class CredentialErrors(
    val email: String? = null,
    val password: String? = null,
    val confirmation: String? = null
) {
    val isValid: Boolean get() = email == null && password == null && confirmation == null
}

/** A basic format check, not proof that an address exists or belongs to the user. */
private fun emailError(email: String): String? {
    val address = email.trim()
    if (address.isEmpty()) return "Enter your email address."
    val parts = address.split('@')
    if (address.any { it.isWhitespace() } || parts.size != 2) return "Enter a valid email address."
    val local = parts[0]
    val domain = parts[1]
    val labels = domain.split('.')
    val validLocal = local.isNotEmpty() && !local.startsWith('.') &&
        !local.endsWith('.') && !local.contains("..") &&
        local.all { it.isLetterOrDigit() || it in ".!#$%&'*+-/=?^_`{|}~" }
    val validDomain = labels.size >= 2 && labels.all { label ->
        label.isNotEmpty() && !label.startsWith('-') && !label.endsWith('-') &&
            label.all { it.isLetterOrDigit() || it == '-' }
    }
    return if (validLocal && validDomain) null else "Enter a valid email address."
}

fun validateLogin(email: String, password: String): CredentialErrors = CredentialErrors(
    email = emailError(email),
    // Do not apply new-account strength rules to existing accounts.
    password = if (password.isEmpty()) "Enter your password." else null
)

fun validateRegistration(email: String, password: String, confirmation: String): CredentialErrors =
    CredentialErrors(
        email = emailError(email),
        password = when {
            password.isBlank() -> "Enter a password."
            password.length < RegistrationPasswordMinimum ->
                "Use at least $RegistrationPasswordMinimum characters."
            else -> null
        },
        confirmation = when {
            confirmation.isEmpty() -> "Confirm your password."
            confirmation != password -> "Passwords do not match."
            else -> null
        }
    )
