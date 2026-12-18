package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.data.models.ExistingIngredientData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientData

data class RecipeIngredientSelectionFormState(
    private val id: Long? = null,
    val ingredient: FormFieldState<ExistingIngredientData?, ExistingIngredientData> = FormFieldState(
        viewState = null,
        modelState = FormFieldModelState.Unavailable
    ),
    val amount: FormFieldState<String, Double> = FormFieldState(
        viewState = "",
        modelState = FormFieldModelState.Unavailable
    ),
    val units: FormFieldState<UnitsEnum?, UnitsEnum> = FormFieldState(
        viewState = null,
        modelState = FormFieldModelState.Unavailable
    )
) : FormState() {
    override val fields: List<FormFieldState<*, *>> = listOf(ingredient, amount, units)

    fun toRecipeIngredientData(): RecipeIngredientData? {
        if (hasErrors) {
            return null
        }

        return RecipeIngredientData(
            id = id,
            units = units.modelState.getOrThrow(),
            amount = amount.modelState.getOrThrow(),
            ingredient = ingredient.modelState.getOrThrow()
        )
    }

    companion object {
        fun fromRecipeIngredientData(data: RecipeIngredientData): RecipeIngredientSelectionFormState {
            return RecipeIngredientSelectionFormState(
                id = data.id,
                ingredient = FormFieldState(
                    viewState = data.ingredient,
                    modelState = FormFieldModelState.Available(data.ingredient)
                ),
                amount = FormFieldState(
                    viewState = data.amount.toString(),
                    modelState = FormFieldModelState.Available(data.amount)
                ),
                units = FormFieldState(
                    viewState = data.units,
                    modelState = FormFieldModelState.Available(data.units)
                )
            )
        }
    }
}