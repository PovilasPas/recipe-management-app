package com.povilaspas.recipemanagementapp.events.error

sealed interface RecipeErrorEvent {
    data object NotFound : RecipeErrorEvent
}