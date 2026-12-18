package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.utils.steps.StepError

data class FormFieldState<V, M>(
    val viewState: V,
    val modelState: FormFieldModelState<M>,
    val errors: List<StepError> = listOf(),
    val isDirty: Boolean = false
) {
    val hasErrors: Boolean
        get() = errors.any()

    val errorMessage: String?
        get() = errors.maxByOrNull { it.priority }?.message
}