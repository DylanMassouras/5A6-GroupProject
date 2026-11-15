package com.example.duofinder.auth

import com.example.duofinder.di.AppModule
import com.example.duofinder.data.session.GameSession
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

class SupabaseAuthManualTest {

    @Test
    fun verifySessionValidation() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "session-validation") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val auth = AppModule.authRepository
            val sessions = AppModule.sessionRepository
            val unexpectedlyCreated = mutableListOf<GameSession>()

            try {
                auth.signIn(
                    email = "dylan.massouras@gmail.com",
                    password = password
                ).getOrThrow()

                try {
                    val invalidCapacity = sessions.createSession(
                        gameName = "Backend Validation Check",
                        platform = "PC",
                        sessionStartTime =
                            (Clock.System.now() + 1.hours).toString(),
                        capacity = 1
                    )

                    invalidCapacity.getOrNull()?.let {
                        unexpectedlyCreated.add(it)
                    }

                    assertTrue(
                        invalidCapacity.exceptionOrNull()
                            is IllegalArgumentException,
                        "Capacity below two should be rejected."
                    )

                    val pastStartTime = sessions.createSession(
                        gameName = "Backend Validation Check",
                        platform = "PC",
                        sessionStartTime =
                            (Clock.System.now() - 1.hours).toString(),
                        capacity = 3
                    )

                    pastStartTime.getOrNull()?.let {
                        unexpectedlyCreated.add(it)
                    }

                    assertTrue(
                        pastStartTime.isFailure,
                        "A start time in the past should be rejected."
                    )
                } finally {
                    unexpectedlyCreated.map {
                        sessions.deleteSession(it.id)
                    }.forEach {
                        it.getOrThrow()
                    }
                }
            } finally {
                auth.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun verifySessionFilters() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "session-filters") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val auth = AppModule.authRepository
            val sessions = AppModule.sessionRepository
            val created = mutableListOf<GameSession>()

            val game = "Backend Test ${UUID.randomUUID()}"
            val otherGame = "$game Other"
            val startTime = (Clock.System.now() + 1.hours).toString()

            try {
                auth.signIn(
                    email = "dylan.massouras@gmail.com",
                    password = password
                ).getOrThrow()

                try {
                    listOf(
                        game to "PC",
                        game to "PlayStation",
                        otherGame to "PC"
                    ).forEach { (gameName, platform) ->
                        created.add(
                            sessions.createSession(
                                gameName = gameName,
                                platform = platform,
                                sessionStartTime = startTime,
                                capacity = 3,
                                description = "Temporary filter verification"
                            ).getOrThrow()
                        )
                    }

                    val all = sessions.listSessions().getOrThrow()
                    assertTrue(
                        all.map { it.id }.containsAll(created.map { it.id })
                    )

                    val byGame = sessions.listSessions(
                        gameName = game
                    ).getOrThrow()

                    assertEquals(
                        created.take(2).map { it.id }.toSet(),
                        byGame.map { it.id }.toSet()
                    )

                    val byPlatform = sessions.listSessions(
                        platform = "PC"
                    ).getOrThrow()

                    assertTrue(byPlatform.all { it.platform == "PC" })
                    assertTrue(
                        byPlatform.map { it.id }.containsAll(
                            listOf(created[0].id, created[2].id)
                        )
                    )

                    val combined = sessions.listSessions(
                        gameName = game,
                        platform = "PC"
                    ).getOrThrow()

                    assertEquals(
                        listOf(created[0].id),
                        combined.map { it.id }
                    )
                } finally {
                    created.map { sessions.deleteSession(it.id) }
                        .forEach { it.getOrThrow() }
                }
            } finally {
                auth.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun verifySessionManagement() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "session") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val auth = AppModule.authRepository
            val sessions = AppModule.sessionRepository

            try {
                val user = auth.signIn(
                    email = "dylan.massouras@gmail.com",
                    password = password
                ).getOrThrow()

                val created = sessions.createSession(
                    gameName = "Backend Test Game",
                    platform = "PC",
                    sessionStartTime =
                        (Clock.System.now() + 1.hours).toString(),
                    capacity = 3,
                    description = "Temporary backend verification"
                ).getOrThrow()

                try {
                    assertEquals(user.id, created.hostId)
                    assertEquals(
                        created,
                        sessions.findSession(created.id).getOrThrow()
                    )

                    val updated = sessions.updateSession(
                        created.copy(
                            capacity = 4,
                            description = "Updated backend verification"
                        )
                    ).getOrThrow()

                    assertEquals(4, updated.capacity)
                    assertEquals(
                        "Updated backend verification",
                        updated.description
                    )
                    assertEquals(
                        updated,
                        sessions.findSession(created.id).getOrThrow()
                    )
                } finally {
                    sessions.deleteSession(created.id).getOrThrow()
                }

                assertNull(
                    sessions.findSession(created.id).getOrThrow()
                )
            } finally {
                auth.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun verifyProfileUpdate() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "profile-update") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val auth = AppModule.authRepository
            val profiles = AppModule.profileRepository

            try {
                val user = auth.signIn(
                    email = "dylan.massouras@gmail.com",
                    password = password
                ).getOrThrow()

                val original = checkNotNull(
                    profiles.findProfile(user.id).getOrThrow()
                ) {
                    "Create your profile before running this check."
                }

                val updated = original.copy(
                    playPreferences =
                        if (original.playPreferences == "Backend update check") {
                            "Another backend update check"
                        } else {
                            "Backend update check"
                        }
                )

                try {
                    val result = profiles.updateProfile(updated).getOrThrow()
                    assertEquals(updated, result)

                    val saved = profiles.findProfile(user.id).getOrThrow()
                    assertEquals(updated, saved)
                } finally {
                    profiles.updateProfile(original).getOrThrow()
                }

                assertEquals(
                    original,
                    profiles.findProfile(user.id).getOrThrow()
                )
            } finally {
                auth.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun verifyProfileCreationAndRetrieval() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "profile") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val auth = AppModule.authRepository
            val profiles = AppModule.profileRepository

            try {
                val user = auth.signIn(
                    email = "dylan.massouras@gmail.com",
                    password = password
                ).getOrThrow()

                val existing = profiles.findProfile(user.id).getOrThrow()

                val profile = existing ?: profiles.createProfile(
                    username = "DylanMassouras"
                ).getOrThrow()

                assertEquals(user.id, profile.id)

                val savedProfile = profiles.findProfile(user.id).getOrThrow()

                assertEquals(profile, savedProfile)
            } finally {
                auth.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun saveSessionBeforeRestart() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "save-session") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val user = AppModule.authRepository.signIn(
                email = "dylan.massouras@gmail.com",
                password = password
            ).getOrThrow()

            assertEquals("dylan.massouras@gmail.com", user.email)

            // Leave the session saved for the next process.
        }
    }

    @Test
    fun restoreSessionAfterRestart() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "restore-session") {
            return@runBlocking
        }

        withTimeout(30_000) {
            val repository = AppModule.authRepository

            try {
                val user = repository.currentUser.first()

                assertEquals(
                    "dylan.massouras@gmail.com",
                    user?.email,
                    "The saved session was not restored."
                )
            } finally {
                repository.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun verifyLoginAndLogout() = runBlocking {
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "login") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val repository = AppModule.authRepository

            try {
                val user = repository.signIn(
                    email = "dylan.massouras@gmail.com",
                    password = password
                ).getOrThrow()

                assertEquals(
                    "dylan.massouras@gmail.com",
                    user.email
                )
            } finally {
                repository.signOut().getOrThrow()
            }
        }
    }

    @Test
    fun verifySignup() = runBlocking {
        // Run only when explicitly enabled locally.
        if (System.getenv("DUOFINDER_AUTH_CHECK") != "signup") {
            return@runBlocking
        }

        val password = requireNotNull(
            System.getenv("DUOFINDER_TEST_PASSWORD")
        ) {
            "Enter the test password locally before running."
        }

        withTimeout(30_000) {
            val user = AppModule.authRepository.signUp(
                email = "dylan.massouras@gmail.com",
                password = password
            ).getOrThrow()

            assertNull(
                user,
                "Expected email confirmation before signing in."
            )
        }
    }
}
