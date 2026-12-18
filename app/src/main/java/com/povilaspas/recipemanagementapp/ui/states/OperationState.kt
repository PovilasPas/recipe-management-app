package com.povilaspas.recipemanagementapp.ui.states

sealed interface OperationState<out T, out P, out E> {
    data object Idle : OperationState<Nothing, Nothing, Nothing>
    data class Success<T>(val data: T) : OperationState<T, Nothing, Nothing>
    data class Loading<P>(val data: P) : OperationState<Nothing, P, Nothing>
    data class Error<E>(val data: E) : OperationState<Nothing, Nothing, E>
}