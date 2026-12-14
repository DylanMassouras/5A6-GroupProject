package com.example.duofinder.viewmodels

import com.example.duofinder.models.Game

/** Holds the visible game list and distinguishes search errors from an empty successful response. */
data class GameBrowserUiState(
    val games: List<Game> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
