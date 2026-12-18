package com.povilaspas.recipemanagementapp.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object RootGraph: Route
    @Serializable
    data object IngredientGraph : Route
    @Serializable
    data object IngredientList : Route
    @Serializable
    data object IngredientAdd : Route
    @Serializable
    data class IngredientEdit(val id: Long) : Route
    @Serializable
    data class IngredientUnitConversionGraph(val ingredientId: Long) : Route
    @Serializable
    data class IngredientUnitConversionList(val ingredientId: Long) : Route
    @Serializable
    data class IngredientUnitConversionAdd(val ingredientId: Long) : Route
    @Serializable
    data class IngredientUnitConversionEdit(val ingredientId: Long, val conversionId: Long) : Route
    @Serializable
    data object RecipeGraph : Route
    @Serializable
    data object RecipeList : Route
    @Serializable
    data object RecipeAdd : Route
    @Serializable
    data class RecipeEdit(val id: Long) : Route
    @Serializable
    data object Scanner : Route
    @Serializable
    data object IngredientPhoto : Route
    @Serializable
    data object SettingsGraph : Route
    @Serializable
    data object Settings : Route
}
