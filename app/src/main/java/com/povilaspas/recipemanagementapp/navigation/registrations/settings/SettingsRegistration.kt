package com.povilaspas.recipemanagementapp.navigation.registrations.settings

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.SettingsScreen
import com.povilaspas.recipemanagementapp.viewmodels.SettingsViewModel

object SettingsRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.Settings> {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory
            )

            SettingsScreen(viewModel = settingsViewModel)
        }
    }
}