package com.example.duofinder.data.game

import com.example.duofinder.models.Game

fun createFeaturedGames(): List<Game> {
    return listOf(
        Game(id = -1, name = "Minecraft"),
        Game(id = -2, name = "Fortnite"),
        Game(id = -3, name = "Counter-Strike 2"),
        Game(id = -4, name = "Dota 2"),
        Game(id = -5, name = "Apex Legends"),
        Game(id = -6, name = "Rocket League"),
        Game(id = -7, name = "Stardew Valley"),
        Game(id = -8, name = "Terraria"),
        Game(id = -9, name = "Baldur's Gate 3"),
        Game(id = -10, name = "Grand Theft Auto V")
    )
}
