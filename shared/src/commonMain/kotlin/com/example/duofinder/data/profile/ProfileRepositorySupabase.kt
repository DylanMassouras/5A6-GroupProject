package com.example.duofinder.data.profile

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ProfileRepositorySupabase(
    private val supabase: SupabaseClient
) : ProfileRepository {

    override suspend fun findProfile(
        userId: String
    ): Result<Profile?> = databaseResult {
        supabase.from("profiles").select {
            filter {
                eq("id", userId)
            }
        }.decodeSingleOrNull<Profile>()
    }

    override suspend fun createProfile(
        username: String
    ): Result<Profile> = databaseResult { currentUserId ->
        val values = buildJsonObject {
            put("id", currentUserId)
            put("username", username.trim())
        }

        supabase.from("profiles").insert(values) {
            select()
        }.decodeSingle<Profile>()
    }

    override suspend fun updateProfile(
        profile: Profile
    ): Result<Profile> = databaseResult { currentUserId ->
        require(profile.id == currentUserId) {
            "You can only update your own profile."
        }

        supabase.from("profiles").update({
            set("username", profile.username.trim())
            set("avatar_url", profile.avatarUrl)
            set("favourite_games", profile.favouriteGames)
            set("platforms", profile.platforms)
            set("skill_level", profile.skillLevel)
            set("play_preferences", profile.playPreferences)
        }) {
            filter {
                eq("id", currentUserId)
            }
            select()
        }.decodeSingle<Profile>()
    }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(
                supabase.auth.currentUserOrNull()
            ) {
                "Sign in before accessing profiles."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
