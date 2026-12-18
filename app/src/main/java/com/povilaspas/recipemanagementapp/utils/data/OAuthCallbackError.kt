package com.povilaspas.recipemanagementapp.utils.data

sealed interface OAuthCallbackError {
    data object Timeout : OAuthCallbackError
    data object InvalidTimeout : OAuthCallbackError
}