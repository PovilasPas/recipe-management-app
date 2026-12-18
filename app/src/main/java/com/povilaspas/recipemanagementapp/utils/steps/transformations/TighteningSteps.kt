package com.povilaspas.recipemanagementapp.utils.steps.transformations

import com.povilaspas.recipemanagementapp.utils.steps.Step
import com.povilaspas.recipemanagementapp.utils.steps.StepError
import com.povilaspas.recipemanagementapp.utils.steps.StepResult
import com.povilaspas.recipemanagementapp.utils.steps.StepValueState

object TighteningSteps {
    fun <T> required(): Step<T?, T> = Step { input ->
        when (input) {
            is StepValueState.Unavailable ->
                StepResult(StepValueState.Unavailable, listOf(StepError.RequiredError()))

            is StepValueState.Available -> {
                val value = input.value

                if (value == null) {
                    StepResult(
                        StepValueState.Unavailable,
                        listOf(StepError.RequiredError())
                    )
                } else {
                    StepResult(StepValueState.Available(value))
                }
            }
        }
    }
}