package com.example.duofinder.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

/** Adapts Supabase Auth sessions to the shared user model used by the account layer. */
class AuthRepositorySupabase(
    private val supabase: SupabaseClient
) : AuthRepository {

    override val currentUser: Flow<AuthUser?> =
        supabase.auth.sessionStatus
            .filter { it !is SessionStatus.Initializing }
            .map { status ->
                val user = (status as? SessionStatus.Authenticated)
                    ?.session?.user

                user?.let { AuthUser(id = it.id, email = it.email) }
            }
            .distinctUntilChanged()

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<AuthUser> = authResult {
        supabase.auth.awaitInitialization()

        supabase.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }

        val user = checkNotNull(supabase.auth.currentUserOrNull()) {
            "Sign-in completed without a user session."
        }

        AuthUser(id = user.id, email = user.email)
    }

    override suspend fun signUp(
        email: String,
        password: String
    ): Result<AuthUser?> = authResult {
        supabase.auth.awaitInitialization()

        check(supabase.auth.currentUserOrNull() == null) {
            "Sign out before creating another account."
        }

        supabase.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
        }

        supabase.auth.currentUserOrNull()?.let {
            AuthUser(id = it.id, email = it.email)
        }
    }

    override suspend fun signOut(): Result<Unit> = authResult {
        supabase.auth.awaitInitialization()
        supabase.auth.signOut()
    }

    private suspend fun <T> authResult(
        action: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(action())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
