package com.povilaspas.recipemanagementapp.navigation.registrations.ingredients

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.IngredientListScreen
import com.povilaspas.recipemanagementapp.viewmodels.IngredientListViewModel

object IngredientListRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.IngredientList> {
            val ingredientListViewModel: IngredientListViewModel = viewModel(
                factory = IngredientListViewModel.factory
            )

            IngredientListScreen(viewModel = ingredientListViewModel)
        }
    }
}