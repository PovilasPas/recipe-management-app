package com.povilaspas.recipemanagementapp.navigation.registrations.conversions

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.ConversionListScreen
import com.povilaspas.recipemanagementapp.viewmodels.ConversionListViewModel

object ConversionListRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.IngredientUnitConversionList> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.IngredientUnitConversionList>()

            val viewModel: ConversionListViewModel = viewModel(
                factory = ConversionListViewModel.factory(
                    route.ingredientId
                )
            )

            ConversionListScreen(viewModel)
        }
    }
}