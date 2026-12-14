package com.example.duofinder

import com.example.duofinder.data.profile.Profile
import com.example.duofinder.viewmodels.GroupChatState
import kotlin.test.*

class ChatAvatarTest {
    private val first = Profile("a", "Alex", "a.png")
    private val second = Profile("b", "Alex", "b.png")

    @Test fun picturesBelongToIdsEvenWithMatchingNames() {
        val state = GroupChatState().withProfiles(listOf(first, second))
        assertEquals("a.png", state.avatarUrls["a"])
        assertEquals("b.png", state.avatarUrls["b"])
        assertNull(state.avatarUrls["unknown"])
    }

    @Test fun refreshUpdatesOrRemovesPictures() {
        val state = GroupChatState().withProfiles(listOf(first, second))
        val updated = state.withProfiles(listOf(first.copy(avatarUrl = "new.png"), second.copy(avatarUrl = null)))
        assertEquals("new.png", updated.avatarUrls["a"])
        assertNull(updated.avatarUrls["b"])
        assertNull(updated.withProfiles(listOf(first.copy(avatarUrl = " "))).avatarUrls["a"])
        assertTrue(updated.withProfiles(emptyList()).avatarUrls.isEmpty())
    }

    @Test fun temporaryLookupFailureKeepsLastPicture() {
        val state = GroupChatState().withProfiles(listOf(first))
        assertEquals("a.png", state.withProfiles(null).avatarUrls["a"])
    }
}
