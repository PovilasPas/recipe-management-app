package com.povilaspas.recipemanagementapp.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.recalculateWindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.povilaspas.recipemanagementapp.navigation.registrations.ingredients.IngredientGraphRegistration
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.recipes.RecipeGraphRegistration
import com.povilaspas.recipemanagementapp.navigation.registrations.settings.SettingsGraphRegistration
import com.povilaspas.recipemanagementapp.ui.components.navigationbar.AppNavigationScaffold
import com.povilaspas.recipemanagementapp.ui.components.navigationbar.NavigationBarData
import com.povilaspas.recipemanagementapp.ui.composables.CustomSnackbar
import com.povilaspas.recipemanagementapp.ui.composables.events.NavigationEventObserver
import com.povilaspas.recipemanagementapp.ui.composables.events.SnackbarEventObserver

@Composable
fun Router() {
    val controller = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    SnackbarEventObserver(snackbarHostState)
    NavigationEventObserver(controller)

    AppNavigationScaffold(
        controller = controller,
        navigationBarData = NavigationBarData.items,
        hiddenRoutes = setOf(Route.Scanner, Route.IngredientPhoto)
    )  {
        Scaffold(modifier = Modifier.fillMaxSize().recalculateWindowInsets()) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                NavHost(
                    modifier = Modifier.fillMaxSize(),
                    navController = controller,
                    startDestination = Route.RecipeGraph,
                    route = Route.RootGraph::class,
                    enterTransition = { resolveEnterTransition() },
                    exitTransition = { resolveExitTransition() }
                ) {
                    val context = NavigationContext(this, controller)

                    IngredientGraphRegistration.register(context)
                    RecipeGraphRegistration.register(context)
                    SettingsGraphRegistration.register(context)
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .zIndex(1f)
                ) { snackbarData ->
                    CustomSnackbar(snackbarData)
                }
            }
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.resolveEnterTransition(): EnterTransition {
    return if (
        initialState.isCamera() || targetState.isCamera()
    ) {
        EnterTransition.None
    } else {
        fadeIn()
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.resolveExitTransition(): ExitTransition {
    return if (
        initialState.isCamera() || targetState.isCamera()
    ) {
        ExitTransition.None
    } else {
        fadeOut()
    }
}

private fun NavBackStackEntry.isCamera() =
    destination.hasRoute<Route.Scanner>() || destination.hasRoute<Route.IngredientPhoto>()
