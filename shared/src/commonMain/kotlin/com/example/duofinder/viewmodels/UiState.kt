package com.example.duofinder.viewmodels

/** What a screen that loads one thing can be showing; exactly one case applies at a time. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    data class Success<T>(val data: T) : UiState<T>

    data class Error(val message: String) : UiState<Nothing>
}

val UiState<*>.isLoading: Boolean get() = this is UiState.Loading

val UiState<*>.errorMessage: String? get() = (this as? UiState.Error)?.message
