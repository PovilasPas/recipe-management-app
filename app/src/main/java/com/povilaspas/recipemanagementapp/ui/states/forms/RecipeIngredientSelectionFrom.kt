package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.utils.steps.transformations.ParsingSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.TighteningSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.ValidationSteps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RecipeIngredientSelectionForm(
    startState: RecipeIngredientSelectionFormState = RecipeIngredientSelectionFormState()
) {
    private val _state = MutableStateFlow(startState)
    val state = _state.asStateFlow()

    val ingredient = FormField(
        getState = { _state.value.ingredient },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(ingredient = fieldState)
            }
        },
        transform = TighteningSteps.required()
    )
    val amount = FormField(
        getState = { _state.value.amount },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(amount = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validatePositiveDouble())
    )
    val units = FormField(
        getState = { _state.value.units },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(units = fieldState)
            }
        },
        transform = TighteningSteps.required()
    )

    fun setState(newState: RecipeIngredientSelectionFormState) {
        _state.update { newState.copy() }
    }
}