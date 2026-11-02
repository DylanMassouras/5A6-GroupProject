package com.example.duofinder.data

import com.example.duofinder.model.GroupRequest

/**
 * Creates fictional players for this local prototype. Blank image URLs deliberately
 * use the details placeholder. These entries cannot be removed by the user.
 */
fun createSampleRequests(): List<GroupRequest> = listOf(
    GroupRequest(
        id = 1,
        gameName = "Moon Quest",
        playerName = "Alex",
        platform = "PC",
        description = "Looking for two players for a relaxed evening session.",
        imageUrl = "",
        isUserCreated = false
    ),
    GroupRequest(
        id = 2,
        gameName = "Pixel Racer",
        playerName = "Sam",
        platform = "PlayStation",
        description = "Looking for people to race with this weekend.",
        imageUrl = "",
        isUserCreated = false
    ),
    GroupRequest(
        id = 3,
        gameName = "Forest Keeper",
        playerName = "Jordan",
        platform = "PC",
        description = "New player looking for a friendly group.",
        imageUrl = "",
        isUserCreated = false
    )
)
