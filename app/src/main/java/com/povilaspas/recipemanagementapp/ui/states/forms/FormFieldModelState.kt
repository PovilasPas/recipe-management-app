package com.povilaspas.recipemanagementapp.ui.states.forms

sealed interface FormFieldModelState<out M> {
    data class Available<M>(val value: M) : FormFieldModelState<M>
    data object Unavailable : FormFieldModelState<Nothing>

    fun getOrThrow(): M =
        when (this) {
            is Available -> value
            Unavailable -> error("Cannot unwrap value from unavailable model state")
        }
}