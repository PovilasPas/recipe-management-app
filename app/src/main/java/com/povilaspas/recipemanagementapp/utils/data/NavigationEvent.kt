package com.povilaspas.recipemanagementapp.utils.data

import com.povilaspas.recipemanagementapp.navigation.Route

sealed interface NavigationEvent {
    data class NavigateTo(val route: Route) : NavigationEvent
    data object NavigateBack : NavigationEvent
}
