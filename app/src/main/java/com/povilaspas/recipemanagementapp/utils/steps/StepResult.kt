package com.povilaspas.recipemanagementapp.utils.steps

data class StepResult<T>(
    val state: StepValueState<T>,
    val errors: List<StepError> = emptyList()
)