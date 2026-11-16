package com.example.duofinder

import com.example.duofinder.models.*
import com.example.duofinder.data.UserProfileData
import kotlin.test.*

class ProfileValidationTest {
    private val valid = UserProfileData(
        username = "LouisFelix", interests = listOf(Game(1, "Minecraft")),
        platform = "PC", skillLevel = "Intermediate", playStyle = "Casual co-op",
        friends = listOf(User("Existing friend", "", ""))
    )

    @Test
    fun requiredFieldsRejectEmptyAndWhitespaceInput() {
        val errors = validateProfile(valid.copy(
            username = "  ", interests = listOf(Game(1, " ")), platform = "",
            skillLevel = "", playStyle = " "
        ))
        assertFalse(errors.isValid)
        assertNotNull(errors.username)
        assertNotNull(errors.interests)
        assertNotNull(errors.platform)
        assertNotNull(errors.skillLevel)
        assertNotNull(errors.playStyle)
    }

    @Test
    fun limitsAcceptBoundaryAndRejectOverflow() {
        assertTrue(validateProfile(valid.copy(
            username = "x".repeat(UsernameLimit), playStyle = "x".repeat(PlayStyleLimit)
        )).isValid)
        assertNotNull(validateProfile(valid.copy(username = "x".repeat(UsernameLimit + 1))).username)
        assertNotNull(validateProfile(valid.copy(playStyle = "x".repeat(PlayStyleLimit + 1))).playStyle)
    }

    @Test
    fun saveTrimsAndDeduplicatesWithoutLosingOtherProfileData() {
        val saved = assertNotNull(validatedProfile(valid.copy(
            username = "  LouisFelix  ", playStyle = " Casual co-op ",
            interests = listOf(Game(1, " Minecraft "), Game(2, "Minecraft"), Game(3, ""), Game(4, "Custom game"))
        )))
        assertEquals(valid.username, saved.username)
        assertEquals(valid.playStyle, saved.playStyle)
        assertEquals(listOf("Minecraft", "Custom game"), saved.interests.map { it.name })
        assertEquals(valid.friends, saved.friends)
        assertEquals(valid.mbti, saved.mbti)
        assertEquals(valid.platform, saved.platform)
        assertEquals(valid.skillLevel, saved.skillLevel)
    }

    @Test
    fun invalidSubmissionDoesNotProduceAnUpdateOrMutateOriginal() {
        val draft = valid.copy(username = " ")
        assertNull(validatedProfile(draft))
        assertEquals(" ", draft.username)
        assertEquals("LouisFelix", valid.username)
    }

    @Test
    fun unsupportedChoicesAreRejected() {
        val errors = validateProfile(valid.copy(platform = "invalid", skillLevel = "invalid", mbti = "invalid"))
        assertNotNull(errors.platform)
        assertNotNull(errors.skillLevel)
        assertNotNull(errors.mbti)
    }

    @Test
    fun existingProfilesNeedMissingFieldsCompletedBeforeSaving() {
        assertNull(validatedProfile(UserProfileData()))
        assertNotNull(validatedProfile(valid))
    }
}
