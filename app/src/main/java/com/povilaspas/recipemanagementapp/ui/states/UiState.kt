package com.povilaspas.recipemanagementapp.ui.states

sealed interface UiState<out T, out P, out E> {
    data class Success<T>(val data: T) : UiState<T, Nothing, Nothing>
    data class Loading<P>(val progress: P) : UiState<Nothing, P, Nothing>
    data class Error<E>(val error: E): UiState<Nothing, Nothing, E>
}