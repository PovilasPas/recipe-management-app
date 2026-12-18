package com.povilaspas.recipemanagementapp.utils.steps

sealed interface StepValueState<out T> {
    data class Available<T>(val value: T) : StepValueState<T>
    data object Unavailable : StepValueState<Nothing>
}