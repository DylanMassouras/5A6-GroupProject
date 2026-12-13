package com.example.duofinder.models

/** Informal gaming preferences, not a diagnostic or official MBTI assessment. */
enum class PersonalityDimension(val first: Char, val second: Char) {
    ENERGY('E', 'I'), INFORMATION('S', 'N'), DECISIONS('T', 'F'), STRUCTURE('J', 'P')
}

data class PersonalityQuestion(
    val dimension: PersonalityDimension,
    val prompt: String,
    val firstAnswer: String,
    val secondAnswer: String
)

val PersonalityQuestions = listOf(
    PersonalityQuestion(PersonalityDimension.ENERGY, "When joining a new squad, I usually…",
        "Start the conversation and get to know everyone", "Listen first and speak up once I feel comfortable"),
    PersonalityQuestion(PersonalityDimension.INFORMATION, "When learning a new game, I prefer…",
        "Concrete examples and practising the basics", "Exploring possibilities and discovering patterns"),
    PersonalityQuestion(PersonalityDimension.DECISIONS, "When our team disagrees on a strategy, I focus on…",
        "Comparing which option is most likely to work", "Understanding what matters to each teammate"),
    PersonalityQuestion(PersonalityDimension.STRUCTURE, "Before a gaming session, I prefer…",
        "Agreeing on a time and a plan", "Keeping our options open and deciding as we go"),
    PersonalityQuestion(PersonalityDimension.ENERGY, "After a demanding match, I recharge by…",
        "Talking it through with the group", "Taking some quiet time to myself"),
    PersonalityQuestion(PersonalityDimension.INFORMATION, "When choosing how to tackle a challenge, I trust…",
        "What we have observed and tried successfully", "An idea for a new approach we could explore"),
    PersonalityQuestion(PersonalityDimension.DECISIONS, "When giving feedback, I naturally start with…",
        "Specific observations about what could improve", "How my teammate feels and what encouragement helps"),
    PersonalityQuestion(PersonalityDimension.STRUCTURE, "For a long co-op mission, I like…",
        "Clear roles and checkpoints", "Flexible roles that change as things happen"),
    PersonalityQuestion(PersonalityDimension.ENERGY, "In voice chat, I tend to…",
        "Think aloud and develop ideas through discussion", "Think things through before sharing an idea"),
    PersonalityQuestion(PersonalityDimension.INFORMATION, "What draws me into a new game is often…",
        "Its concrete mechanics and hands-on gameplay", "Its possibilities, concepts, and things to discover"),
    PersonalityQuestion(PersonalityDimension.DECISIONS, "When choosing a team goal, I put more weight on…",
        "A consistent comparison of costs and benefits", "Our shared values and everyone's experience"),
    PersonalityQuestion(PersonalityDimension.STRUCTURE, "When our plan unexpectedly changes, I prefer to…",
        "Settle on an updated plan before continuing", "Adapt as we go and see where it leads")
)

/** Three choices per dimension ensure a majority without arbitrary tie-breaking. */
fun personalityType(answers: List<Int>): String? {
    if (answers.size != PersonalityQuestions.size || answers.any { it !in 0..1 }) return null
    return PersonalityDimension.entries.joinToString("") { dimension ->
        val firstVotes = PersonalityQuestions.indices.count {
            PersonalityQuestions[it].dimension == dimension && answers[it] == 0
        }
        (if (firstVotes >= 2) dimension.first else dimension.second).toString()
    }
}
