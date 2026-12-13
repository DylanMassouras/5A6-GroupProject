package com.example.duofinder

import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.profile.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import com.example.duofinder.models.*
import com.example.duofinder.viewmodels.accountErrorMessage
import kotlin.test.*

class ProfileAssistantTest {
    private val player = UserProfileData(
        username = "Player_1", platform = "PC", skillLevel = "Beginner", playStyle = "Co-op",
        interests = listOf(Game(1, "Minecraft")), introduction = "My original intro"
    )

    @Test fun answersAndCurrentDraftShapePreviewWithoutChangingIt() {
        val regular = assertNotNull(suggestIntroduction(player, DuoGoal.Regular, TeamChat.Pings))
        assertTrue("Minecraft on PC" in regular && "co-op" in regular && "pings" in regular)
        val practice = assertNotNull(suggestIntroduction(player, DuoGoal.Practice, TeamChat.Voice))
        assertTrue("learning" in practice && "voice chat" in practice)
        assertNotEquals(regular, practice)
        assertEquals("My original intro", player.introduction)
        assertEquals(regular, suggestIntroduction(player.copy(mbti = "ESFP"), DuoGoal.Regular, TeamChat.Pings))
    }

    @Test fun everyChoiceProducesBoundedTextWithoutExposingPrivateFields() {
        for (style in ProfilePlayStyles) for (skill in ProfileSkillLevels) {
            val draft = player.copy(playStyle = style, skillLevel = skill, userId = "private-id")
            for (goal in DuoGoal.entries) for (chat in TeamChat.entries) {
                val text = assertNotNull(suggestIntroduction(draft, goal, chat))
                assertTrue(text.length in 1..IntroductionLimit)
                assertFalse(listOf(draft.username, "private-id", draft.mbti, "My original intro").any { it in text })
            }
        }
    }

    @Test fun missingOrUnusableGamesLeaveManualEntryAvailable() {
        for (name in listOf("", "   ", "a\nb", "a".repeat(IntroductionLimit))) {
            val draft = player.copy(interests = listOf(Game(1, name)))
            assertNull(suggestIntroduction(draft, DuoGoal.Fun, TeamChat.Flexible))
        }
        val custom = player.copy(interests = listOf(Game(1, "a".repeat(300))), introduction = "  Hi!  ")
        assertEquals("Hi!", validatedProfile(custom)?.introduction)
    }

    @Test fun customGamesAreDeduplicatedAndLongSecondNameIsDroppedWhole() {
        val draft = player.copy(platform = "Other", interests = listOf(
            Game(1, "  Celeste "), Game(2, "celeste"), Game(3, "Portal 2"), Game(4, "Third")
        ))
        val text = assertNotNull(suggestIntroduction(draft, DuoGoal.Fun, TeamChat.Voice))
        assertTrue("Celeste and Portal 2" in text)
        assertFalse("Other" in text || "Third" in text)
        val long = draft.copy(interests = draft.interests.take(1) + Game(5, "x".repeat(280)))
        val short = assertNotNull(suggestIntroduction(long, DuoGoal.Regular, TeamChat.Pings))
        assertTrue("Celeste." in short)
        assertFalse("xx" in short)
    }

    @Test fun optionalAndManualTextUseTheSameLimitsAsEditedSuggestions() {
        assertNotNull(validatedProfile(player.copy(introduction = null)))
        assertEquals("", validatedProfile(player.copy(introduction = "   "))?.introduction)
        val max = "a".repeat(280)
        assertEquals(max, validatedProfile(player.copy(introduction = max))?.introduction)
        assertNull(validatedProfile(player.copy(introduction = max + "a")))
        assertNotNull(introductionError(max + "a"))
    }

    @Test fun unavailableColumnExplainsHowToSaveCoreProfile() {
        val error = IllegalStateException("PGRST204 missing introduction column")
        assertTrue("clear the introduction" in accountErrorMessage(error))
    }

    @Test fun disabledOrCustomOnlyNeverCallsTheService() = runTest {
        val preset = introductionRequest(player, DuoGoal.Fun, TeamChat.Voice, IntroTone.Playful)
        val custom = introductionRequest(player.copy(interests = listOf(Game(1, "Custom"))),
            DuoGoal.Fun, TeamChat.Voice, IntroTone.Playful)
        assertNull(custom)
        val expected = IntroPreview("Local", IntroSource.Local)
        assertEquals(expected, generateIntroduction("Local", preset, false) { fail("Disabled") })
        assertEquals(expected, generateIntroduction("Local", custom, true) { fail("Custom only") })
    }

    @Test fun providerFailuresUseLocalDraftAndCancellationIsRespected() = runTest {
        val request = assertNotNull(introductionRequest(player, DuoGoal.Fun, TeamChat.Voice, IntroTone.Friendly))
        val expected = IntroPreview("Local", IntroSource.Fallback)
        for (bad in listOf("", "  ", "x".repeat(281), "line\nbreak")) {
            assertEquals(expected, generateIntroduction("Local", request, true) { bad })
        }
        assertEquals(expected, generateIntroduction("Local", request, true) { error("Offline") })
        assertEquals(expected, generateIntroduction("Local", request, true) { delay(11_000); "Late" })
        assertFailsWith<CancellationException> {
            generateIntroduction("Local", request, true) { throw CancellationException() }
        }
    }
}
