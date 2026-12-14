package com.example.duofinder.data.game

import com.example.duofinder.models.Game

/**
 * Searches by title and returns games in provider order. An empty result is distinct from a
 * failed request.
 */
interface GameRepository {
    suspend fun searchGames(query: String): Result<List<Game>>
}
