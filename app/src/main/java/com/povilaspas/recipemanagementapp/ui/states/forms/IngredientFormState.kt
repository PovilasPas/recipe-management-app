package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.models.ImageData
import com.povilaspas.recipemanagementapp.data.models.IngredientData
import com.povilaspas.recipemanagementapp.data.models.IngredientWithImageData

data class IngredientFormState(
    private val id: Long? = null,
    val image: FormFieldState<ImageData?, ImageData?> =
        FormFieldState(
            viewState = null,
            modelState = FormFieldModelState.Available(null)
        ),
    val name: FormFieldState<String, String> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable,
        ),

    val unitDimension: FormFieldState<UnitDimensionsEnum?, UnitDimensionsEnum> =
        FormFieldState(
            viewState = null,
            modelState = FormFieldModelState.Unavailable,
        ),

    val amount: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable,
        ),

    val calories: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable,
        ),

    val fat: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable,
        ),

    val protein: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable,
        ),

    val carbohydrates: FormFieldState<String, Double> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable,
        ),
) : FormState() {

    override val fields = listOf(
        image,
        name,
        unitDimension,
        amount,
        calories,
        fat,
        protein,
        carbohydrates
    )

    fun toIngredientData(): IngredientWithImageData? {
        if (hasErrors) {
            return null
        }

        val ingredient = IngredientData(
            id = id,
            name = name.modelState.getOrThrow(),
            dimension = unitDimension.modelState.getOrThrow(),
            amount = amount.modelState.getOrThrow(),
            calories = calories.modelState.getOrThrow(),
            fat = fat.modelState.getOrThrow(),
            protein = protein.modelState.getOrThrow(),
            carbohydrates = carbohydrates.modelState.getOrThrow()
        )
        val image = image.modelState.getOrThrow()

        return IngredientWithImageData(
            ingredient = ingredient,
            image = image
        )
    }

    companion object {
        fun fromIngredientData(data: IngredientWithImageData): IngredientFormState  {
            return IngredientFormState(
                id = data.ingredient.id,
                image = FormFieldState(
                    viewState = data.image,
                    modelState = FormFieldModelState.Available(data.image)
                ),
                name = FormFieldState(
                    viewState = data.ingredient.name,
                    modelState = FormFieldModelState.Available(data.ingredient.name)
                ),
                unitDimension = FormFieldState(
                    viewState = data.ingredient.dimension,
                    modelState = FormFieldModelState.Available(data.ingredient.dimension)
                ),
                amount = FormFieldState(
                    viewState = data.ingredient.amount.toString(),
                    modelState = FormFieldModelState.Available(data.ingredient.amount)
                ),
                calories = FormFieldState(
                    viewState = data.ingredient.calories.toString(),
                    modelState = FormFieldModelState.Available(data.ingredient.calories),
                ),
                fat = FormFieldState(
                    viewState = data.ingredient.fat.toString(),
                    modelState = FormFieldModelState.Available(data.ingredient.fat),
                ),
                protein = FormFieldState(
                    viewState = data.ingredient.protein.toString(),
                    modelState = FormFieldModelState.Available(data.ingredient.protein),
                ),
                carbohydrates = FormFieldState(
                    viewState = data.ingredient.carbohydrates.toString(),
                    modelState = FormFieldModelState.Available(data.ingredient.carbohydrates),
                ),
            )
        }
    }
}