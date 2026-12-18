package com.povilaspas.recipemanagementapp.ui.states.forms

import com.povilaspas.recipemanagementapp.data.models.ImageData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientWithConversionData
import com.povilaspas.recipemanagementapp.data.models.RecipeWithIngredientsData

data class RecipeFormState(
    private val id: Long? = null,
    val image: FormFieldState<ImageData?, ImageData?> =
        FormFieldState(
            viewState = null,
            modelState = FormFieldModelState.Available(null)
        ),
    val name: FormFieldState<String, String> =
        FormFieldState(
            viewState = "",
            modelState = FormFieldModelState.Unavailable
        ),
    val ingredients: FormFieldState<List<RecipeIngredientWithConversionData>, List<RecipeIngredientWithConversionData>> =
        FormFieldState(
            viewState = listOf(),
            modelState = FormFieldModelState.Unavailable
        )
) : FormState() {
    override val fields: List<FormFieldState<*, *>> = listOf(image, name, ingredients)
    fun toRecipeWithIngredientsData(): RecipeWithIngredientsData? {
        if (hasErrors) {
            return null
        }

        return RecipeWithIngredientsData(
            id = id,
            image = image.modelState.getOrThrow(),
            name = name.modelState.getOrThrow(),
            ingredients = ingredients.modelState.getOrThrow()
        )
    }

    companion object {
        fun fromRecipeWithIngredientsData(data: RecipeWithIngredientsData): RecipeFormState {
            return RecipeFormState(
                id = data.id,
                image = FormFieldState(
                    viewState = data.image,
                    modelState = FormFieldModelState.Available(data.image)
                ),
                name = FormFieldState(
                    viewState = data.name,
                    modelState = FormFieldModelState.Available(data.name)
                ),
                ingredients = FormFieldState(
                    viewState = data.ingredients,
                    modelState = FormFieldModelState.Available(data.ingredients)
                )
            )
        }
    }
}