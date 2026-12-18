package com.povilaspas.recipemanagementapp.navigation.registrations.conversions

import androidx.navigation.navigation
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration

object ConversionGraphRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context
            .graph
            .navigation<Route.IngredientUnitConversionGraph>(
                startDestination = Route.IngredientUnitConversionList::class
            ) {
                val innerContext = NavigationContext(this, context.controller)

                ConversionListRegistration.register(innerContext)
                ConversionAddRegistration.register(innerContext)
                ConversionEditRegistration.register(innerContext)
            }
    }
}