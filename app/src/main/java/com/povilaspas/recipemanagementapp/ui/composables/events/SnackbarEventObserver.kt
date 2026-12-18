package com.povilaspas.recipemanagementapp.ui.composables.events

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.utils.data.CustomSnackbarVisuals

@Composable
fun SnackbarEventObserver(snackbarHostState: SnackbarHostState) {
    val context = LocalContext.current
    val application = context.applicationContext as MainApplication

    EventObserver(
        application.snackbarEventSink.flow
    ) { event ->
        snackbarHostState.currentSnackbarData?.dismiss()

        snackbarHostState.showSnackbar(
            visuals = CustomSnackbarVisuals(
                message = event.message,
                type = event.type,
                duration = event.duration,
                withDismissAction = event.withDismissAction
            )
        )
    }
}