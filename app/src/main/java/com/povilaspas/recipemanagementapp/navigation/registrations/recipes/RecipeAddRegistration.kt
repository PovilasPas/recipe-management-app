package com.povilaspas.recipemanagementapp.navigation.registrations.recipes

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.RecipeActionScreen
import com.povilaspas.recipemanagementapp.viewmodels.RecipeViewModel

object RecipeAddRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.RecipeAdd> {
            val viewModel: RecipeViewModel = viewModel(
                factory = RecipeViewModel.factory()
            )

            RecipeActionScreen(
                viewModel = viewModel
            )
        }
    }
}