package com.example.duofinder

import com.example.duofinder.data.toUserProfile
import com.example.duofinder.data.toStoredProfile
import com.example.duofinder.data.profile.Profile
import com.example.duofinder.data.profile.creationValues
import com.example.duofinder.models.validatedProfile
import kotlinx.serialization.json.Json
import kotlin.test.*

class ProfileMappingTest {
    @Test fun databaseNamesAndMultiplePlatformsSurviveProfileEditing() {
        val json = Json { ignoreUnknownKeys = true }
        val row = json.decodeFromString<Profile>("""{"id":"id-1","username":"Player_1",
            "favourite_games":["Minecraft","Custom title"],"platforms":["PC","Xbox"],
            "skill_level":"Beginner","play_preferences":"Co-op","mbti":"INFP","avatar_url":"unchanged"}""")
        val profile = assertNotNull(validatedProfile(row.toUserProfile().copy(username = "Player_2")))
        val saved = profile.toStoredProfile()
        assertEquals(listOf("PC", "Xbox"), saved.platforms)
        assertEquals(row.favouriteGames, saved.favouriteGames)
        assertEquals("id-1", saved.id)
        assertEquals("INFP", saved.mbti)
        assertEquals("unchanged", saved.avatarUrl)
        val payload = saved.creationValues().toString()
        assertTrue("favourite_games" in payload)
        assertFalse("created_at" in payload)
        assertFalse("password" in payload)
    }
}
