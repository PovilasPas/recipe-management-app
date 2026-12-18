package com.povilaspas.recipemanagementapp.ui.components.navigationbar

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.povilaspas.recipemanagementapp.navigation.Route

@Composable
fun AppNavigationScaffold(
    controller: NavController,
    navigationBarData: List<NavigationBarItemData>,
    hiddenRoutes: Set<Route> = emptySet(),
    content: @Composable () -> Unit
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

    val adaptiveInfo = currentWindowAdaptiveInfoV2()

    val layoutType = if (isBarHidden) {
        NavigationSuiteType.None
    } else {
        NavigationSuiteScaffoldDefaults
            .calculateFromAdaptiveInfo(adaptiveInfo)
    }

    NavigationSuiteScaffold(
        layoutType = layoutType,
        navigationSuiteItems = {
            navigationBarData.forEach { item ->
                item(
                    selected = currentDestination
                        ?.hierarchy
                        ?.any { destination -> destination.hasRoute(item.route::class) } ?: false,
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
        },
        content = content
    )
}