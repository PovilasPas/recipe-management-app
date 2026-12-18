package com.povilaspas.recipemanagementapp.ui.components.navigationbar

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.povilaspas.recipemanagementapp.navigation.Route

@Composable
fun AppNavigationBar(
    controller: NavController,
    navigationBarData: List<NavigationBarItemData>,
    hiddenRoutes: Set<Route> = emptySet()
) {
    val navBackStackEntry by controller.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isBarHidden = currentDestination
        ?.hierarchy
        ?.any { destination ->
            hiddenRoutes.any { route ->
                destination.hasRoute(route::class)
            }
        } ?: false

    if (!isBarHidden) {
        NavigationBar {
            navigationBarData.forEach { item ->
                NavigationBarItem(
                    selected = currentDestination
                        ?.hierarchy
                        ?.any { destination ->
                            destination.hasRoute(item.route::class)
                        } ?: false,
                    onClick = {
                        controller.navigate(item.route) {
                            popUpTo(controller.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = item.icon,
                    label = item.label
                )
            }
        }
    }
}