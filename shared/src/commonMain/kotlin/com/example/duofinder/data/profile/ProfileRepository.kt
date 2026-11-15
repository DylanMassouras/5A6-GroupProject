package com.example.duofinder.data.profile

interface ProfileRepository {
    suspend fun findProfile(userId: String): Result<Profile?>

    suspend fun createProfile(username: String): Result<Profile>

    suspend fun updateProfile(profile: Profile): Result<Profile>
}
