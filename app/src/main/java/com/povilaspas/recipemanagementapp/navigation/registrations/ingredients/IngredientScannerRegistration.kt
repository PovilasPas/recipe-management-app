package com.povilaspas.recipemanagementapp.navigation.registrations.ingredients

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.navigation.NavBackStackEntry
import com.povilaspas.recipemanagementapp.ui.screens.IngredientPhotoScreen
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import com.povilaspas.recipemanagementapp.navigation.Route
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationContext
import com.povilaspas.recipemanagementapp.navigation.registrations.NavigationRegistration
import com.povilaspas.recipemanagementapp.ui.screens.ScannerScreen
import com.povilaspas.recipemanagementapp.utils.services.BarcodeDetector
import com.povilaspas.recipemanagementapp.viewmodels.IngredientGraphViewModel

object IngredientScannerRegistration : NavigationRegistration {
    override fun register(context: NavigationContext) {
        context.graph.composable<Route.Scanner> { backStackEntry ->
            val graphViewModel = captureOwner(context, backStackEntry)
            val barcodeDetector = remember {
                BarcodeDetector(onBarcodeDetected = graphViewModel::onBarcodeDetected)
            }

            DisposableEffect(barcodeDetector) {
                onDispose {
                    barcodeDetector.close()
                }
            }

            ScannerScreen(analyzer = barcodeDetector)
        }

        context.graph.composable<Route.IngredientPhoto> { backStackEntry ->
            val owner = captureOwner(context, backStackEntry)
            IngredientPhotoScreen(
                onPhoto = { jpeg ->
                    if (context.controller.currentBackStackEntry == backStackEntry) owner.onPhotoCaptured(jpeg)
                },
                onError = {
                    if (context.controller.currentBackStackEntry == backStackEntry) owner.onCameraFailed()
                }
            )
        }
    }

    // Share the channels only with the Add or Edit entry that opened this camera.
    @Composable
    private fun captureOwner(context: NavigationContext, entry: NavBackStackEntry): IngredientGraphViewModel {
        val formEntry = remember(entry) { checkNotNull(context.controller.previousBackStackEntry) }
        return viewModel(viewModelStoreOwner = formEntry, factory = IngredientGraphViewModel.factory)
    }
}
