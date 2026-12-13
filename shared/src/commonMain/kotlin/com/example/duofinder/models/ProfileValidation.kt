package com.example.duofinder.models

import com.example.duofinder.data.UserProfileData

const val UsernameLimit = 30
const val IntroductionLimit = 280

fun introductionError(text: String): String? =
    if (text.length > IntroductionLimit) "Use $IntroductionLimit characters or fewer." else null

private val usernamePattern = Regex("^[A-Za-z0-9_]{3,30}$")
const val PlayStyleLimit = 120
val ProfileGames = listOf("Valorant", "Overwatch", "Roblox", "League of Legends", "Apex Legends", "Minecraft", "CS:GO", "Fortnite")
val ProfilePlatforms = listOf("PC", "PlayStation", "Xbox", "Nintendo Switch", "Mobile", "Other")
val ProfileSkillLevels = listOf("Beginner", "Intermediate", "Advanced")
val ProfilePlayStyles = listOf("Casual", "Competitive", "Co-op", "Casual co-op", "Ranked grind", "Story-driven", "Social / chill", "Speedrunning")
val ProfileMbtiTypes = listOf("INTJ", "INTP", "ENTJ", "ENTP", "INFJ", "INFP", "ENFJ", "ENFP", "ISTJ", "ISFJ", "ESTJ", "ESFJ", "ISTP", "ISFP", "ESTP", "ESFP")

data class ProfileErrors(
    val username: String? = null,
    val interests: String? = null,
    val platform: String? = null,
    val skillLevel: String? = null,
    val playStyle: String? = null,
    val mbti: String? = null,
    val introduction: String? = null
) {
    val isValid: Boolean
        get() = listOf(username, interests, platform, skillLevel, playStyle, mbti, introduction).all { it == null }
}

/** Local form rules, shared by create and edit; these do not authenticate an account. */
fun validateProfile(profile: UserProfileData): ProfileErrors = ProfileErrors(
    introduction = introductionError(profile.introduction.orEmpty()),
    username = when {
        profile.username.isBlank() -> "Enter a username."
        usernamePattern.matches(profile.username.trim()).not() -> "Use 3–30 letters, numbers, or underscores."
        else -> null
    },
    interests = if (profile.interests.none { it.name.isNotBlank() }) "Select at least one favourite game." else null,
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
        introduction = profile.introduction?.trim(),
        username = profile.username.trim(),
        interests = profile.interests.map { it.copy(name = it.name.trim()) }
            .filter { it.name.isNotEmpty() }.distinctBy { it.name.lowercase() },
        playStyle = profile.playStyle.trim()
    )
}
