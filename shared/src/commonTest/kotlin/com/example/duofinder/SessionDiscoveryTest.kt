package com.example.duofinder

import com.example.duofinder.models.GroupRequest
import com.example.duofinder.models.filterSessions
import kotlin.test.*

class SessionDiscoveryTest {
    private fun post(id: String, game: String = "Pixel Racer", platform: String = "PC",
        host: String = "Dylan", capacity: Int = 4, players: Int? = 0, start: Long = 1000) =
        GroupRequest(id, "host", game, host, platform, "", "", start, capacity, players)

    @Test fun searchAndBothFiltersMustAllMatch() {
        val posts = listOf(post("match"), post("platform", platform = "Xbox"),
            post("game", game = "Moon Quest"), post("host", host = "Amara"))
        assertEquals(listOf("match"), posts.filterSessions("  dYlAn  ", "pixel racer", "pc").map { it.id })
        assertEquals(posts, posts.filterSessions("   "))
        assertTrue(posts.filterSessions("unknown").isEmpty())
        assertEquals(2, posts.filterSessions("PIXEL", platform = "PC").size)
    }

    @Test fun spotsCountHostOnceAndNeverBecomeNegative() {
        assertEquals(3, post("empty").availableSpots)
        assertEquals(1, post("joined", players = 2).availableSpots)
        assertTrue(post("full", players = 3).isFull)
        assertEquals(0, post("overflow", players = 10).availableSpots)
        assertNull(post("unknown", players = null).availableSpots)
        assertFalse(post("unknown", players = null).isFull)
        assertEquals(2, post("left", players = 1).availableSpots)
        assertEquals(4, post("edited", capacity = 6, players = 1).availableSpots)
    }

    @Test fun sessionExpiresExactlyAtStartTime() {
        val request = post("expiry")
        assertFalse(request.isExpired(999))
        assertTrue(request.isExpired(1000))
        assertTrue(request.isExpired(1001))
        assertFalse(request.copy(sessionStartTime = null).isExpired(1001))
    }
}
