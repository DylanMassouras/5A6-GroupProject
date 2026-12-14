package com.example.duofinder.data.game

import com.example.duofinder.models.Game

/**
 * Returns the offline catalog. Negative IDs distinguish featured entries from RAWG results and
 * identify the banner slides.
 */
fun createFeaturedGames(): List<Game> {
    return listOf(
        Game(
            id = -1,
            name = "Minecraft",
            imageUrl = "https://media.rawg.io/media/games/b4e/b4e4c73d5aa4ec66bbf75375c4847a2b.jpg"
        ),
        Game(
            id = -2,
            name = "Fortnite",
            imageUrl = "https://media.rawg.io/media/screenshots/5cc/5cc1a3f085356345aa902a38af82345a.jpg"
        ),
        Game(
            id = -3,
            name = "Counter-Strike 2",
            imageUrl = "https://media.rawg.io/media/games/ec4/ec4b02bdb3eb5c6212992c19bc05697e.jpg"
        ),
        Game(
            id = -4,
            name = "Dota 2",
            imageUrl = "https://media.rawg.io/media/games/6fc/6fcf4cd3b17c288821388e6085bb0fc9.jpg"
        ),
        Game(
            id = -5,
            name = "Apex Legends",
            imageUrl = "https://media.rawg.io/media/games/737/737ea5662211d2e0bbd6f5989189e4f1.jpg"
        ),
        Game(
            id = -6,
            name = "Rocket League",
            imageUrl = "https://media.rawg.io/media/games/8cc/8cce7c0e99dcc43d66c8efd42f9d03e3.jpg"
        ),
        Game(
            id = -7,
            name = "Stardew Valley",
            imageUrl = "https://media.rawg.io/media/games/713/713269608dc8f2f40f5a670a14b2de94.jpg"
        ),
        Game(
            id = -8,
            name = "Terraria",
            imageUrl = "https://media.rawg.io/media/games/f46/f466571d536f2e3ea9e815ad17177501.jpg"
        ),
        Game(
            id = -9,
            name = "Baldur's Gate 3",
            imageUrl = "https://media.rawg.io/media/games/699/69907ecf13f172e9e144069769c3be73.jpg"
        ),
        Game(
            id = -10,
            name = "Grand Theft Auto V",
            imageUrl = "https://media.rawg.io/media/games/20a/20aa03a10cda45239fe22d035c0ebe64.jpg"
        )
    )
}
