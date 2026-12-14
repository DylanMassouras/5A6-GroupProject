package com.example.duofinder.data.game

import com.example.duofinder.models.Game
import kotlinx.serialization.Serializable

/** Decodes one search-games response item before converting it to a selectable game. */
@Serializable
data class GameSearchResult(
    val id: Int,
    val name: String,
    val imageUrl: String? = null
) {
    fun toGame(): Game {
        return Game(
            id = id,
            name = name,
            imageUrl = imageUrl
        )
    }
}
