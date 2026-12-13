package com.example.duofinder.data.game

import com.example.duofinder.models.Game

interface GameRepository {
    suspend fun searchGames(query: String): Result<List<Game>>
}
