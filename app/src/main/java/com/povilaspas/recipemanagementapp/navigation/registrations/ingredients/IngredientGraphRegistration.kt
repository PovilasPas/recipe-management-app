package com.povilaspas.recipemanagementapp.navigation.registrations.ingredients

import androidx.navigation.navigation
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.navigation.registrations.conversions.ConversionGraphRegistration

object IngredientGraphRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.navigation<Route.IngredientGraph>(startDestination = Route.IngredientList) {
            val innerContext = NavigationContext(this, context.controller)

            IngredientListRegistration.register(innerContext)
            IngredientAddRegistration.register(innerContext)
            IngredientEditRegistration.register(innerContext)
            IngredientScannerRegistration.register(innerContext)
            ConversionGraphRegistration.register(innerContext)
        }
    }
}