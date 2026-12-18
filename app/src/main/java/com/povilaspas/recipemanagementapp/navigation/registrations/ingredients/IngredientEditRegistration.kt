package com.povilaspas.recipemanagementapp.navigation.registrations.ingredients

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.IngredientActionScreen
import com.povilaspas.recipemanagementapp.viewmodels.IngredientGraphViewModel
import com.povilaspas.recipemanagementapp.viewmodels.IngredientViewModel

object IngredientEditRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.IngredientEdit> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.IngredientEdit>()

            val graphViewModel: IngredientGraphViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = IngredientGraphViewModel.factory
            )

            val viewModel: IngredientViewModel = viewModel(
                factory = IngredientViewModel.factory(
                    id = route.id,
                    barcodeChannel = graphViewModel.barcodeChannel,
                    photoChannel = graphViewModel.photoChannel
                )
            )

            IngredientActionScreen(
                viewModel = viewModel
            )
        }
    }

}
