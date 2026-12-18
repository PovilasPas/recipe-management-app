package com.povilaspas.recipemanagementapp.data.models

data class IngredientSearchFilter(
    val query: String,
    val excludedIds: Set<Long>
)