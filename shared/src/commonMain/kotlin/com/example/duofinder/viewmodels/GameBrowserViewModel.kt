package com.example.duofinder.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duofinder.data.game.GameRepository
import com.example.duofinder.models.Game
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Cancels the previous search when a new one starts. A blank query restores featured games
 * without a network request.
 */
class GameBrowserViewModel(
    private val repository: GameRepository,
    private val featuredGames: List<Game>
) : ViewModel() {

    private val mutableState = MutableStateFlow(
        GameBrowserUiState(games = featuredGames)
    )

    val state = mutableState.asStateFlow()

    private var searchJob: Job? = null

    fun searchGames(query: String) {
        searchJob?.cancel()

        val searchText = query.trim()

        if (searchText.isBlank()) {
            mutableState.value = GameBrowserUiState(
                games = featuredGames
            )
            return
        }

        mutableState.value = GameBrowserUiState(
            isLoading = true
        )

        searchJob = viewModelScope.launch {
            val result = repository.searchGames(searchText)

            ensureActive()

            if (result.isSuccess) {
                val games = result.getOrThrow()

                mutableState.value = GameBrowserUiState(
                    games = games.take(10)
                )
            } else {
                mutableState.value = GameBrowserUiState(
                    errorMessage = "Could not search games. Please try again."
                )
            }
        }
    }
}
