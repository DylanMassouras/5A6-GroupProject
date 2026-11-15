package com.example.duofinder

import com.example.duofinder.models.*
import kotlin.test.*

class CredentialValidationTest {
    @Test
    fun emptyFormsShowRequiredErrors() {
        val errors = validateRegistration("", "", "")
        assertNotNull(errors.email)
        assertNotNull(errors.password)
        assertNotNull(errors.confirmation)
        assertFalse(validateLogin("", "").isValid)
    }

    @Test
    fun rejectsMalformedEmailAddresses() {
        listOf("player", "player@", "@example.com", "p@@example.com", "p @example.com",
            "p@example..com", ".p@example.com", "p@example.com/", "p@-example.com").forEach {
            assertNotNull(validateLogin(it, "password").email, it)
        }
    }

    @Test
    fun acceptsTrimmedEmailAndPlusAddressing() {
        assertTrue(validateLogin("  player+games@example.com  ", "password").isValid)
    }

    @Test
    fun registrationRequiresMinimumLengthAndMatchingConfirmation() {
        val short = "x".repeat(RegistrationPasswordMinimum - 1)
        val boundary = "x".repeat(RegistrationPasswordMinimum)
        assertNotNull(validateRegistration("p@example.com", short, short).password)
        assertTrue(validateRegistration("p@example.com", boundary, boundary).isValid)
        assertNotNull(validateRegistration("p@example.com", boundary, "different").confirmation)
        assertNotNull(validateRegistration("p@example.com", "        ", "        ").password)
    }

    @Test
    fun passwordWhitespaceIsNotSilentlyTrimmed() {
        assertNotNull(validateRegistration("p@example.com", " password ", "password").confirmation)
        assertTrue(validateRegistration("p@example.com", " password ", " password ").isValid)
    }

    @Test
    fun loginDoesNotApplyRegistrationStrengthRules() {
        assertTrue(validateLogin("p@example.com", "short").isValid)
        assertNotNull(validateLogin("p@example.com", "").password)
    }
}
