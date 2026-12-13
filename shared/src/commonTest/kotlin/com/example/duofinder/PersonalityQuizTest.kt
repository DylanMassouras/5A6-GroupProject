package com.example.duofinder

import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.toStoredProfile
import com.example.duofinder.data.toUserProfile
import com.example.duofinder.models.*
import kotlin.test.*

class PersonalityQuizTest {
    @Test fun incompleteOrInvalidAnswersHaveNoResult() {
        assertNull(personalityType(emptyList()))
        assertNull(personalityType(List(12) { -1 }))
        assertNull(personalityType(List(12) { if (it == 11) -1 else 0 }))
        assertNull(personalityType(List(12) { 2 }))
        assertNull(personalityType(List(13) { 0 }))
    }

    @Test fun everyDimensionHasThreeQuestions() {
        assertEquals(12, PersonalityQuestions.size)
        PersonalityDimension.entries.forEach { dimension ->
            assertEquals(3, PersonalityQuestions.count { it.dimension == dimension })
        }
    }

    @Test fun allSixteenTypesCanBeProduced() {
        val results = (0 until 16).map { bits ->
            val answers = PersonalityQuestions.map { question ->
                (bits shr question.dimension.ordinal) and 1
            }
            val expected = PersonalityDimension.entries.mapIndexed { index, dimension ->
                if (((bits shr index) and 1) == 0) dimension.first else dimension.second
            }.joinToString("")
            assertEquals(expected, personalityType(answers))
            expected
        }
        assertEquals(ProfileMbtiTypes.toSet(), results.toSet())
    }

    @Test fun majorityWinsIndependentlyForEachDimension() {
        // One opposing answer per dimension must not outweigh the other two.
        assertEquals("ESTJ", personalityType(List(12) { if (it < 4) 1 else 0 }))
        assertEquals("INFP", personalityType(List(12) { if (it < 4) 0 else 1 }))
        val changed = MutableList(12) { 0 }
        changed[0] = 1
        changed[4] = 1
        assertEquals("ISTJ", personalityType(changed))
    }

    @Test fun quizResultUsesExistingProfilePersistence() {
        val result = assertNotNull(personalityType(List(12) { 1 }))
        val profile = UserProfileData(userId = "owner", username = "Player_1", mbti = result,
            interests = listOf(Game(1, "Minecraft")), platform = "PC",
            skillLevel = "Beginner", playStyle = ProfilePlayStyles.first())
        assertTrue(validateProfile(profile).isValid)
        assertEquals(result, profile.toStoredProfile().toUserProfile().mbti)
        assertNotNull(validateProfile(profile.copy(mbti = "")).mbti)
    }
}
