package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.utils.steps.transformations.ParsingSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.TighteningSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.TrivialSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.ValidationSteps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class IngredientFrom(
    startState: IngredientFormState = IngredientFormState()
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
    val unitDimension = FormField(
        getState = { _state.value.unitDimension },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(unitDimension = fieldState)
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
    val calories = FormField(
        getState = { _state.value.calories },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(calories = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validateNonNegativeDouble())
    )
    val fat = FormField(
        getState = { _state.value.fat },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(fat = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validateNonNegativeDouble())
    )
    val protein = FormField(
        getState = { _state.value.protein },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(protein = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validateNonNegativeDouble())
    )
    val carbohydrates = FormField(
        getState = { _state.value.carbohydrates },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(carbohydrates = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validateNonNegativeDouble())
    )

    fun setState(newState: IngredientFormState) {
        _state.update { newState.copy() }
    }
}
