package com.example.duofinder.models

import com.example.duofinder.navigation.UserProfileData

const val UsernameLimit = 40
const val PlayStyleLimit = 120
val ProfileGames = listOf("Valorant", "Overwatch", "Roblox", "League of Legends", "Apex Legends", "Minecraft", "CS:GO", "Fortnite")
val ProfilePlatforms = listOf("PC", "PlayStation", "Xbox", "Nintendo Switch", "Mobile", "Other")
val ProfileSkillLevels = listOf("Beginner", "Intermediate", "Advanced")
val ProfileMbtiTypes = listOf("INTJ", "INTP", "ENTJ", "ENTP", "INFJ", "INFP", "ENFJ", "ENFP", "ISTJ", "ISFJ", "ESTJ", "ESFJ", "ISTP", "ISFP", "ESTP", "ESFP")

data class ProfileErrors(
    val username: String? = null,
    val interests: String? = null,
    val platform: String? = null,
    val skillLevel: String? = null,
    val playStyle: String? = null,
    val mbti: String? = null
) {
    val isValid: Boolean
        get() = listOf(username, interests, platform, skillLevel, playStyle, mbti).all { it == null }
}

/** Local form rules, shared by create and edit; these do not authenticate an account. */
fun validateProfile(profile: UserProfileData): ProfileErrors = ProfileErrors(
    username = when {
        profile.username.isBlank() -> "Enter a username."
        profile.username.trim().length > UsernameLimit -> "Use $UsernameLimit characters or fewer."
        else -> null
    },
    interests = if (profile.interests.none { it.isNotBlank() }) "Select at least one favourite game." else null,
    platform = if (profile.platform !in ProfilePlatforms) "Select a platform." else null,
    skillLevel = if (profile.skillLevel !in ProfileSkillLevels) "Select a skill level." else null,
    playStyle = when {
        profile.playStyle.isBlank() -> "Describe your play preferences."
        profile.playStyle.trim().length > PlayStyleLimit -> "Use $PlayStyleLimit characters or fewer."
        else -> null
    },
    mbti = if (profile.mbti !in ProfileMbtiTypes) "Select an MBTI type." else null
)

/** Return no update for invalid input, preserving the caller's existing profile. */
fun validatedProfile(profile: UserProfileData): UserProfileData? {
    if (!validateProfile(profile).isValid) return null
    return profile.copy(
        username = profile.username.trim(),
        interests = profile.interests.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        playStyle = profile.playStyle.trim()
    )
}
