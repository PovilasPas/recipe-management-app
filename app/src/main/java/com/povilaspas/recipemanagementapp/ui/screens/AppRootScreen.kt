package com.povilaspas.recipemanagementapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.povilaspas.recipemanagementapp.navigation.Router
import com.povilaspas.recipemanagementapp.ui.theme.RecipeManagementAppTheme
import com.povilaspas.recipemanagementapp.ui.states.UiState
import com.povilaspas.recipemanagementapp.viewmodels.AppRootViewModel

@Composable
fun AppRootScreen(viewModel: AppRootViewModel) {
    val state by viewModel.initialization.collectAsStateWithLifecycle()

    RecipeManagementAppTheme {
        when (state) {
            is UiState.Success -> {
                Router()
            }
            is UiState.Loading -> {
                LoadingScreen()
            }
            is UiState.Error -> {
                //Error screen
            }
        }
    }
}