package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientWithConversionData
import com.povilaspas.recipemanagementapp.utils.steps.transformations.TrivialSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.ValidationSteps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RecipeForm(
    startState: RecipeFormState = RecipeFormState()
) {
    private val _state = MutableStateFlow(startState)
    val state = _state.asStateFlow()

    val image = FormField(
        getState = { _state.value.image },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(image = fieldState)
            }
        },
        transform = TrivialSteps.passthrough()
    )
    val name = FormField(
        getState = { _state.value.name },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(name = fieldState)
            }
        },
        transform = ValidationSteps
            .validateNotBlank()
            .then(
                ValidationSteps.validateMatchesRegex(
                    Regex("[\\p{L}\\p{N} _-]+")
                )
            )
    )
    val ingredients = FormField(
        getState = { _state.value.ingredients },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(ingredients = fieldState)
            }
        },
        transform = ValidationSteps
            .validateNotEmpty<List<RecipeIngredientWithConversionData>>()
            .then(ValidationSteps.validateUniqueBy { item -> item.recipeIngredient.ingredient.id })
    )

    fun setState(newState: RecipeFormState) {
        _state.update { newState.copy() }
    }
}