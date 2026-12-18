package com.povilaspas.recipemanagementapp.events.error

sealed interface DatabaseErrorEvent {
    data class InitializationFailed(val message: String?) : DatabaseErrorEvent
}