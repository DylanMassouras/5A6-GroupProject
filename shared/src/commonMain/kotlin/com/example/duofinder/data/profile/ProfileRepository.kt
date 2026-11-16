package com.example.duofinder.data.profile

interface ProfileRepository {
    suspend fun findProfile(userId: String): Result<Profile?>

    suspend fun findProfiles(userIds: List<String>): Result<List<Profile>>

    /** Every profile visible to the signed-in user, ordered by username. */
    suspend fun listProfiles(): Result<List<Profile>>

    suspend fun createProfile(username: String): Result<Profile>

    /** Creates all profile fields in one database operation. */
    suspend fun createProfile(profile: Profile): Result<Profile>

    suspend fun updateProfile(profile: Profile): Result<Profile>
}
