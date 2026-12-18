package com.povilaspas.recipemanagementapp.viewmodels.controllers

import android.net.Uri
import com.povilaspas.recipemanagementapp.utils.http.responses.Product
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.models.ImageData
import com.povilaspas.recipemanagementapp.ui.states.forms.IngredientFrom

class IngredientFormController(
    private val form: IngredientFrom
) {
    fun applyProduct(product: Product) {
        product.productName?.let { onNameChange(it) }
        product.nutriments?.let { nutriments ->
            nutriments.calories?.let { onCaloriesChange(it.toString()) }
            nutriments.fat?.let { onFatChange(it.toString()) }
            nutriments.carbohydrates?.let { onCarbohydratesChange(it.toString()) }
            nutriments.protein?.let { onProteinChange(it.toString()) }

            if (listOfNotNull(
                    nutriments.protein,
                    nutriments.fat,
                    nutriments.calories,
                    nutriments.carbohydrates
                ).any()) {
                onAmountChange(UnitDimensionsEnum.MASS.defaultAmount.toString())
                onUnitDimensionChange(UnitDimensionsEnum.MASS)
            }
        }
    }

    fun onImageSelected(value: Uri?) {
        form.image.set(value?.let { ImageData(id = form.image.get()?.id, uri = it) })
    }

    fun onNameChange(value: String) {
        form.name.set(value)
    }

    fun onUnitDimensionChange(value: UnitDimensionsEnum?) {
        form.unitDimension.set(value)
    }

    fun onAmountChange(value: String) {
        form.amount.set(value)
    }

    fun onCaloriesChange(value: String) {
        form.calories.set(value)
    }

    fun onFatChange(value: String) {
        form.fat.set(value)
    }

    fun onProteinChange(value: String) {
        form.protein.set(value)
    }

    fun onCarbohydratesChange(value: String) {
        form.carbohydrates.set(value)
    }
}
