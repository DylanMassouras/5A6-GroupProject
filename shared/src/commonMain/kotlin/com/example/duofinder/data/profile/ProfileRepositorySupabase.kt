package com.example.duofinder.data.profile

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement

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
        insertProfile(Profile(id = currentUserId, username = username))
    }

    override suspend fun findProfiles(userIds: List<String>): Result<List<Profile>> = databaseResult {
        if (userIds.isEmpty()) emptyList()
        else supabase.from("profiles").select {
            filter { isIn("id", userIds.distinct()) }
        }.decodeList<Profile>()
    }

    override suspend fun listProfiles(): Result<List<Profile>> = databaseResult {
        supabase.from("profiles").select {
            order("username", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
        }.decodeList<Profile>()
    }

    override suspend fun createProfile(profile: Profile): Result<Profile> = databaseResult { currentUserId ->
        require(profile.id == currentUserId) { "You can only create your own profile." }
        insertProfile(profile)
    }

    private suspend fun insertProfile(profile: Profile): Profile =
        supabase.from("profiles").insert(profile.creationValues()) {
            select()
        }.decodeSingle<Profile>()

    override suspend fun updateProfile(
        profile: Profile
    ): Result<Profile> = databaseResult { currentUserId ->
        require(profile.id == currentUserId) {
            "You can only update your own profile."
        }

        supabase.from("profiles").update({
            // Omit an unset field for older schemas. An explicit empty string clears a saved intro.
            profile.introduction?.let { set("introduction", it.trim()) }
            set("username", profile.username.trim())
            set("avatar_url", profile.avatarUrl)
            set("favourite_games", profile.favouriteGames)
            set("platforms", profile.platforms)
            set("skill_level", profile.skillLevel)
            set("play_preferences", profile.playPreferences)
            set("mbti", profile.mbti)
            set("has_microphone", profile.hasMicrophone)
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

/** Leave created_at to the database default; serializing a full Profile would send null. */
internal fun Profile.creationValues() = buildJsonObject {
    put("id", id)
    introduction?.takeIf { it.isNotBlank() }?.let { put("introduction", it.trim()) }
    put("username", username.trim())
    put("avatar_url", avatarUrl)
    put("favourite_games", Json.encodeToJsonElement(favouriteGames))
    put("platforms", Json.encodeToJsonElement(platforms))
    put("skill_level", skillLevel)
    put("play_preferences", playPreferences)
    put("mbti", mbti)
    put("has_microphone", hasMicrophone)
}
