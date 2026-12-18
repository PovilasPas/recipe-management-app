package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.utils.steps.Step
import com.povilaspas.recipemanagementapp.utils.steps.StepValueState

class FormField<V, M> (
    private val getState: () -> FormFieldState<V, M>,
    private val setState: (FormFieldState<V, M>) -> Unit,
    private val transform: Step<V, M>,
) {
    init {
        sync(
            value = get(),
            toggleDirty = false
        )
    }

    fun set(value: V) {
        sync(
            value = value,
            toggleDirty = true
        )
    }

    fun get(): V {
        return getState().viewState
    }

    private fun sync(value: V, toggleDirty: Boolean) {
        val result = transform.invoke(value)
        val currentState = getState()

        when (result.state) {
            is StepValueState.Unavailable -> {
                setState(
                    currentState.copy(
                        viewState = value,
                        modelState = FormFieldModelState.Unavailable,
                        errors = result.errors,
                        isDirty = toggleDirty
                    )
                )
            }
            is StepValueState.Available -> {
                val transformed = result.state.value

                setState(
                    currentState.copy(
                        viewState = value,
                        modelState = FormFieldModelState.Available(transformed),
                        errors = result.errors,
                        isDirty = toggleDirty
                    )
                )
            }
        }
    }
}