package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.utils.steps.transformations.ParsingSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.TighteningSteps
import com.povilaspas.recipemanagementapp.utils.steps.transformations.ValidationSteps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ConversionForm(
    startState: ConversionFormState = ConversionFormState()
) {
    private val _state = MutableStateFlow(startState)
    val state = _state.asStateFlow()

    val sourceAmount = FormField(
        getState = { _state.value.sourceAmount },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(sourceAmount = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validatePositiveDouble())
    )
    val sourceUnit = FormField(
        getState = { _state.value.sourceUnit },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(sourceUnit = fieldState)
            }
        },
        transform = TighteningSteps.required()
    )
    val targetAmount = FormField(
        getState = { _state.value.targetAmount },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(targetAmount = fieldState)
            }
        },
        transform = ParsingSteps
            .parseDouble()
            .then(ValidationSteps.validatePositiveDouble())
    )
    val targetUnit = FormField(
        getState = { _state.value.targetUnit },
        setState = { fieldState ->
            _state.update { previous ->
                previous.copy(targetUnit = fieldState)
            }
        },
        transform = TighteningSteps.required()
    )

    fun setState(newState: ConversionFormState) {
        _state.update { newState.copy() }
    }
}