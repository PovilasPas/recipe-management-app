package com.povilaspas.recipemanagementapp.ui.composables.events

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent

@Composable
fun NavigationEventObserver(controller: NavHostController) {
    val context = LocalContext.current
    val application = context.applicationContext as MainApplication

    EventObserver(
        application.navigationEventSink.flow
    ) { event ->
        when (event) {
            is NavigationEvent.NavigateTo -> controller.navigate(event.route)
            is NavigationEvent.NavigateBack -> controller.popBackStack()
        }
    }
}