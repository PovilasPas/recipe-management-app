package com.povilaspas.recipemanagementapp.events.error

sealed interface IngredientErrorEvent {
    data object NotFound : IngredientErrorEvent
}