package com.example.duofinder

import com.example.duofinder.data.group.SavedGroup
import com.example.duofinder.ui.screens.matchingGroups
import com.example.duofinder.ui.components.roster
import com.example.duofinder.viewmodels.*
import kotlin.test.*

class GroupDirectoryTest {
    private val team = SavedGroup("alpha", "one", "After Hours", "Casual co-op", "")
    private val other = SavedGroup("beta", "two", "Weekend", "Ranked", "")
    @Test fun combinesSearchAndOwner() {
        val groups = listOf(team, other)
        assertEquals(listOf(team), groups.matchingGroups("  CO-OP ", null))
        assertEquals(listOf(other), groups.matchingGroups("week", "two"))
        assertTrue(groups.matchingGroups("ranked", "one").isEmpty())
        assertEquals(groups, groups.matchingGroups("", null))
    }
    @Test fun rosterShowsOwnerOnceAndKeepsPhotos() {
        val player = MemberInfo("two", "Sam", "player.png")
        val state = GroupsState(members = mapOf("alpha" to listOf(player, MemberInfo("one","Alex"), player)),
            ownerNames = mapOf("one" to "Alex"), ownerPhotos = mapOf("one" to "host.png"))
        assertEquals(listOf(MemberInfo("one","Alex","host.png"), player), state.roster(team))
    }
}
