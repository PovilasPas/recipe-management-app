package com.povilaspas.recipemanagementapp.utils.file

enum class FileIntent(
    val destination: String
) {
    INGREDIENT_IMAGE("images/ingredient"),
    RECIPE_IMAGE("images/recipe")
}