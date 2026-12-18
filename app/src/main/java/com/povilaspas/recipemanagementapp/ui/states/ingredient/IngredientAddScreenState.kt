package com.povilaspas.recipemanagementapp.ui.states.ingredient

import com.povilaspas.recipemanagementapp.ui.states.OperationState
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFormState

data class IngredientAddScreenState(
    val formState: IngredientFormState = IngredientFormState(),
    val operationState: OperationState<Unit, Unit, Unit> = OperationState.Idle
)