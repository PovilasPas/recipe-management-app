package com.povilaspas.recipemanagementapp.utils.steps.transformations

import com.povilaspas.recipemanagementapp.utils.steps.Step
import com.povilaspas.recipemanagementapp.utils.steps.StepError
import com.povilaspas.recipemanagementapp.utils.steps.StepResult
import com.povilaspas.recipemanagementapp.utils.steps.StepValidationErrorType
import com.povilaspas.recipemanagementapp.utils.steps.StepValueState

object ValidationSteps {
    fun <T> validate(
        errorType: StepValidationErrorType,
        message: String,
        predicate: (value: T) -> Boolean
    ): Step<T, T> = Step { input ->
        when (input) {
            is StepValueState.Unavailable ->
                StepResult(
                    StepValueState.Unavailable,
                    listOf(StepError.ValidationError(errorType, message))
                )
            is StepValueState.Available -> {
                val value = input.value

                if (predicate(value)) {
                    StepResult(StepValueState.Available(value))
                } else {
                    StepResult(
                        StepValueState.Available(value),
                        listOf(StepError.ValidationError(errorType, message))
                    )
                }
            }
        }
    }

    fun validatePositiveInt(
        message: String = "This value should be positive"
    ) =
        validate<Int>(
            errorType = StepValidationErrorType.Positive,
            message = message
        ) { value -> value > 0 }

    fun validatePositiveLong(
        message: String = "This value should be positive"
    ) =
        validate<Long>(
            errorType = StepValidationErrorType.Positive,
            message = message
        ) { value -> value > 0L }

    fun validatePositiveDouble(
        message: String = "This value should be positive"
    ) =
        validate<Double>(
            errorType = StepValidationErrorType.Positive,
            message = message
        ) { value -> value > 0.0 }

    fun validatePositiveFloat(
        message: String = "This value should be positive"
    ) =
        validate<Float>(
            errorType = StepValidationErrorType.Positive,
            message = message
        ) { value -> value > 0.0f }

    fun validateNonNegativeInt(
        message: String = "This value should not be negative"
    ) =
        validate<Int>(
            errorType = StepValidationErrorType.NonNegative,
            message = message
        ) { value -> value >= 0 }

    fun validateNonNegativeLong(
        message: String = "This value should not be negative"
    ) =
        validate<Long>(
            errorType = StepValidationErrorType.NonNegative,
            message = message
        ) { value -> value >= 0L }

    fun validateNonNegativeDouble(
        message: String = "This value should not be negative"
    ) =
        validate<Double>(
            errorType = StepValidationErrorType.NonNegative,
            message = message
        ) { value -> value >= 0.0 }

    fun validateNonNegativeFloat(
        message: String = "This value should not be negative"
    ) =
        validate<Float>(
            errorType = StepValidationErrorType.NonNegative,
            message = message
        ) { value ->
            value >= 0.0f
        }

    fun validateMatchesRegex(
        pattern: Regex,
        message: String = "This value should match pattern %s"
    ) = validate<String>(
            errorType = StepValidationErrorType.Regex,
            message = message.format(pattern.toString())
        ) { value -> pattern.matches(value) }

    fun validateNotBlank(
        message: String = "This value should not be blank"
    ) =
        validate<String>(
            errorType = StepValidationErrorType.Blank,
            message = message
        ) { value -> value.isNotBlank() }

    fun <T : Iterable<*>> validateNotEmpty(
        message: String = "This collection should not be empty"
    ) =
        validate<T>(
            errorType = StepValidationErrorType.Empty,
            message = message
        ) { value -> value.any() }

    fun <E, T : Iterable<E>> validateUnique(
        message: String = "This collection contains duplicate elements"
    ) =
        validate<T>(
            errorType = StepValidationErrorType.Unique,
            message = message
        ) { value ->
            val seen = HashSet<E>()
            value.all { seen.add(it) }
        }

    fun <E, K, T : Iterable<E>> validateUniqueBy(
        message: String = "This collection contains duplicate elements",
        selector: (E) -> K
    ) =
        validate<T>(
            errorType = StepValidationErrorType.Unique,
            message = message
        ) { value ->
            val seen = HashSet<K>()
            value.all { seen.add(selector(it)) }
        }
}