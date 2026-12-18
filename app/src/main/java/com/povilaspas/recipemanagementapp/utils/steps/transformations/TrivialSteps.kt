package com.povilaspas.recipemanagementapp.utils.steps.transformations

import com.povilaspas.recipemanagementapp.utils.steps.Step
import com.povilaspas.recipemanagementapp.utils.steps.StepResult

object TrivialSteps {
    fun <T> passthrough(): Step<T, T> = Step { StepResult(it) }
}