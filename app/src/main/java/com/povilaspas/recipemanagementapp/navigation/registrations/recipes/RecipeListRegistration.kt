package com.povilaspas.recipemanagementapp.navigation.registrations.recipes

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.RecipeListScreen
import com.povilaspas.recipemanagementapp.viewmodels.RecipeListViewModel

object RecipeListRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.RecipeList> {
            val recipeListViewModel: RecipeListViewModel = viewModel(
                factory = RecipeListViewModel.factory
            )

            RecipeListScreen(viewModel = recipeListViewModel)
        }
    }
}