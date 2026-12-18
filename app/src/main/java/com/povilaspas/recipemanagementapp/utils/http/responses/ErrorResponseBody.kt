package com.povilaspas.recipemanagementapp.utils.http.responses

sealed class ErrorResponseBody(open val message: String) {
    data class StatusError(override val message: String, val code: Int) : ErrorResponseBody(message = message)
    data class NetworkError(override val message: String = "Network error") : ErrorResponseBody(message = message)
    data class GenericError(override val message: String = "Generic error") : ErrorResponseBody(message = message)
}