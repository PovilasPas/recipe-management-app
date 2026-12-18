package com.povilaspas.recipemanagementapp.utils.steps

sealed class StepValidationErrorType(val priority: Long) {
    data object Positive : StepValidationErrorType(priority = 50)
    data object Regex : StepValidationErrorType(priority = 30)
    data object Blank : StepValidationErrorType(priority = 90)
    data object Empty : StepValidationErrorType(priority = 100)
    data object Unique : StepValidationErrorType(priority = 80)
    data object NonNegative : StepValidationErrorType(priority = 40)
}