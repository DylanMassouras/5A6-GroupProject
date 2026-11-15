package com.example.duofinder.data

import duofinder.shared.generated.resources.*
import com.example.duofinder.models.Game

// Reuses the six games and images from Assignment 2.
/**
 * Provides the game catalogue using images reused from Assignment 2.
 * Shared Compose resources let Android and Web use the same assets.
 */
fun createSampleGames(): List<Game> = listOf(
    Game(1, "Moon Quest", Res.drawable.moon),
    Game(2, "Pixel Racer", Res.drawable.pixelcar),
    Game(3, "Forest Keeper", Res.drawable.forest),
    Game(4, "Star Village", Res.drawable.star),
    Game(5, "Crystal Caverns", Res.drawable.crystal),
    Game(6, "Cloud Captain", Res.drawable.cloud)
)
