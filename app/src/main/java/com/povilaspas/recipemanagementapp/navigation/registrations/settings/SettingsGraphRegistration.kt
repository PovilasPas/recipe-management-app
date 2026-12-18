package com.povilaspas.recipemanagementapp.navigation.registrations.settings

import androidx.navigation.navigation
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration

object SettingsGraphRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.navigation<Route.SettingsGraph>(startDestination = Route.Settings) {
            val innerContext = NavigationContext(this, context.controller)

            SettingsRegistration.register(innerContext)
        }
    }
}