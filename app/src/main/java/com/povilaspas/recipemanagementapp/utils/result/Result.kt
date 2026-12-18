package com.povilaspas.recipemanagementapp.utils.result

sealed interface Result<out T, out E> {
    data class Success<T>(val data: T): Result<T, Nothing>
    data class Error<E>(val data: E): Result<Nothing, E>
}

inline fun <T, E> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> {
    if (this is Result.Success) {
        action(data)
    }

    return this
}

inline fun <T, E> Result<T, E>.onError(action: (E) -> Unit): Result<T, E> {
    if (this is Result.Error) {
        action(data)
    }

    return this
}