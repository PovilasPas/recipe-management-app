package com.povilaspas.recipemanagementapp.viewmodels.controllers

import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.data.models.ExistingIngredientData
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeIngredientSelectionForm

class RecipeIngredientSelectionFormController(
    private val form: RecipeIngredientSelectionForm
) {
    fun onIngredientSelect(value: ExistingIngredientData) {
        form.ingredient.set(value)
        form.amount.set("")
        form.units.set(null)
    }

    fun onAmountChange(value: String) {
        form.amount.set(value)
    }

    fun onUnitsSelect(value: UnitsEnum?) {
        form.units.set(value)
    }
}