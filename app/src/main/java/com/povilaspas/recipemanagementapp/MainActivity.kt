package com.povilaspas.recipemanagementapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.povilaspas.recipemanagementapp.ui.screens.AppRootScreen
import com.povilaspas.recipemanagementapp.viewmodels.AppRootViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val appRootViewModel: AppRootViewModel = viewModel(
                factory = AppRootViewModel.factory
            )

            AppRootScreen(appRootViewModel)
        }
    }
}