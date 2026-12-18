package com.povilaspas.recipemanagementapp.navigation.registrations.recipes

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.RecipeActionScreen
import com.povilaspas.recipemanagementapp.viewmodels.RecipeViewModel

object RecipeEditRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.RecipeEdit> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.RecipeEdit>()

            val viewModel: RecipeViewModel = viewModel(
                factory = RecipeViewModel.factory(route.id)
            )

            RecipeActionScreen(
                viewModel = viewModel
            )
        }
    }
}