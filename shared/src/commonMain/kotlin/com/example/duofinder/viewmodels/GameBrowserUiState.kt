package com.example.duofinder.viewmodels

import com.example.duofinder.models.Game

data class GameBrowserUiState(
    val games: List<Game> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
