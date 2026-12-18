package com.povilaspas.recipemanagementapp.events.loading

sealed interface IngredientLoadingEvent {
    data object InitialLoad : IngredientLoadingEvent
    data object Operation : IngredientLoadingEvent
}