package com.povilaspas.recipemanagementapp.utils.data

import androidx.compose.material3.SnackbarDuration

data class SnackbarEvent(
    val message: String,
    val type: SnackbarTypeEnum,
    val duration: SnackbarDuration = SnackbarDuration.Short,
    val withDismissAction: Boolean = true
)
