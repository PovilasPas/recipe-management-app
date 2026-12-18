package com.povilaspas.recipemanagementapp.ui.components.navigationbar

import androidx.compose.runtime.Composable
import androidx.navigation.NavDestination
import com.povilaspas.recipemanagementapp.navigation.Route

data class NavigationBarItemData(
    val route: Route,
    val label: @Composable () -> Unit,
    val icon: @Composable () -> Unit
)