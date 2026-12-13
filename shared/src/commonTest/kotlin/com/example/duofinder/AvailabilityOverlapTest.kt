package com.example.duofinder

import com.example.duofinder.scheduling.AvailabilityWindow
import com.example.duofinder.scheduling.findOverlaps
import com.example.duofinder.scheduling.mergeBlocks
import com.example.duofinder.scheduling.windowsToBlocks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AvailabilityOverlapTest {
    private fun w(user: String, day: Int, from: Int, to: Int) = AvailabilityWindow(user, day, from * 60, to * 60)

    @Test
    fun everyoneOverlapRanksFirst() {
        val windows = listOf(w("a", 4, 18, 23), w("b", 4, 20, 24), w("c", 4, 20, 22), w("a", 5, 10, 14), w("b", 5, 10, 14))
        val slots = findOverlaps(windows, listOf("a", "b", "c"))

        assertEquals(4, slots.first().dayOfWeek)
        assertEquals(20 * 60, slots.first().startMinute)
        assertEquals(22 * 60, slots.first().endMinute)
        assertTrue(slots.first().everyone)
        assertEquals(setOf("a", "b"), slots.first { it.dayOfWeek == 5 }.userIds)
    }

    @Test
    fun shortOrSoloOverlapsAreIgnored() {
        val windows = listOf(w("a", 0, 10, 11), w("b", 0, 10, 11), w("a", 1, 9, 12), w("b", 2, 9, 12))
        assertEquals(emptyList(), findOverlaps(windows.take(1) + w("b", 0, 10, 11).copy(startMinute = 10 * 60 + 30), listOf("a", "b")))
        assertEquals(emptyList(), findOverlaps(windows.drop(2), listOf("a", "b")))
    }

    @Test
    fun blocksRoundTrip() {
        val windows = mergeBlocks("a", setOf(1 to 9, 1 to 10, 1 to 11, 3 to 0))
        assertEquals(listOf(18 * 60 to 24 * 60), windows.filter { it.dayOfWeek == 1 }.map { it.startMinute to it.endMinute })
        assertEquals(setOf(1 to 9, 1 to 10, 1 to 11, 3 to 0), windowsToBlocks(windows))
    }
}
