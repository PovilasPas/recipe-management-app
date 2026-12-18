package com.povilaspas.recipemanagementapp.navigation.registrations.conversions

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.ConversionActionScreen
import com.povilaspas.recipemanagementapp.viewmodels.ConversionViewModel

object ConversionEditRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.IngredientUnitConversionEdit> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.IngredientUnitConversionEdit>()

            val viewModel: ConversionViewModel = viewModel(
                factory = ConversionViewModel.factory(
                    ingredientId = route.ingredientId,
                    conversionId = route.conversionId,
                )
            )

            ConversionActionScreen(viewModel)
        }
    }
}