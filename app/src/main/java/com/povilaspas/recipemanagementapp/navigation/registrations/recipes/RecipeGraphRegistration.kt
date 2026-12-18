package com.povilaspas.recipemanagementapp.navigation.registrations.recipes

import androidx.navigation.navigation
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration

object RecipeGraphRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.navigation<Route.RecipeGraph>(startDestination = Route.RecipeList) {
            val innerContext = NavigationContext(this, context.controller)

            RecipeListRegistration.register(innerContext)
            RecipeAddRegistration.register(innerContext)
            RecipeEditRegistration.register(innerContext)
        }
    }
}