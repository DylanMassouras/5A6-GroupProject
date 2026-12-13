package com.example.duofinder

import com.example.duofinder.models.GroupRequest
import com.example.duofinder.ui.screens.formatCountdown
import com.example.duofinder.ui.screens.formatLocalStart
import com.example.duofinder.ui.screens.lobbyRing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LobbyTest {
    private fun lobby(capacity: Int, others: Int) = GroupRequest(
        "s", "host", "Apex", "Host", "PC", "", "",
        capacity = capacity, additionalPlayerCount = others
    )

    @Test
    fun circlesShrinkAsCapacityGrows() {
        val small = lobbyRing(4, 400f, 400f).circleSize
        val large = lobbyRing(12, 400f, 400f).circleSize
        assertTrue(large < small)
        assertEquals(12, lobbyRing(12, 400f, 400f).slots.size)
    }

    @Test
    fun circleSizeStaysWithinBounds() {
        assertEquals(96f, lobbyRing(2, 2000f, 2000f).circleSize)
        assertEquals(40f, lobbyRing(30, 200f, 200f).circleSize)
    }

    @Test
    fun firstSlotIsAtTheTop() {
        val first = lobbyRing(5, 300f, 300f).slots.first()
        assertEquals(0f, first.x, 0.001f)
        assertTrue(first.y < 0f)
    }

    @Test
    fun formatsStartInTheGivenTimeZone() {
        val utc = kotlinx.datetime.TimeZone.UTC
        val est = kotlinx.datetime.FixedOffsetTimeZone(kotlinx.datetime.UtcOffset(hours = -5))
        val noon = kotlin.time.Instant.parse("2026-12-12T21:30:00Z").toEpochMilliseconds()
        assertEquals("9:30 PM", formatLocalStart(noon, noon, utc))
        assertEquals("4:30 PM", formatLocalStart(noon, noon, est))
        assertEquals("Dec 12, 9:30 PM", formatLocalStart(noon, noon + 86_400_000L, utc))
    }

    @Test
    fun formatsCountdown() {
        assertEquals("1:05", formatCountdown(65_000))
        assertEquals("1:01:01", formatCountdown(3_661_000))
        assertEquals("0:00", formatCountdown(-5))
    }

    @Test
    fun hostCanProceedOnlyWithMoreThanTwoPlayersAndAnUnfilledLobby() {
        assertFalse(lobby(5, 1).canProceedUnfilled)
        assertTrue(lobby(5, 2).canProceedUnfilled)
        assertFalse(lobby(3, 2).canProceedUnfilled)
    }
}
