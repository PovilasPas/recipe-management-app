package com.povilaspas.recipemanagementapp.viewmodels.controllers

import android.net.Uri
import com.povilaspas.recipemanagementapp.data.models.ImageData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientWithConversionData
import com.povilaspas.recipemanagementapp.ui.states.forms.RecipeForm

class RecipeFormController(
    private val form: RecipeForm
) {
    fun onImageSelected(value: Uri?) {
        form.image.set(value?.let { ImageData(id = form.image.get()?.id, uri = it) })
    }

    fun onNameChange(value: String) {
        form.name.set(value)
    }

    fun addIngredient(ingredient: RecipeIngredientWithConversionData) {
        form.ingredients.set(form.ingredients.get() + ingredient)
    }

    fun replaceIngredient(ingredient: RecipeIngredientWithConversionData, selectedIndex: Int) {
        form.ingredients.set(
            form.ingredients.get().mapIndexed { index, item ->
                if (index == selectedIndex) {
                    ingredient
                } else {
                    item
                }
            }
        )
    }

    fun removeIngredient(selectedIndex: Int) {
        form.ingredients.set(
            form.ingredients.get().filterIndexed { index, _ ->
                index != selectedIndex
            }
        )
    }
}