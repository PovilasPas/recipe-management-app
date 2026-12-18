package com.povilaspas.recipemanagementapp.ui.states.ingredient

import com.povilaspas.recipemanagementapp.events.error.IngredientErrorEvent
import com.povilaspas.recipemanagementapp.events.loading.IngredientLoadingEvent
import com.povilaspas.recipemanagementapp.ui.states.OperationState
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFormState

data class IngredientEditScreenState(
    val formState: IngredientFormState = IngredientFormState(),
    val operationState: OperationState<Unit, IngredientLoadingEvent, IngredientErrorEvent> = OperationState.Idle
)