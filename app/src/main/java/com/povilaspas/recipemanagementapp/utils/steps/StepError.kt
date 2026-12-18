package com.povilaspas.recipemanagementapp.utils.steps

sealed class StepError(
    val priority: Long,
    open val message: String
) {
    data class ParseError(
        override val message: String = "Invalid input format"
    ) : StepError(priority = 300, message = message)
    data class RequiredError(
        override val message: String = "This field is required"
    ) : StepError(priority = 200, message = message)
    data class ValidationError(
        val type: StepValidationErrorType,
        override val message: String
    ) : StepError(priority = type.priority, message = message)
}