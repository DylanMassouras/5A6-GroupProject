package com.example.duofinder.models

import com.example.duofinder.data.UserProfileData

internal enum class DuoGoal(val label: String) {
    Regular("A regular duo"), Practice("Improve together"), Fun("Just have fun")
}

internal enum class TeamChat(val label: String, val sentence: String) {
    Voice("Voice", "I like using voice chat."),
    Pings("Pings or text", "I prefer pings or text chat."),
    Flexible("Either", "Voice or text works for me.")
}

/** Local suggestions use explicit preferences. Never infer communication habits from an MBTI type. */
internal fun suggestIntroduction(profile: UserProfileData, goal: DuoGoal, chat: TeamChat): String? {
    val games = profile.interests.asSequence()
        .map { it.name.trim() }
        .filter { name -> name.isNotEmpty() && name.none { it.isISOControl() } }
        .distinctBy { it.lowercase() }
        .take(2).toList()
    if (games.isEmpty()) return null

    val platform = profile.platform.takeIf { it in ProfilePlatforms && it != "Other" }
        ?.let { " on $it" }.orEmpty()
    val sessions = when (profile.playStyle) {
        "Casual", "Social / chill" -> "laid-back games"
        "Co-op", "Casual co-op" -> "co-op sessions"
        "Competitive" -> "competitive matches"
        "Ranked grind" -> "ranked matches"
        "Story-driven" -> "story campaigns"
        "Speedrunning" -> "speedruns"
        else -> "games"
    }
    val invitation = when (goal) {
        DuoGoal.Regular -> "I'm looking for a regular teammate for $sessions."
        DuoGoal.Fun -> "I'm here for fun. Anyone up for a few $sessions?"
        DuoGoal.Practice -> when (profile.skillLevel) {
            "Beginner" -> "I'm learning the ropes and want to practice together."
            "Advanced" -> "Let's fine-tune our teamwork in $sessions."
            else -> "I'd love to get better at $sessions together."
        }
    }
    // Drop a second long game name before giving up. Never cut a name or sentence in half.
    for (count in games.size downTo 1) {
        val titles = games.take(count).joinToString(" and ")
        val text = "I play $titles$platform. $invitation ${chat.sentence}"
        if (introductionError(text) == null) return text
    }
    return null
}
