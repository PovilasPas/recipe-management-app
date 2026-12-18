package com.povilaspas.recipemanagementapp.utils.steps.transformations

import com.povilaspas.recipemanagementapp.utils.steps.Step
import com.povilaspas.recipemanagementapp.utils.steps.StepError
import com.povilaspas.recipemanagementapp.utils.steps.StepResult
import com.povilaspas.recipemanagementapp.utils.steps.StepValueState

object ParsingSteps {
    fun parseInt(): Step<String, Int> = Step { input ->
        when (input) {
            is StepValueState.Unavailable ->
                StepResult(StepValueState.Unavailable, listOf(StepError.ParseError()))

            is StepValueState.Available -> {
                val parsed = input.value.toIntOrNull()

                if (parsed == null) {
                    StepResult(StepValueState.Unavailable, listOf(StepError.ParseError()))
                } else {
                    StepResult(StepValueState.Available(parsed))
                }
            }
        }
    }

    fun parseDouble(): Step<String, Double> = Step { input ->
        when (input) {
            is StepValueState.Unavailable ->
                StepResult(StepValueState.Unavailable, listOf(StepError.ParseError()))

            is StepValueState.Available -> {
                val parsed = input.value.toDoubleOrNull()

                if (parsed == null) {
                    StepResult(StepValueState.Unavailable, listOf(StepError.ParseError()))
                } else {
                    StepResult(StepValueState.Available(parsed))
                }
            }
        }
    }
}